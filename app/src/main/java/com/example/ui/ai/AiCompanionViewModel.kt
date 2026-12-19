package com.example.ui.ai

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AiConversationEntity
import com.example.data.local.AiMessageEntity
import com.example.data.local.AiStudioDao
import com.example.data.local.BibleDao
import com.example.data.local.BibleLessonEntity
import com.example.data.local.HistoryAndPlanDao
import com.example.data.local.NoteEntity
import com.example.data.local.OriaDatabase
import com.example.data.local.PreferenceKeys
import com.example.data.local.PrayerEntryEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SermonEntity
import com.example.data.local.StudyDao
import com.example.data.local.UserPreferenceEntity
import com.example.domain.ai.AiChatTurn
import com.example.domain.ai.AiContextPassage
import com.example.domain.ai.AiJsonParsers
import com.example.domain.ai.AiLanguage
import com.example.domain.ai.AiLaunchRequest
import com.example.domain.ai.AiRateLimiter
import com.example.domain.ai.AiStudyMode
import com.example.domain.ai.AiWorkspaceTab
import com.example.domain.ai.FirebaseOriaAiService
import com.example.domain.ai.LessonType
import com.example.domain.ai.OriaAiService
import com.example.domain.ai.QuizDifficulty
import com.example.domain.ai.QuizQuestionType
import com.example.domain.ai.QuizScope
import com.example.core.security.OriaKeystoreVault
import com.example.domain.ai.ScriptureReferenceVerifier
import com.example.domain.ai.StudyLens
import com.example.domain.bible.BibleSearchEngine
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.study.OfflineQuizGenerator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "AiCompanionVM"

class AiCompanionViewModel(
    private val aiStudioDao: AiStudioDao,
    private val bibleDao: BibleDao,
    private val studyDao: StudyDao,
    private val historyAndPlanDao: HistoryAndPlanDao,
    private val aiService: OriaAiService = FirebaseOriaAiService(),
    private val rateLimiter: AiRateLimiter = AiRateLimiter()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiCompanionUiState())
    val uiState: StateFlow<AiCompanionUiState> = _uiState.asStateFlow()

    private var messagesJob: Job? = null
    private var defaultTranslationCode: String = "KJV"

    init {
        observeLocalStores()
    }

    private fun observeLocalStores() {
        viewModelScope.launch {
            aiStudioDao.observeConversations().collect { list ->
                _uiState.update { state ->
                    val currentId = state.activeConversationId
                    val resolvedId = when {
                        currentId != null && list.any { it.id == currentId } -> currentId
                        else -> null
                    }
                    state.copy(conversations = list, activeConversationId = resolvedId)
                }
            }
        }
        viewModelScope.launch {
            aiStudioDao.observeSermons().collect { list ->
                _uiState.update { it.copy(savedSermons = list) }
            }
        }
        viewModelScope.launch {
            aiStudioDao.observeLessons().collect { list ->
                _uiState.update { it.copy(savedLessons = list) }
            }
        }
        _uiState.update { it.copy(isKeystoreAvailable = OriaKeystoreVault.isKeystoreAvailable()) }
        viewModelScope.launch {
            aiStudioDao.observePrayers().collect { list ->
                val decrypted = list.map { p ->
                    if (p.isEncrypted) {
                        p.copy(prayerBody = OriaKeystoreVault.decryptIfNeeded(p.prayerBody, true))
                    } else {
                        p
                    }
                }
                _uiState.update { it.copy(savedPrayers = decrypted) }
            }
        }
        viewModelScope.launch {
            aiStudioDao.observeQuizAttempts().collect { list ->
                _uiState.update { it.copy(quizAttempts = list) }
            }
        }
        viewModelScope.launch {
            bibleDao.observeInstalledTranslations().collect { installed ->
                val hasShona = installed.any { it.code.equals("SNA", ignoreCase = true) }
                _uiState.update { it.copy(isShonaInstalled = hasShona) }
            }
        }
        viewModelScope.launch {
            historyAndPlanDao.observePreferences().collect { prefs ->
                val map = prefs.associate { it.key to it.value }
                defaultTranslationCode = map[PreferenceKeys.DEFAULT_TRANSLATION] ?: "KJV"
                val lang = AiLanguage.fromCode(map[PreferenceKeys.AI_LANGUAGE])
                rateLimiter.hydrate(map[PreferenceKeys.AI_REQUEST_TIMESTAMPS])
                val status = rateLimiter.status()
                _uiState.update {
                    it.copy(
                        language = lang,
                        remainingRequestsMinute = status.remainingThisMinute,
                        remainingRequestsHour = status.remainingThisHour
                    )
                }
            }
        }
    }

    private fun refreshRateLimitUi() {
        val status = rateLimiter.status()
        _uiState.update {
            it.copy(
                remainingRequestsMinute = status.remainingThisMinute,
                remainingRequestsHour = status.remainingThisHour
            )
        }
    }

    private suspend fun checkRateLimitOrMessage(): String? {
        return when (val decision = rateLimiter.checkAndRecord()) {
            is AiRateLimiter.Decision.Allowed -> {
                historyAndPlanDao.upsertPreference(
                    UserPreferenceEntity(
                        key = PreferenceKeys.AI_REQUEST_TIMESTAMPS,
                        value = rateLimiter.serialize(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                _uiState.update {
                    it.copy(
                        remainingRequestsMinute = decision.remainingThisMinute,
                        remainingRequestsHour = decision.remainingThisHour
                    )
                }
                null
            }
            is AiRateLimiter.Decision.RateLimited -> {
                refreshRateLimitUi()
                decision.reason
            }
        }
    }

    fun selectTab(tab: AiWorkspaceTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setLanguage(language: AiLanguage) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch {
            historyAndPlanDao.upsertPreference(
                UserPreferenceEntity(
                    key = PreferenceKeys.AI_LANGUAGE,
                    value = language.code,
                    updatedAt = System.currentTimeMillis()
                )
            )
            // If a context passage exists, enrich with Shona SNA text when installed
            _uiState.value.activeContextPassage?.let { current ->
                if (current.shonaDirectText.isNullOrBlank() && _uiState.value.isShonaInstalled) {
                    val enriched = enrichWithShonaIfInstalled(current)
                    _uiState.update { it.copy(activeContextPassage = enriched) }
                }
            }
        }
    }

    fun selectLens(lens: StudyLens) {
        _uiState.update { it.copy(selectedLens = lens) }
    }

    fun updateDraft(text: String) {
        _uiState.update { it.copy(draftInput = text) }
    }

    fun clearContextPassage() {
        _uiState.update { it.copy(activeContextPassage = null) }
    }

    fun selectStudyMode(mode: AiStudyMode) {
        _uiState.update { it.copy(selectedStudyMode = mode) }
    }

    fun updateStudyTargetInput(text: String) {
        _uiState.update { it.copy(studyTargetInput = text) }
    }

    fun selectStudyCompareTranslation(code: String) {
        _uiState.update { it.copy(studyCompareTranslation = code) }
    }

    fun selectLessonType(type: LessonType) {
        _uiState.update { it.copy(selectedLessonType = type) }
    }

    fun handleLaunchRequest(request: AiLaunchRequest) {
        viewModelScope.launch {
            request.requestedLanguage?.let { setLanguage(it) }
            val enrichedPassage = request.passage?.let { enrichWithShonaIfInstalled(it) }
            _uiState.update {
                it.copy(
                    activeTab = request.tab,
                    selectedStudyMode = request.studyMode,
                    activeContextPassage = enrichedPassage ?: it.activeContextPassage,
                    studyTargetInput = enrichedPassage?.referenceLabel ?: it.studyTargetInput
                )
            }
            if (request.tab == AiWorkspaceTab.CHAT && !request.prompt.isNullOrBlank()) {
                startNewConversation(keepPassage = true)
                sendPrompt(request.prompt)
            } else if (request.tab == AiWorkspaceTab.MODES && enrichedPassage != null) {
                runStudyMode(request.studyMode, enrichedPassage.referenceLabel, explicitPassage = enrichedPassage)
            }
        }
    }

    private suspend fun enrichWithShonaIfInstalled(passage: AiContextPassage): AiContextPassage {
        if (!passage.shonaDirectText.isNullOrBlank()) return passage
        val hasShona = bibleDao.getTranslation("SNA")?.isInstalled == true
        if (!hasShona) return passage
        val endV = passage.endVerse ?: passage.startVerse
        val verses = bibleDao.getVerseRange("SNA", passage.usfmCode, passage.chapterNumber, passage.startVerse, endV)
        val snaText = verses.joinToString(" ") { it.text }.trim()
        return if (snaText.isNotBlank()) passage.copy(shonaDirectText = snaText) else passage
    }

    /**
     * Resolves a human reference like "John 3:16" or "Psalm 23" directly from the local SQLite Bible.
     */
    private suspend fun resolvePassageFromLocalDb(
        rawRef: String,
        preferredTranslation: String = defaultTranslationCode
    ): AiContextPassage? {
        val parsed = BibleSearchEngine.parseReference(rawRef) ?: return null
        val activeCode = if (bibleDao.getTranslation(preferredTranslation)?.isInstalled == true) {
            preferredTranslation
        } else {
            bibleDao.getTranslations().firstOrNull { it.isInstalled }?.code ?: return null
        }
        val book = bibleDao.findBookByUsfm(activeCode, parsed.usfmCode) ?: return null
        val verses = if (parsed.startVerse != null) {
            val endV = parsed.endVerse ?: parsed.startVerse
            bibleDao.getVerseRange(activeCode, parsed.usfmCode, parsed.chapterNumber, parsed.startVerse, endV)
        } else {
            bibleDao.getChapterVersesByUsfm(activeCode, parsed.usfmCode, parsed.chapterNumber).take(40)
        }
        if (verses.isEmpty()) return null
        val joined = verses.joinToString(" ") { "[${it.verseNumber}] ${it.text}" }.trim()
        val rawPassage = AiContextPassage(
            usfmCode = parsed.usfmCode,
            bookName = book.name,
            chapterNumber = parsed.chapterNumber,
            startVerse = verses.first().verseNumber,
            endVerse = if (verses.size > 1) verses.last().verseNumber else null,
            translationCode = activeCode,
            directText = if (verses.size == 1) verses.first().text else joined
        )
        return enrichWithShonaIfInstalled(rawPassage)
    }

    // ---------------------------------------------------------
    // 1. CONVERSATIONAL AI COMPANION (with Room persistence)
    // ---------------------------------------------------------

    fun startNewConversation(keepPassage: Boolean = false) {
        messagesJob?.cancel()
        _uiState.update {
            it.copy(
                activeConversationId = null,
                activeContextPassage = if (keepPassage) it.activeContextPassage else null,
                messages = emptyList(),
                responseState = AiResponseState.Idle
            )
        }
    }

    fun selectConversation(conversation: AiConversationEntity) {
        messagesJob?.cancel()
        _uiState.update {
            it.copy(
                activeConversationId = conversation.id,
                responseState = AiResponseState.Idle,
                activeTab = AiWorkspaceTab.CHAT
            )
        }
        messagesJob = viewModelScope.launch {
            aiStudioDao.observeMessages(conversation.id).collect { msgs ->
                _uiState.update { it.copy(messages = msgs) }
                verifyMessagesAsync(msgs)
            }
        }
    }

    private fun verifyMessagesAsync(msgs: List<AiMessageEntity>) {
        val unverified = msgs.filter { !it.isUser && !_uiState.value.verifiedMessageRefs.containsKey(it.id) }
        if (unverified.isEmpty()) return
        viewModelScope.launch {
            val newEntries = mutableMapOf<Long, com.example.domain.ai.ReferenceVerificationSummary>()
            unverified.forEach { msg ->
                val summary = ScriptureReferenceVerifier.verifyReferencesInText(
                    text = msg.text,
                    bibleDao = bibleDao,
                    preferredTranslation = defaultTranslationCode
                )
                newEntries[msg.id] = summary
            }
            if (newEntries.isNotEmpty()) {
                _uiState.update { state ->
                    state.copy(verifiedMessageRefs = state.verifiedMessageRefs + newEntries)
                }
            }
        }
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            aiStudioDao.deleteConversation(id)
            if (_uiState.value.activeConversationId == id) {
                startNewConversation(keepPassage = false)
            }
        }
    }

    fun deleteAllConversations() {
        viewModelScope.launch {
            aiStudioDao.deleteAllConversations()
            startNewConversation(keepPassage = false)
        }
    }

    fun deleteAllStudioAndPrayerData() {
        viewModelScope.launch {
            aiStudioDao.deleteAllConversations()
            aiStudioDao.clearSermons()
            aiStudioDao.clearLessons()
            aiStudioDao.clearPrayers()
            aiStudioDao.clearQuizHistory()
            startNewConversation(keepPassage = false)
        }
    }

    fun toggleMessagePin(msg: AiMessageEntity) {
        viewModelScope.launch {
            aiStudioDao.setMessagePinned(msg.id, !msg.isPinned)
        }
    }

    fun sendPrompt(explicitPrompt: String? = null) {
        val prompt = (explicitPrompt ?: _uiState.value.draftInput).trim()
        if (prompt.isEmpty()) return
        if (_uiState.value.responseState is AiResponseState.Loading ||
            _uiState.value.responseState is AiResponseState.Streaming
        ) return

        viewModelScope.launch {
            val rateError = checkRateLimitOrMessage()
            if (rateError != null) {
                _uiState.update {
                    it.copy(responseState = AiResponseState.Error(rateError, failedPrompt = prompt))
                }
                return@launch
            }

            val currentLens = _uiState.value.selectedLens
            val currentLang = _uiState.value.language
            val passage = _uiState.value.activeContextPassage ?: resolvePassageFromLocalDb(prompt)
            val effectiveLang = if (prompt.contains("shona", ignoreCase = true)) {
                AiLanguage.SHONA
            } else {
                currentLang
            }

            val convId = _uiState.value.activeConversationId ?: run {
                val created = aiStudioDao.insertConversation(
                    AiConversationEntity(
                        title = passage?.referenceLabel ?: prompt.take(48),
                        mode = "CHAT",
                        languageCode = effectiveLang.code,
                        contextReference = passage?.referenceLabel.orEmpty()
                    )
                )
                _uiState.update { it.copy(activeConversationId = created) }
                messagesJob?.cancel()
                messagesJob = viewModelScope.launch {
                    aiStudioDao.observeMessages(created).collect { msgs ->
                        _uiState.update { it.copy(messages = msgs) }
                        verifyMessagesAsync(msgs)
                    }
                }
                created
            }

            val priorTurns = aiStudioDao.getMessages(convId).map {
                AiChatTurn(isUser = it.isUser, text = it.text)
            }

            val useShonaQuote = effectiveLang == AiLanguage.SHONA && !passage?.shonaDirectText.isNullOrBlank()
            val quoteText = if (useShonaQuote) passage.shonaDirectText else passage?.directText.orEmpty()
            val quoteCode = if (useShonaQuote) "SNA" else passage?.translationCode.orEmpty()

            aiStudioDao.insertMessage(
                AiMessageEntity(
                    conversationId = convId,
                    isUser = true,
                    text = prompt,
                    lens = currentLens.name,
                    languageCode = effectiveLang.code
                )
            )
            aiStudioDao.touchConversation(convId)

            _uiState.update {
                it.copy(draftInput = "", responseState = AiResponseState.Loading)
            }

            try {
                val fullText = aiService.streamStudyResponse(
                    history = priorTurns,
                    userPrompt = prompt,
                    lens = currentLens,
                    language = effectiveLang,
                    contextPassage = passage
                ) { partial ->
                    _uiState.update {
                        it.copy(responseState = AiResponseState.Streaming(partial))
                    }
                }

                if (fullText.isNotBlank()) {
                    aiStudioDao.insertMessage(
                        AiMessageEntity(
                            conversationId = convId,
                            isUser = false,
                            text = fullText,
                            lens = currentLens.name,
                            languageCode = effectiveLang.code,
                            quotedReference = passage?.referenceLabel.orEmpty(),
                            quotedScriptureText = quoteText,
                            quotedTranslationCode = quoteCode
                        )
                    )
                    aiStudioDao.touchConversation(convId)
                    _uiState.update { it.copy(responseState = AiResponseState.Idle) }
                } else {
                    _uiState.update {
                        it.copy(
                            responseState = AiResponseState.Error(
                                "The study companion returned an empty response. Please try again.",
                                failedPrompt = prompt
                            )
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI study response timed out", e)
                _uiState.update {
                    it.copy(
                        responseState = AiResponseState.Error(
                            "The request timed out. Check your connection and retry — offline Bible reading remains available.",
                            failedPrompt = prompt
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI study companion failed", e)
                _uiState.update {
                    it.copy(
                        responseState = AiResponseState.Error(
                            e.localizedMessage
                                ?: "Unable to reach the AI Study Companion right now. Offline Bible reading remains available.",
                            failedPrompt = prompt
                        )
                    )
                }
            }
        }
    }

    fun retryLastFailed() {
        val failed = (_uiState.value.responseState as? AiResponseState.Error)?.failedPrompt ?: return
        _uiState.update { it.copy(responseState = AiResponseState.Idle) }
        sendPrompt(failed)
    }

    // ---------------------------------------------------------
    // 2. STUDY MODES (6 dedicated experiences + 10-part Verse Study)
    // ---------------------------------------------------------

    fun runStudyMode(
        mode: AiStudyMode,
        rawTarget: String,
        explicitPassage: AiContextPassage? = null,
        compareTranslationOverride: String? = null
    ) {
        val target = rawTarget.trim()
        if (target.isEmpty()) {
            _uiState.update {
                it.copy(studyModeState = StudyModeResultState.Error("Enter a verse, chapter, book, character, or topic to study."))
            }
            return
        }

        viewModelScope.launch {
            val rateError = checkRateLimitOrMessage()
            if (rateError != null) {
                _uiState.update { it.copy(studyModeState = StudyModeResultState.Error(rateError)) }
                return@launch
            }

            val lang = _uiState.value.language
            _uiState.update {
                it.copy(
                    selectedStudyMode = mode,
                    studyTargetInput = target,
                    studyModeState = StudyModeResultState.Loading,
                    studyVerification = null
                )
            }

            try {
                if (mode == AiStudyMode.VERSE_STUDY) {
                    val resolvedPassage = explicitPassage
                        ?: resolvePassageFromLocalDb(target)
                        ?: run {
                            // If not parseable as an exact verse ref, still allow free-form Verse Study text
                            val streamed = aiService.streamStudyMode(
                                mode = mode,
                                targetLabel = target,
                                primaryScriptureText = "",
                                primaryTranslationCode = defaultTranslationCode,
                                comparisonScriptureText = null,
                                comparisonTranslationCode = null,
                                language = lang
                            ) { partial ->
                                _uiState.update {
                                    it.copy(studyModeState = StudyModeResultState.StreamingText(mode, target, partial))
                                }
                            }
                            _uiState.update {
                                it.copy(studyModeState = StudyModeResultState.TextSuccess(mode, target, streamed))
                            }
                            return@launch
                        }

                    val analysis = aiService.generateContextualVerseAnalysis(resolvedPassage, lang)
                    val verification = ScriptureReferenceVerifier.verifyExplicitList(
                        references = analysis.relatedScriptures,
                        bibleDao = bibleDao,
                        preferredTranslation = defaultTranslationCode
                    )
                    saveStudyModeToHistory(
                        mode = mode,
                        title = "Verse Study: ${analysis.reference}",
                        body = AiJsonParsers.formatContextualAnalysisAsMarkdown(analysis),
                        passage = resolvedPassage,
                        structuredJson = AiJsonParsers.serializeContextualAnalysis(analysis),
                        language = lang
                    )
                    _uiState.update {
                        it.copy(
                            studyModeState = StudyModeResultState.VerseAnalysisSuccess(analysis),
                            studyVerification = verification
                        )
                    }
                } else {
                    val primaryPassage = explicitPassage ?: resolvePassageFromLocalDb(target)
                    val compCode = (compareTranslationOverride ?: _uiState.value.studyCompareTranslation).trim()
                    var compText: String? = null
                    var usedCompCode: String? = null
                    if (mode == AiStudyMode.COMPARATIVE_STUDY && primaryPassage != null && compCode.isNotBlank()) {
                        val endV = primaryPassage.endVerse ?: primaryPassage.startVerse
                        val compVerses = bibleDao.getVerseRange(
                            compCode,
                            primaryPassage.usfmCode,
                            primaryPassage.chapterNumber,
                            primaryPassage.startVerse,
                            endV
                        )
                        if (compVerses.isNotEmpty()) {
                            compText = compVerses.joinToString(" ") { "[${it.verseNumber}] ${it.text}" }
                            usedCompCode = compCode
                        }
                    }

                    val useShona = lang == AiLanguage.SHONA && !primaryPassage?.shonaDirectText.isNullOrBlank()
                    val primText = if (useShona) primaryPassage.shonaDirectText else primaryPassage?.directText.orEmpty()
                    val primCode = if (useShona) "SNA" else primaryPassage?.translationCode ?: defaultTranslationCode

                    val fullText = aiService.streamStudyMode(
                        mode = mode,
                        targetLabel = target,
                        primaryScriptureText = primText,
                        primaryTranslationCode = primCode,
                        comparisonScriptureText = compText,
                        comparisonTranslationCode = usedCompCode,
                        language = lang
                    ) { partial ->
                        _uiState.update {
                            it.copy(studyModeState = StudyModeResultState.StreamingText(mode, target, partial))
                        }
                    }

                    val verification = ScriptureReferenceVerifier.verifyReferencesInText(
                        text = fullText,
                        bibleDao = bibleDao,
                        preferredTranslation = primCode
                    )
                    saveStudyModeToHistory(
                        mode = mode,
                        title = "${mode.label}: $target",
                        body = fullText,
                        passage = primaryPassage,
                        structuredJson = "",
                        language = lang
                    )
                    _uiState.update {
                        it.copy(
                            studyModeState = StudyModeResultState.TextSuccess(
                                mode = mode,
                                target = target,
                                text = fullText,
                                quoteRef = primaryPassage?.referenceLabel.orEmpty(),
                                quoteText = primText,
                                quoteTranslation = if (primText.isNotBlank()) primCode else ""
                            ),
                            studyVerification = verification
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Study mode timed out", e)
                _uiState.update {
                    it.copy(studyModeState = StudyModeResultState.Error("Study timed out. Please retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study mode failed", e)
                _uiState.update {
                    it.copy(
                        studyModeState = StudyModeResultState.Error(
                            e.localizedMessage ?: "Unable to complete study right now."
                        )
                    )
                }
            }
        }
    }

    private suspend fun saveStudyModeToHistory(
        mode: AiStudyMode,
        title: String,
        body: String,
        passage: AiContextPassage?,
        structuredJson: String,
        language: AiLanguage
    ) {
        val convId = aiStudioDao.insertConversation(
            AiConversationEntity(
                title = title.take(64),
                mode = mode.name,
                languageCode = language.code,
                contextReference = passage?.referenceLabel.orEmpty()
            )
        )
        aiStudioDao.insertMessage(
            AiMessageEntity(
                conversationId = convId,
                isUser = false,
                text = body,
                lens = mode.name,
                languageCode = language.code,
                quotedReference = passage?.referenceLabel.orEmpty(),
                quotedScriptureText = if (language == AiLanguage.SHONA && !passage?.shonaDirectText.isNullOrBlank()) {
                    passage.shonaDirectText
                } else {
                    passage?.directText.orEmpty()
                },
                quotedTranslationCode = if (language == AiLanguage.SHONA && !passage?.shonaDirectText.isNullOrBlank()) {
                    "SNA"
                } else {
                    passage?.translationCode.orEmpty()
                },
                structuredJson = structuredJson
            )
        )
    }

    fun saveStudyResultToNotebook(title: String, body: String, reference: String = "") {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val parsed = if (reference.isNotBlank()) BibleSearchEngine.parseReference(reference) else null
            studyDao.insertNote(
                NoteEntity(
                    noteType = if (parsed?.startVerse != null) "VERSE" else "GENERAL",
                    usfmCode = parsed?.usfmCode,
                    chapterNumber = parsed?.chapterNumber,
                    verseNumber = parsed?.startVerse,
                    title = title.trim().ifBlank { "AI Study Note" },
                    body = "$body\n\n---\n_Generated with ORIA AI Study Companion. Verify against Scripture._",
                    tags = "ai-study",
                    attachedReferences = parsed?.let {
                        val bookName = CanonicalBibleCatalog.byUsfmCode[it.usfmCode]?.englishName ?: it.usfmCode
                        "$bookName ${it.chapterNumber}" + (it.startVerse?.let { v -> ":$v" } ?: "")
                    }.orEmpty(),
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    // ---------------------------------------------------------
    // 3. SERMON PREPARATION
    // ---------------------------------------------------------

    fun generateSermon(topicOrRef: String, audience: String) {
        val clean = topicOrRef.trim()
        if (clean.isEmpty()) {
            _uiState.update { it.copy(sermonState = GeneratorState.Error("Enter a Scripture passage or sermon topic.")) }
            return
        }
        viewModelScope.launch {
            val rateError = checkRateLimitOrMessage()
            if (rateError != null) {
                _uiState.update { it.copy(sermonState = GeneratorState.Error(rateError)) }
                return@launch
            }
            _uiState.update { it.copy(sermonState = GeneratorState.Loading) }
            try {
                val lang = _uiState.value.language
                val passage = resolvePassageFromLocalDb(clean)
                val useShona = lang == AiLanguage.SHONA && !passage?.shonaDirectText.isNullOrBlank()
                val text = if (useShona) passage.shonaDirectText else passage?.directText.orEmpty()
                val code = if (useShona) "SNA" else passage?.translationCode ?: defaultTranslationCode

                val draft = aiService.generateSermon(clean, text, code, audience.ifBlank { "Church Congregation" }, lang)
                val entity = SermonEntity(
                    title = draft.title,
                    mainReference = passage?.referenceLabel ?: draft.mainReference,
                    mainScriptureText = text,
                    mainTranslationCode = if (text.isNotBlank()) code else "",
                    audience = audience.ifBlank { "Church Congregation" },
                    introduction = draft.introduction,
                    mainPointsText = draft.mainPoints.joinToString("\n\n"),
                    supportingScripturesText = draft.supportingScriptures.joinToString("\n"),
                    historicalContext = draft.historicalContext,
                    illustrationsText = draft.illustrations.joinToString("\n\n"),
                    practicalApplicationsText = draft.practicalApplications.joinToString("\n"),
                    conclusion = draft.conclusion,
                    discussionQuestionsText = draft.discussionQuestions.joinToString("\n"),
                    prayerPointsText = draft.prayerPoints.joinToString("\n"),
                    languageCode = lang.code
                )
                _uiState.update { it.copy(sermonState = GeneratorState.Ready(entity)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Sermon generation failed", e)
                _uiState.update {
                    it.copy(sermonState = GeneratorState.Error(e.localizedMessage ?: "Unable to draft sermon right now."))
                }
            }
        }
    }

    fun saveSermon(sermon: SermonEntity) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = sermon.copy(updatedAt = now, createdAt = if (sermon.id == 0L) now else sermon.createdAt)
            val id = aiStudioDao.upsertSermon(updated)
            _uiState.update { it.copy(sermonState = GeneratorState.Ready(updated.copy(id = id))) }
        }
    }

    fun openSermon(sermon: SermonEntity) {
        _uiState.update { it.copy(sermonState = GeneratorState.Ready(sermon)) }
    }

    fun deleteSermon(id: Long) {
        viewModelScope.launch {
            aiStudioDao.deleteSermon(id)
            val active = (_uiState.value.sermonState as? GeneratorState.Ready)?.data
            if (active?.id == id) {
                _uiState.update { it.copy(sermonState = GeneratorState.Idle) }
            }
        }
    }

    fun clearSermonDraft() {
        _uiState.update { it.copy(sermonState = GeneratorState.Idle) }
    }

    // ---------------------------------------------------------
    // 4. BIBLE LESSON CREATOR
    // ---------------------------------------------------------

    fun generateLesson(lessonType: LessonType, audienceAge: String, topicOrRef: String) {
        val clean = topicOrRef.trim()
        if (clean.isEmpty()) {
            _uiState.update { it.copy(lessonState = GeneratorState.Error("Enter a passage or lesson topic.")) }
            return
        }
        viewModelScope.launch {
            val rateError = checkRateLimitOrMessage()
            if (rateError != null) {
                _uiState.update { it.copy(lessonState = GeneratorState.Error(rateError)) }
                return@launch
            }
            _uiState.update { it.copy(lessonState = GeneratorState.Loading) }
            try {
                val lang = _uiState.value.language
                val passage = resolvePassageFromLocalDb(clean)
                val useShona = lang == AiLanguage.SHONA && !passage?.shonaDirectText.isNullOrBlank()
                val text = if (useShona) passage.shonaDirectText else passage?.directText.orEmpty()
                val code = if (useShona) "SNA" else passage?.translationCode ?: defaultTranslationCode
                val audience = audienceAge.trim().ifBlank { lessonType.defaultAudience }

                val draft = aiService.generateLesson(lessonType, audience, clean, text, code, lang)
                val entity = BibleLessonEntity(
                    title = draft.title,
                    lessonType = lessonType.name,
                    audienceAge = audience,
                    passageReference = passage?.referenceLabel ?: clean,
                    scriptureText = text,
                    translationCode = if (text.isNotBlank()) code else "",
                    objective = draft.objective,
                    introduction = draft.introduction,
                    teachingPointsText = draft.teachingPoints.joinToString("\n\n"),
                    activitiesText = draft.activities.joinToString("\n\n"),
                    discussionQuestionsText = draft.discussionQuestions.joinToString("\n"),
                    application = draft.application,
                    closingPrayer = draft.closingPrayer,
                    languageCode = lang.code
                )
                _uiState.update { it.copy(lessonState = GeneratorState.Ready(entity)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lesson generation failed", e)
                _uiState.update {
                    it.copy(lessonState = GeneratorState.Error(e.localizedMessage ?: "Unable to create lesson right now."))
                }
            }
        }
    }

    fun saveLesson(lesson: BibleLessonEntity) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = lesson.copy(updatedAt = now, createdAt = if (lesson.id == 0L) now else lesson.createdAt)
            val id = aiStudioDao.upsertLesson(updated)
            _uiState.update { it.copy(lessonState = GeneratorState.Ready(updated.copy(id = id))) }
        }
    }

    fun openLesson(lesson: BibleLessonEntity) {
        _uiState.update { it.copy(lessonState = GeneratorState.Ready(lesson)) }
    }

    fun deleteLesson(id: Long) {
        viewModelScope.launch {
            aiStudioDao.deleteLesson(id)
            val active = (_uiState.value.lessonState as? GeneratorState.Ready)?.data
            if (active?.id == id) {
                _uiState.update { it.copy(lessonState = GeneratorState.Idle) }
            }
        }
    }

    fun clearLessonDraft() {
        _uiState.update { it.copy(lessonState = GeneratorState.Idle) }
    }

    // ---------------------------------------------------------
    // 5. PRAYER ASSISTANT & JOURNAL
    // ---------------------------------------------------------

    fun generatePrayer(topic: String, scriptureRef: String, personalNote: String) {
        viewModelScope.launch {
            val rateError = checkRateLimitOrMessage()
            if (rateError != null) {
                _uiState.update { it.copy(prayerState = GeneratorState.Error(rateError)) }
                return@launch
            }
            _uiState.update { it.copy(prayerState = GeneratorState.Loading) }
            try {
                val lang = _uiState.value.language
                val passage = if (scriptureRef.isNotBlank()) resolvePassageFromLocalDb(scriptureRef) else null
                val useShona = lang == AiLanguage.SHONA && !passage?.shonaDirectText.isNullOrBlank()
                val text = if (useShona) passage.shonaDirectText else passage?.directText.orEmpty()
                val code = if (useShona) "SNA" else passage?.translationCode.orEmpty()

                val draft = aiService.generatePrayer(
                    topic = topic.ifBlank { "Guidance & Wisdom" },
                    scriptureRef = passage?.referenceLabel ?: scriptureRef.trim(),
                    scriptureText = text,
                    translationCode = code.ifBlank { defaultTranslationCode },
                    personalNote = personalNote.trim(),
                    language = lang
                )
                val entry = PrayerEntryEntity(
                    title = draft.title,
                    topic = topic.ifBlank { "Guidance & Wisdom" },
                    scriptureReference = passage?.referenceLabel ?: draft.scriptureReference,
                    scriptureText = text,
                    translationCode = if (text.isNotBlank()) code else "",
                    prayerBody = draft.prayerBody,
                    reflectionNote = draft.reflectionNote,
                    isAiDrafted = true,
                    languageCode = lang.code
                )
                _uiState.update { it.copy(prayerState = GeneratorState.Ready(entry)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Prayer generation failed", e)
                _uiState.update {
                    it.copy(prayerState = GeneratorState.Error(e.localizedMessage ?: "Unable to draft prayer right now."))
                }
            }
        }
    }

    fun savePrayer(entry: PrayerEntryEntity, encryptWithKeystore: Boolean = entry.isEncrypted) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val (storedBody, didEncrypt) = if (encryptWithKeystore) {
                OriaKeystoreVault.encryptIfAvailable(entry.prayerBody)
            } else {
                entry.prayerBody to false
            }
            val persisted = entry.copy(
                prayerBody = storedBody,
                isEncrypted = didEncrypt,
                updatedAt = now,
                createdAt = if (entry.id == 0L) now else entry.createdAt
            )
            val id = aiStudioDao.upsertPrayer(persisted)
            // Keep plaintext in UI ready state so the user can keep reading/editing seamlessly
            _uiState.update {
                it.copy(
                    prayerState = GeneratorState.Ready(
                        entry.copy(id = id, isEncrypted = didEncrypt, updatedAt = now, createdAt = persisted.createdAt)
                    )
                )
            }
        }
    }

    fun togglePrayerFavorite(entry: PrayerEntryEntity) {
        viewModelScope.launch {
            val (storedBody, didEncrypt) = if (entry.isEncrypted) {
                OriaKeystoreVault.encryptIfAvailable(entry.prayerBody)
            } else {
                entry.prayerBody to false
            }
            aiStudioDao.updatePrayer(
                entry.copy(
                    prayerBody = storedBody,
                    isEncrypted = didEncrypt,
                    isFavorite = !entry.isFavorite,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun togglePrayerAnswered(entry: PrayerEntryEntity) {
        viewModelScope.launch {
            val (storedBody, didEncrypt) = if (entry.isEncrypted) {
                OriaKeystoreVault.encryptIfAvailable(entry.prayerBody)
            } else {
                entry.prayerBody to false
            }
            aiStudioDao.updatePrayer(
                entry.copy(
                    prayerBody = storedBody,
                    isEncrypted = didEncrypt,
                    isAnswered = !entry.isAnswered,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deletePrayer(id: Long) {
        viewModelScope.launch {
            aiStudioDao.deletePrayer(id)
        }
    }

    fun clearPrayerDraft() {
        _uiState.update { it.copy(prayerState = GeneratorState.Idle) }
    }

    // ---------------------------------------------------------
    // 6. SCRIPTURE-GROUNDED BIBLE QUIZZES
    // ---------------------------------------------------------

    fun generateQuiz(
        scope: QuizScope,
        scopeLabel: String,
        difficulty: QuizDifficulty,
        questionType: QuizQuestionType,
        questionCount: Int
    ) {
        val cleanScope = scopeLabel.trim()
        if (cleanScope.isEmpty()) {
            _uiState.update { it.copy(quizState = GeneratorState.Error("Choose a passage, book, character, or topic first.")) }
            return
        }
        viewModelScope.launch {
            val rateError = checkRateLimitOrMessage()
            if (rateError != null) {
                _uiState.update { it.copy(quizState = GeneratorState.Error(rateError)) }
                return@launch
            }
            _uiState.update { it.copy(quizState = GeneratorState.Loading) }
            try {
                val lang = _uiState.value.language
                val passage = if (scope == QuizScope.CHAPTER || scope == QuizScope.BOOK) {
                    resolvePassageFromLocalDb(if (scope == QuizScope.BOOK && !cleanScope.any { it.isDigit() }) "$cleanScope 1" else cleanScope)
                } else null
                val useShona = lang == AiLanguage.SHONA && !passage?.shonaDirectText.isNullOrBlank()
                val groundedText = if (useShona) passage.shonaDirectText else passage?.directText.orEmpty()
                val code = if (useShona) "SNA" else passage?.translationCode ?: defaultTranslationCode

                val quiz = aiService.generateQuiz(
                    scope = scope,
                    scopeLabel = cleanScope,
                    difficulty = difficulty,
                    questionType = questionType,
                    questionCount = questionCount,
                    groundedScriptureText = groundedText,
                    translationCode = code,
                    language = lang
                )
                if (quiz.questions.isEmpty()) {
                    _uiState.update { it.copy(quizState = GeneratorState.Error("No quiz questions were generated. Please try another passage.")) }
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        quizState = GeneratorState.Ready(
                            ActiveQuizState(
                                quiz = quiz,
                                scopeType = scope,
                                difficulty = difficulty,
                                questionType = questionType
                            )
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _uiState.update {
                    it.copy(quizState = GeneratorState.Error(e.localizedMessage ?: "Unable to generate quiz right now."))
                }
            }
        }
    }

    /**
     * Generates a 100% offline Bible quiz grounded strictly in local SQLite verses.
     * Requires zero internet connection or AI quota.
     */
    fun generateOfflineQuiz(
        scopeLabel: String,
        difficulty: QuizDifficulty,
        questionCount: Int
    ) {
        val clean = scopeLabel.trim().ifBlank { "Psalm 23" }
        val normalized = if (!clean.any { it.isDigit() }) "$clean 1" else clean
        viewModelScope.launch {
            _uiState.update { it.copy(quizState = GeneratorState.Loading) }
            try {
                val draft = OfflineQuizGenerator.generateFromPassage(
                    bibleDao = bibleDao,
                    rawPassageRef = normalized,
                    translationCode = defaultTranslationCode,
                    difficulty = difficulty,
                    questionCount = questionCount
                )
                if (draft == null || draft.questions.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            quizState = GeneratorState.Error(
                                "Enter an installed chapter reference such as \"Psalm 23\", \"John 3\", or \"Romans 8\" for offline quiz practice."
                            )
                        )
                    }
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        quizState = GeneratorState.Ready(
                            ActiveQuizState(
                                quiz = draft,
                                scopeType = QuizScope.CHAPTER,
                                difficulty = difficulty,
                                questionType = QuizQuestionType.MIXED
                            )
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Offline quiz generation failed", e)
                _uiState.update {
                    it.copy(quizState = GeneratorState.Error("Unable to build offline quiz for \"$clean\"."))
                }
            }
        }
    }

    fun submitQuizAnswer(index: Int, answer: String) {
        val active = (_uiState.value.quizState as? GeneratorState.Ready)?.data ?: return
        if (index in active.revealedIndices) return
        val updatedAnswers = active.selectedAnswers + (index to answer)
        val updatedRevealed = active.revealedIndices + index
        _uiState.update {
            it.copy(
                quizState = GeneratorState.Ready(
                    active.copy(
                        selectedAnswers = updatedAnswers,
                        revealedIndices = updatedRevealed
                    )
                )
            )
        }
    }

    fun nextQuizQuestion() {
        val active = (_uiState.value.quizState as? GeneratorState.Ready)?.data ?: return
        if (active.currentIndex < active.quiz.questions.lastIndex) {
            _uiState.update {
                it.copy(quizState = GeneratorState.Ready(active.copy(currentIndex = active.currentIndex + 1)))
            }
        } else {
            val score = active.quiz.questions.indices.count { i ->
                val ans = active.selectedAnswers[i].orEmpty()
                AiJsonParsers.isQuizAnswerCorrect(active.quiz.questions[i], ans)
            }
            viewModelScope.launch {
                aiStudioDao.insertQuizAttempt(
                    QuizAttemptEntity(
                        title = active.quiz.title,
                        scopeType = active.scopeType.name,
                        scopeLabel = active.quiz.scopeLabel,
                        difficulty = active.difficulty.name,
                        questionType = active.questionType.name,
                        score = score,
                        totalQuestions = active.quiz.questions.size,
                        languageCode = _uiState.value.language.code
                    )
                )
            }
            _uiState.update {
                it.copy(quizState = GeneratorState.Ready(active.copy(isFinished = true)))
            }
        }
    }

    fun retryActiveQuiz() {
        val active = (_uiState.value.quizState as? GeneratorState.Ready)?.data ?: return
        _uiState.update {
            it.copy(
                quizState = GeneratorState.Ready(
                    active.copy(
                        currentIndex = 0,
                        selectedAnswers = emptyMap(),
                        revealedIndices = emptySet(),
                        isFinished = false
                    )
                )
            )
        }
    }

    fun closeActiveQuiz() {
        _uiState.update { it.copy(quizState = GeneratorState.Idle) }
    }

    fun deleteQuizAttempt(id: Long) {
        viewModelScope.launch {
            aiStudioDao.deleteQuizAttempt(id)
        }
    }

    fun clearQuizHistory() {
        viewModelScope.launch {
            aiStudioDao.clearQuizHistory()
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = OriaDatabase.getInstance(context.applicationContext)
                    return AiCompanionViewModel(
                        aiStudioDao = db.aiStudioDao(),
                        bibleDao = db.bibleDao(),
                        studyDao = db.studyDao(),
                        historyAndPlanDao = db.historyAndPlanDao()
                    ) as T
                }
            }
    }
}

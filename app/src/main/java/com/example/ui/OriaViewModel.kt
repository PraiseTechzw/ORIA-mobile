package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.designsystem.OriaReaderFont
import com.example.core.designsystem.OriaThemeMode
import com.example.core.security.OriaKeystoreVault
import com.example.data.local.BookEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.BookmarkFolderEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.DevotionalEntry
import com.example.data.local.FavouriteEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.MemoryVerseEntity
import com.example.data.local.NoteEntity
import com.example.data.local.OriaDatabase
import com.example.data.local.PreferenceKeys
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.ReadingPlanDayEntity
import com.example.data.local.ReadingPlanEntity
import com.example.data.local.ReadingSessionEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.TranslationEntity
import com.example.data.local.VerseEntity
import com.example.data.repository.OfflineLibraryStats
import com.example.data.repository.OriaRepository
import com.example.data.repository.ResolvedCrossReference
import com.example.data.repository.UserSettings
import com.example.domain.ai.AiContextPassage
import com.example.domain.ai.AiLanguage
import com.example.domain.ai.AiLaunchRequest
import com.example.domain.ai.AiStudyMode
import com.example.domain.ai.AiWorkspaceTab
import com.example.domain.audio.AudioPlaybackState
import com.example.domain.audio.AudioQueueItem
import com.example.domain.audio.ScriptureAudioService
import com.example.domain.bible.BibleEngine
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.bible.CrossReferenceEngine
import com.example.domain.bible.ImportProgress
import com.example.domain.bible.IntegrityReport
import com.example.domain.bible.SearchMatchMode
import com.example.domain.bible.SearchRequest
import com.example.domain.bible.SearchResponse
import com.example.domain.bible.SearchScope
import com.example.domain.bible.UsfmBibleImporter
import com.example.domain.bible.VerseOfTheDay
import com.example.domain.insights.ReadingInsightsCalculator
import com.example.domain.insights.ReadingInsightsData
import com.example.domain.memory.ReviewRating
import com.example.domain.plans.ReadingReminderScheduler
import com.example.domain.study.LocalRecommendation
import com.example.domain.study.LocalStudyRecommender
import com.example.domain.sync.LocalOnlySyncEngine
import com.example.domain.sync.SyncResult
import com.example.domain.sync.SyncStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BibleReaderState(
    val isLoading: Boolean = true,
    val translationCode: String = "KJV",
    val books: List<BookEntity> = emptyList(),
    val currentBook: BookEntity? = null,
    val chapters: List<ChapterEntity> = emptyList(),
    val currentChapter: ChapterEntity? = null,
    val verses: List<VerseEntity> = emptyList(),
    val scrollToVerseNumber: Int? = null,
    val errorMessage: String? = null
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val greeting: String = "",
    val verseOfTheDay: VerseOfTheDay? = null,
    val devotional: DevotionalEntry? = null,
    val isVotdBookmarked: Boolean = false,
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<VerseEntity> = emptyList(),
    val hasSearched: Boolean = false,
    val errorMessage: String? = null
)

data class PlanWithProgress(
    val plan: ReadingPlanEntity,
    val days: List<ReadingPlanDayEntity>,
    val completedDayNumbers: Set<Int>
) {
    val completedCount: Int get() = completedDayNumbers.size
    val progressFraction: Float
        get() = if (plan.totalDays <= 0) 0f else (completedCount.toFloat() / plan.totalDays.toFloat()).coerceIn(0f, 1f)
    val nextDay: ReadingPlanDayEntity?
        get() = days.firstOrNull { it.dayNumber !in completedDayNumbers } ?: days.lastOrNull()
}

data class ComparisonState(
    val isLoading: Boolean = false,
    val leftCode: String = "KJV",
    val rightCode: String = "",
    val usfmCode: String = "PSA",
    val leftBookName: String = "Psalms",
    val rightBookName: String = "",
    val chapterNumber: Int = 23,
    val maxChapters: Int = 150,
    val leftVerses: List<VerseEntity> = emptyList(),
    val rightVerses: List<VerseEntity> = emptyList(),
    val errorMessage: String? = null
)

data class CrossReferenceUiState(
    val isLoading: Boolean = false,
    val sourceVerse: VerseEntity? = null,
    val references: List<ResolvedCrossReference> = emptyList(),
    val errorMessage: String? = null
)

data class AdvancedSearchState(
    val query: String = "",
    val selectedTranslations: Set<String> = emptySet(),
    val scope: SearchScope = SearchScope.ALL,
    val bookUsfmCode: String? = null,
    val matchMode: SearchMatchMode = SearchMatchMode.ALL_WORDS,
    val response: SearchResponse = SearchResponse(),
    val isSearching: Boolean = false,
    val hasSearched: Boolean = false
)

class OriaViewModel(
    private val appContext: Context,
    val repository: OriaRepository,
    val audioService: ScriptureAudioService
) : ViewModel() {

    val settings: StateFlow<UserSettings> = repository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val translations: StateFlow<List<TranslationEntity>> = repository.observeTranslations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val installedTranslations: StateFlow<List<TranslationEntity>> = repository.observeInstalledTranslations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkFolders: StateFlow<List<BookmarkFolderEntity>> = repository.observeBookmarkFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favourites: StateFlow<List<FavouriteEntity>> = repository.observeFavourites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val highlights: StateFlow<List<HighlightEntity>> = repository.observeHighlights()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = repository.observeNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentHistory: StateFlow<List<ReadingHistoryEntity>> = repository.observeRecentHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHistory: StateFlow<List<ReadingHistoryEntity>> = repository.observeAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSessions: StateFlow<List<ReadingSessionEntity>> = repository.observeAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val insights: StateFlow<ReadingInsightsData> = combine(
        allHistory,
        allSessions,
        highlights
    ) { historyList, sessionList, highlightList ->
        ReadingInsightsCalculator.calculate(
            history = historyList,
            sessions = sessionList,
            highlights = highlightList
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadingInsightsData())

    val lastRead: StateFlow<ReadingHistoryEntity?> = repository.observeLastRead()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val uniqueChaptersRead: StateFlow<Int> = repository.observeUniqueChaptersReadCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repository.observeSearchHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plansWithProgress: StateFlow<List<PlanWithProgress>> = combine(
        repository.observePlans(),
        repository.observeAllPlanDays(),
        repository.observeAllProgress()
    ) { plans, days, progress ->
        val daysByPlan = days.groupBy { it.planId }
        val completedByPlan = progress.filter { it.isCompleted }.groupBy { it.planId }
            .mapValues { entry -> entry.value.map { it.dayNumber }.toSet() }
        plans.map { plan ->
            PlanWithProgress(
                plan = plan,
                days = daysByPlan[plan.id].orEmpty().sortedBy { it.dayNumber },
                completedDayNumbers = completedByPlan[plan.id].orEmpty()
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audioService.state
    val syncStatus: StateFlow<SyncStatus> = repository.syncStatus

    val memoryVerses: StateFlow<List<MemoryVerseEntity>> = repository.observeMemoryVerses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dueMemoryCount: StateFlow<Int> = repository.observeDueMemoryCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val localRecommendations: StateFlow<List<LocalRecommendation>> = combine(
        memoryVerses,
        plansWithProgress,
        lastRead
    ) { memList, plans, recent ->
        val activeNextDay = plans.firstOrNull { it.plan.isActive && !it.plan.isPaused }?.nextDay
        LocalStudyRecommender.buildRecommendations(
            dueMemoryCards = memList,
            nextPlanDay = activeNextDay,
            lastRead = recent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _libraryStats = MutableStateFlow(OfflineLibraryStats())
    val libraryStats: StateFlow<OfflineLibraryStats> = _libraryStats.asStateFlow()

    private val _importProgress = MutableStateFlow<ImportProgress?>(null)
    val importProgress: StateFlow<ImportProgress?> = _importProgress.asStateFlow()

    val seedingProgress: StateFlow<ImportProgress?> = OriaDatabase.seedingProgress

    private val _importError = MutableStateFlow<String?>(null)
    val importError: StateFlow<String?> = _importError.asStateFlow()

    private val _integrityReports = MutableStateFlow<Map<String, IntegrityReport>>(emptyMap())
    val integrityReports: StateFlow<Map<String, IntegrityReport>> = _integrityReports.asStateFlow()

    private val _comparisonState = MutableStateFlow(ComparisonState())
    val comparisonState: StateFlow<ComparisonState> = _comparisonState.asStateFlow()

    private val _crossRefState = MutableStateFlow(CrossReferenceUiState())
    val crossRefState: StateFlow<CrossReferenceUiState> = _crossRefState.asStateFlow()

    private val _advancedSearchState = MutableStateFlow(AdvancedSearchState())
    val advancedSearchState: StateFlow<AdvancedSearchState> = _advancedSearchState.asStateFlow()

    private val _homeState = MutableStateFlow(
        HomeUiState(
            greeting = repository.bibleEngine.greetingForHour(),
            devotional = repository.bibleEngine.selectDailyDevotional()
        )
    )
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _readerState = MutableStateFlow(BibleReaderState())
    val readerState: StateFlow<BibleReaderState> = _readerState.asStateFlow()

    private val _pendingAiPrompt = MutableStateFlow<String?>(null)
    val pendingAiPrompt: StateFlow<String?> = _pendingAiPrompt.asStateFlow()

    private val _pendingAiLaunch = MutableStateFlow<AiLaunchRequest?>(null)
    val pendingAiLaunch: StateFlow<AiLaunchRequest?> = _pendingAiLaunch.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val messages = _messages.asSharedFlow()

    init {
        initializeOfflineLibrary()
        observeBookmarkSyncForVotd()
    }

    private fun initializeOfflineLibrary() {
        viewModelScope.launch {
            try {
                // Wait until database seeding & first-run KJV USFM import complete
                val installed = repository.observeInstalledTranslations().first { it.isNotEmpty() }
                val currentSettings = repository.observeSettings().first()
                val preferredCode = installed.firstOrNull { it.code == currentSettings.defaultTranslation }?.code
                    ?: installed.first().code

                _libraryStats.value = repository.getOfflineLibraryStats()
                _advancedSearchState.value = _advancedSearchState.value.copy(
                    selectedTranslations = setOf(preferredCode)
                )
                audioService.setSpeechRate(currentSettings.audioSpeed)
                audioService.setPitch(currentSettings.audioPitch)
                if (currentSettings.audioVoiceName.isNotBlank()) {
                    audioService.selectVoice(currentSettings.audioVoiceName)
                }
                audioService.setVerseByVerseMode(currentSettings.audioVerseByVerse)
                audioService.setAutoAdvanceChapter(currentSettings.audioAutoAdvance)

                loadVerseOfTheDay(preferredCode)

                val latest = repository.observeLastRead().first()
                if (latest != null && installed.any { it.code == latest.translationCode }) {
                    loadChapter(
                        translationCode = latest.translationCode,
                        bookName = latest.bookName,
                        chapterNumber = latest.chapterNumber,
                        targetVerse = latest.verseNumber,
                        recordHistory = false
                    )
                } else {
                    loadChapterByUsfm(
                        translationCode = preferredCode,
                        usfmCode = "PSA",
                        chapterNumber = 23,
                        recordHistory = false
                    )
                }
            } catch (e: Exception) {
                _homeState.value = _homeState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Unable to open offline Scripture library."
                )
                _readerState.value = _readerState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Unable to load Bible text."
                )
            }
        }
    }

    private fun observeBookmarkSyncForVotd() {
        viewModelScope.launch {
            bookmarks.collect { list ->
                val votd = _homeState.value.verseOfTheDay ?: return@collect
                val bookmarked = list.any {
                    (it.bookName == votd.bookName || it.verseId.contains("_${votd.usfmCode}_")) &&
                        it.chapterNumber == votd.chapterNumber &&
                        it.verseNumber == votd.verseNumber
                }
                _homeState.value = _homeState.value.copy(isVotdBookmarked = bookmarked)
            }
        }
    }

    fun reloadDashboard() {
        viewModelScope.launch {
            _homeState.value = _homeState.value.copy(isLoading = true, errorMessage = null)
            try {
                val installed = repository.getInstalledTranslationsNow()
                val translation = installed.firstOrNull { it.code == settings.value.defaultTranslation }?.code
                    ?: installed.firstOrNull()?.code
                    ?: "KJV"
                loadVerseOfTheDay(translation)
                _libraryStats.value = repository.getOfflineLibraryStats()
            } catch (e: Exception) {
                _homeState.value = _homeState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Could not refresh dashboard."
                )
            }
        }
    }

    private suspend fun loadVerseOfTheDay(translationCode: String) {
        val votd = repository.getVerseOfTheDay(translationCode)
        val isSaved = votd != null && bookmarks.value.any {
            (it.bookName == votd.bookName || it.verseId.contains("_${votd.usfmCode}_")) &&
                it.chapterNumber == votd.chapterNumber &&
                it.verseNumber == votd.verseNumber
        }
        _homeState.value = _homeState.value.copy(
            isLoading = false,
            greeting = repository.bibleEngine.greetingForHour(),
            verseOfTheDay = votd,
            devotional = repository.bibleEngine.selectDailyDevotional(),
            isVotdBookmarked = isSaved,
            errorMessage = null
        )
    }

    fun refreshGreetingAndDate() {
        _homeState.value = _homeState.value.copy(
            greeting = repository.bibleEngine.greetingForHour(),
            devotional = repository.bibleEngine.selectDailyDevotional()
        )
    }

    fun loadChapter(
        translationCode: String = _readerState.value.translationCode,
        bookName: String,
        chapterNumber: Int,
        targetVerse: Int? = null,
        recordHistory: Boolean = true
    ) {
        viewModelScope.launch {
            val englishSpec = CanonicalBibleCatalog.byEnglishName[bookName.lowercase()]
            if (englishSpec != null) {
                loadChapterByUsfmInternal(
                    translationCode = translationCode,
                    usfmCode = englishSpec.usfmCode,
                    chapterNumber = chapterNumber,
                    targetVerse = targetVerse,
                    recordHistory = recordHistory
                )
            } else {
                loadChapterByNameInternal(
                    translationCode = translationCode,
                    bookName = bookName,
                    chapterNumber = chapterNumber,
                    targetVerse = targetVerse,
                    recordHistory = recordHistory
                )
            }
        }
    }

    fun loadChapterByUsfm(
        translationCode: String = _readerState.value.translationCode,
        usfmCode: String,
        chapterNumber: Int,
        targetVerse: Int? = null,
        recordHistory: Boolean = true
    ) {
        viewModelScope.launch {
            loadChapterByUsfmInternal(translationCode, usfmCode, chapterNumber, targetVerse, recordHistory)
        }
    }

    private suspend fun loadChapterByUsfmInternal(
        translationCode: String,
        usfmCode: String,
        chapterNumber: Int,
        targetVerse: Int?,
        recordHistory: Boolean
    ) {
        _readerState.value = _readerState.value.copy(isLoading = true, errorMessage = null)
        try {
            val books = repository.getBooks(translationCode)
            val targetBook = books.firstOrNull { it.usfmCode == usfmCode } ?: books.firstOrNull()
            finishLoadingBook(translationCode, books, targetBook, chapterNumber, targetVerse, recordHistory)
        } catch (e: Exception) {
            _readerState.value = _readerState.value.copy(
                isLoading = false,
                errorMessage = e.localizedMessage ?: "Failed to load chapter."
            )
        }
    }

    private suspend fun loadChapterByNameInternal(
        translationCode: String,
        bookName: String,
        chapterNumber: Int,
        targetVerse: Int?,
        recordHistory: Boolean
    ) {
        _readerState.value = _readerState.value.copy(isLoading = true, errorMessage = null)
        try {
            val books = repository.getBooks(translationCode)
            val targetBook = books.firstOrNull { it.name.equals(bookName, ignoreCase = true) }
                ?: books.firstOrNull()
            finishLoadingBook(translationCode, books, targetBook, chapterNumber, targetVerse, recordHistory)
        } catch (e: Exception) {
            _readerState.value = _readerState.value.copy(
                isLoading = false,
                errorMessage = e.localizedMessage ?: "Failed to load chapter."
            )
        }
    }

    private suspend fun finishLoadingBook(
        translationCode: String,
        books: List<BookEntity>,
        targetBook: BookEntity?,
        chapterNumber: Int,
        targetVerse: Int?,
        recordHistory: Boolean
    ) {
        if (targetBook == null) {
            _readerState.value = _readerState.value.copy(
                isLoading = false,
                translationCode = translationCode,
                errorMessage = "$translationCode is not installed locally. Install it from the Translation Library."
            )
            return
        }
        val chapters = repository.getChapters(targetBook.id)
        val targetChapter = chapters.firstOrNull { it.chapterNumber == chapterNumber }
            ?: chapters.firstOrNull()
        if (targetChapter == null) {
            _readerState.value = _readerState.value.copy(
                isLoading = false,
                errorMessage = "Chapter not found in offline library."
            )
            return
        }
        val verses = repository.observeChapterVerses(targetBook.id, targetChapter.chapterNumber).first()

        _readerState.value = BibleReaderState(
            isLoading = false,
            translationCode = translationCode,
            books = books,
            currentBook = targetBook,
            chapters = chapters,
            currentChapter = targetChapter,
            verses = verses,
            scrollToVerseNumber = targetVerse
        )

        if (recordHistory) {
            repository.recordChapterRead(targetBook, targetChapter.chapterNumber, targetVerse ?: 1)
        }
    }

    fun consumeScrollToVerse() {
        if (_readerState.value.scrollToVerseNumber != null) {
            _readerState.value = _readerState.value.copy(scrollToVerseNumber = null)
        }
    }

    fun switchTranslation(newCode: String) {
        viewModelScope.launch {
            val installed = repository.getInstalledTranslationsNow()
            if (installed.none { it.code == newCode }) {
                _messages.emit("$newCode is not installed yet. Install it from Translation Library.")
                return@launch
            }
            repository.updatePreference(PreferenceKeys.DEFAULT_TRANSLATION, newCode)
            val currentUsfm = _readerState.value.currentBook?.usfmCode ?: "PSA"
            val currentChapter = _readerState.value.currentChapter?.chapterNumber ?: 23
            loadChapterByUsfmInternal(newCode, currentUsfm, currentChapter, targetVerse = null, recordHistory = false)
            loadVerseOfTheDay(newCode)
            _messages.emit("Switched to $newCode")
        }
    }

    fun navigateAdjacentChapter(forward: Boolean) {
        val state = _readerState.value
        val currentBook = state.currentBook ?: return
        val currentChapter = state.currentChapter ?: return
        val chapterIdx = state.chapters.indexOfFirst { it.id == currentChapter.id }
        val bookIdx = state.books.indexOfFirst { it.id == currentBook.id }

        if (forward) {
            if (chapterIdx in 0 until state.chapters.lastIndex) {
                loadChapterByUsfm(state.translationCode, currentBook.usfmCode, state.chapters[chapterIdx + 1].chapterNumber)
            } else if (bookIdx in 0 until state.books.lastIndex) {
                val nextBook = state.books[bookIdx + 1]
                loadChapterByUsfm(state.translationCode, nextBook.usfmCode, 1, recordHistory = true)
            } else {
                notifyMessage("Reached the end of Revelation")
            }
        } else {
            if (chapterIdx > 0) {
                loadChapterByUsfm(state.translationCode, currentBook.usfmCode, state.chapters[chapterIdx - 1].chapterNumber)
            } else if (bookIdx > 0) {
                val prevBook = state.books[bookIdx - 1]
                viewModelScope.launch {
                    val prevChapters = repository.getChapters(prevBook.id)
                    val lastChapterNum = prevChapters.lastOrNull()?.chapterNumber ?: 1
                    loadChapterByUsfmInternal(state.translationCode, prevBook.usfmCode, lastChapterNum, null, recordHistory = true)
                }
            } else {
                notifyMessage("Already at Genesis 1")
            }
        }
    }

    // Translation Library Management
    fun installTranslation(code: String, fromNetwork: Boolean = false) {
        if (_importProgress.value != null) {
            notifyMessage("Another translation import is already in progress.")
            return
        }
        viewModelScope.launch {
            _importError.value = null
            try {
                val report = if (fromNetwork) {
                    repository.downloadAndInstallTranslation(code) { progress ->
                        _importProgress.value = progress
                    }
                } else {
                    repository.installTranslationFromAsset(code) { progress ->
                        _importProgress.value = progress
                    }
                }
                _integrityReports.value = _integrityReports.value + (code to report)
                _libraryStats.value = repository.getOfflineLibraryStats()
                if (_readerState.value.verses.isEmpty() || _readerState.value.errorMessage != null) {
                    val usfm = _readerState.value.currentBook?.usfmCode ?: "PSA"
                    val ch = _readerState.value.currentChapter?.chapterNumber ?: 23
                    repository.updatePreference(PreferenceKeys.DEFAULT_TRANSLATION, code)
                    loadChapterByUsfmInternal(code, usfm, ch, targetVerse = null, recordHistory = false)
                    loadVerseOfTheDay(code)
                }
                _messages.emit("Installed $code · ${report.bookCount} books verified offline")
            } catch (e: Exception) {
                val base = e.localizedMessage ?: "Failed to install $code."
                val msg = if (fromNetwork && !base.contains("Install Offline", ignoreCase = true)) {
                    "$code online download failed ($base). Tap 'Install Offline' for the verified 66-book bundled copy."
                } else {
                    base
                }
                _importError.value = msg
                _messages.emit(msg)
            } finally {
                _importProgress.value = null
            }
        }
    }

    fun installAllTranslations() {
        if (_importProgress.value != null) return
        viewModelScope.launch {
            _importError.value = null
            try {
                val pending = repository.getTranslationsNow().filter {
                    !it.isInstalled || it.bookCount < CanonicalBibleCatalog.EXPECTED_BOOK_COUNT
                }
                if (pending.isEmpty()) {
                    _messages.emit("All ${CanonicalBibleCatalog.translations.size} translations are already installed offline.")
                    return@launch
                }
                for (tr in pending) {
                    val report = repository.installTranslationFromAsset(tr.code) { progress ->
                        _importProgress.value = progress
                    }
                    _integrityReports.value = _integrityReports.value + (tr.code to report)
                }
                _libraryStats.value = repository.getOfflineLibraryStats()
                _messages.emit("All ${pending.size} remaining translations installed & verified!")
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Bulk import interrupted."
                _importError.value = msg
                _messages.emit(msg)
            } finally {
                _importProgress.value = null
            }
        }
    }

    fun uninstallTranslation(code: String) {
        viewModelScope.launch {
            val installed = repository.getInstalledTranslationsNow()
            if (installed.size <= 1) {
                _messages.emit("Keep at least one installed translation for offline reading.")
                return@launch
            }
            repository.uninstallTranslation(code)
            _integrityReports.value = _integrityReports.value - code
            val remaining = repository.getInstalledTranslationsNow()
            if (settings.value.defaultTranslation == code || _readerState.value.translationCode == code) {
                val fallback = remaining.first().code
                repository.updatePreference(PreferenceKeys.DEFAULT_TRANSLATION, fallback)
                val usfm = _readerState.value.currentBook?.usfmCode ?: "PSA"
                val ch = _readerState.value.currentChapter?.chapterNumber ?: 23
                loadChapterByUsfmInternal(fallback, usfm, ch, null, recordHistory = false)
                loadVerseOfTheDay(fallback)
            }
            if (settings.value.compareTranslation == code) {
                repository.updatePreference(PreferenceKeys.COMPARE_TRANSLATION, "")
            }
            _libraryStats.value = repository.getOfflineLibraryStats()
            _messages.emit("Removed $code from local storage")
        }
    }

    fun verifyTranslation(code: String) {
        viewModelScope.launch {
            try {
                val report = repository.verifyTranslationIntegrity(code)
                repository.reconcileTranslationStats(code, report)
                _integrityReports.value = _integrityReports.value + (code to report)
                _libraryStats.value = repository.getOfflineLibraryStats()
                if (report.bookCount < CanonicalBibleCatalog.EXPECTED_BOOK_COUNT) {
                    val hint = "$code has ${report.bookCount}/66 books locally. Tap 'Repair Offline' to reinstall the complete 66-book Bible."
                    _importError.value = hint
                    _messages.emit(hint)
                } else {
                    _messages.emit("${code}: ${report.summaryLine()}")
                }
            } catch (e: Exception) {
                _messages.emit("Verification failed for $code: ${e.localizedMessage}")
            }
        }
    }

    fun dismissImportError() {
        _importError.value = null
    }

    // Parallel Translation Comparison
    fun loadComparison(
        leftCode: String = _readerState.value.translationCode,
        rightCode: String? = null,
        usfmCode: String = _readerState.value.currentBook?.usfmCode ?: "PSA",
        chapterNumber: Int = _readerState.value.currentChapter?.chapterNumber ?: 23
    ) {
        viewModelScope.launch {
            val installed = repository.getInstalledTranslationsNow()
            if (installed.size < 2) {
                _comparisonState.value = ComparisonState(
                    leftCode = leftCode,
                    rightCode = "",
                    usfmCode = usfmCode,
                    chapterNumber = chapterNumber,
                    errorMessage = "Install at least two translations (e.g., WEB, ASV, Shona, or Ndebele) in the Translation Library to compare side by side."
                )
                return@launch
            }
            val savedRight = settings.value.compareTranslation
            val resolvedLeft = installed.firstOrNull { it.code == leftCode }?.code ?: installed.first().code
            val resolvedRight = rightCode?.takeIf { code -> code != resolvedLeft && installed.any { it.code == code } }
                ?: savedRight.takeIf { code -> code != resolvedLeft && installed.any { it.code == code } }
                ?: installed.first { it.code != resolvedLeft }.code

            _comparisonState.value = _comparisonState.value.copy(
                isLoading = true,
                leftCode = resolvedLeft,
                rightCode = resolvedRight,
                usfmCode = usfmCode,
                chapterNumber = chapterNumber,
                errorMessage = null
            )

            repository.updatePreference(PreferenceKeys.COMPARE_TRANSLATION, resolvedRight)

            val leftVerses = repository.getChapterVersesByUsfm(resolvedLeft, usfmCode, chapterNumber)
            val rightVerses = repository.getChapterVersesByUsfm(resolvedRight, usfmCode, chapterNumber)
            val spec = CanonicalBibleCatalog.byUsfmCode[usfmCode]

            if (leftVerses.isEmpty() || rightVerses.isEmpty()) {
                val missing = buildList {
                    if (leftVerses.isEmpty()) add(resolvedLeft)
                    if (rightVerses.isEmpty()) add(resolvedRight)
                }.joinToString(" and ")
                _comparisonState.value = _comparisonState.value.copy(
                    isLoading = false,
                    leftVerses = emptyList(),
                    rightVerses = emptyList(),
                    errorMessage = "$missing does not contain ${spec?.englishName ?: usfmCode} $chapterNumber locally."
                )
                return@launch
            }

            _comparisonState.value = ComparisonState(
                isLoading = false,
                leftCode = resolvedLeft,
                rightCode = resolvedRight,
                usfmCode = usfmCode,
                leftBookName = leftVerses.first().bookName,
                rightBookName = rightVerses.first().bookName,
                chapterNumber = chapterNumber,
                maxChapters = spec?.expectedChapters ?: 1,
                leftVerses = leftVerses,
                rightVerses = rightVerses
            )
        }
    }

    fun navigateComparisonChapter(forward: Boolean) {
        val st = _comparisonState.value
        val nextCh = if (forward) st.chapterNumber + 1 else st.chapterNumber - 1
        if (nextCh in 1..st.maxChapters) {
            loadComparison(st.leftCode, st.rightCode, st.usfmCode, nextCh)
        }
    }

    // Cross-References
    fun loadCrossReferences(verse: VerseEntity) {
        viewModelScope.launch {
            _crossRefState.value = CrossReferenceUiState(isLoading = true, sourceVerse = verse)
            try {
                val refs = repository.resolveCrossReferences(
                    translationCode = verse.translationCode,
                    usfmCode = verse.usfmCode,
                    chapterNumber = verse.chapterNumber,
                    verseNumber = verse.verseNumber
                )
                _crossRefState.value = CrossReferenceUiState(
                    isLoading = false,
                    sourceVerse = verse,
                    references = refs
                )
            } catch (e: Exception) {
                _crossRefState.value = CrossReferenceUiState(
                    isLoading = false,
                    sourceVerse = verse,
                    errorMessage = e.localizedMessage ?: "Unable to resolve cross-references."
                )
            }
        }
    }

    fun clearCrossReferences() {
        _crossRefState.value = CrossReferenceUiState()
    }

    suspend fun fetchCrossReferenceChain(
        usfmCode: String,
        chapterNumber: Int,
        verseNumber: Int
    ): List<ResolvedCrossReference> = repository.resolveCrossReferences(
        translationCode = _readerState.value.translationCode,
        usfmCode = usfmCode,
        chapterNumber = chapterNumber,
        verseNumber = verseNumber
    )

    fun playImportedAudioFile(uri: android.net.Uri, title: String) {
        audioService.playLocalAudioUri(uri, title)
    }

    // Advanced FTS4 Cross-Translation Search
    fun updateAdvancedSearchQuery(query: String) {
        _advancedSearchState.value = _advancedSearchState.value.copy(
            query = query,
            hasSearched = if (query.isBlank()) false else _advancedSearchState.value.hasSearched,
            response = if (query.isBlank()) SearchResponse() else _advancedSearchState.value.response
        )
    }

    fun setSearchScope(scope: SearchScope) {
        _advancedSearchState.value = _advancedSearchState.value.copy(scope = scope)
        if (_advancedSearchState.value.query.isNotBlank()) runAdvancedSearch(recordHistory = false)
    }

    fun setSearchBook(usfmCode: String?) {
        _advancedSearchState.value = _advancedSearchState.value.copy(
            scope = if (usfmCode != null) SearchScope.BOOK else SearchScope.ALL,
            bookUsfmCode = usfmCode
        )
        if (_advancedSearchState.value.query.isNotBlank()) runAdvancedSearch(recordHistory = false)
    }

    fun setSearchMatchMode(mode: SearchMatchMode) {
        _advancedSearchState.value = _advancedSearchState.value.copy(matchMode = mode)
        if (_advancedSearchState.value.query.isNotBlank()) runAdvancedSearch(recordHistory = false)
    }

    fun toggleSearchTranslation(code: String) {
        val current = _advancedSearchState.value.selectedTranslations
        val next = if (code in current) {
            if (current.size <= 1) current else current - code
        } else {
            current + code
        }
        _advancedSearchState.value = _advancedSearchState.value.copy(selectedTranslations = next)
        if (_advancedSearchState.value.query.isNotBlank()) runAdvancedSearch(recordHistory = false)
    }

    fun runAdvancedSearch(explicitQuery: String? = null, recordHistory: Boolean = true) {
        val st = _advancedSearchState.value
        val q = (explicitQuery ?: st.query).trim()
        if (q.isEmpty()) return
        viewModelScope.launch {
            val installedCodes = repository.getInstalledTranslationsNow().map { it.code }.toSet()
            val targets = st.selectedTranslations.filter { it in installedCodes }
                .ifEmpty { listOf(settings.value.defaultTranslation.takeIf { it in installedCodes } ?: installedCodes.firstOrNull() ?: "KJV") }
            _advancedSearchState.value = st.copy(
                query = q,
                selectedTranslations = targets.toSet(),
                isSearching = true,
                hasSearched = true
            )
            try {
                val res = repository.searchAdvanced(
                    request = SearchRequest(
                        rawQuery = q,
                        translationCodes = targets,
                        scope = st.scope,
                        bookUsfmCode = st.bookUsfmCode,
                        matchMode = st.matchMode,
                        limit = 140
                    ),
                    recordHistory = recordHistory
                )
                _advancedSearchState.value = _advancedSearchState.value.copy(
                    isSearching = false,
                    response = res
                )
            } catch (e: Exception) {
                _advancedSearchState.value = _advancedSearchState.value.copy(
                    isSearching = false,
                    response = SearchResponse()
                )
                _messages.emit("Search failed: ${e.localizedMessage ?: "unknown error"}")
            }
        }
    }

    fun clearAdvancedSearch() {
        _advancedSearchState.value = _advancedSearchState.value.copy(
            query = "",
            isSearching = false,
            hasSearched = false,
            response = SearchResponse()
        )
    }

    // Search
    fun updateSearchQuery(query: String) {
        _homeState.value = _homeState.value.copy(
            searchQuery = query,
            hasSearched = if (query.isBlank()) false else _homeState.value.hasSearched,
            searchResults = if (query.isBlank()) emptyList() else _homeState.value.searchResults
        )
    }

    fun executeSearch(explicitQuery: String? = null) {
        val q = (explicitQuery ?: _homeState.value.searchQuery).trim()
        if (q.isEmpty()) return
        viewModelScope.launch {
            _homeState.value = _homeState.value.copy(
                searchQuery = q,
                isSearching = true,
                hasSearched = true
            )
            try {
                val code = settings.value.defaultTranslation
                val results = repository.searchVerses(code, q)
                _homeState.value = _homeState.value.copy(
                    isSearching = false,
                    searchResults = results
                )
            } catch (_: Exception) {
                _homeState.value = _homeState.value.copy(
                    isSearching = false,
                    searchResults = emptyList()
                )
                _messages.emit("Search could not complete.")
            }
        }
    }

    fun clearSearch() {
        _homeState.value = _homeState.value.copy(
            searchQuery = "",
            isSearching = false,
            hasSearched = false,
            searchResults = emptyList()
        )
    }

    fun deleteSearchHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteSearchHistoryItem(id) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            repository.clearSearchHistory()
            _messages.emit("Search history cleared")
        }
    }

    fun clearReadingHistory() {
        viewModelScope.launch {
            repository.clearReadingHistory()
            _messages.emit("Reading history reset")
        }
    }

    // Bookmarks, Favourites, Highlights, Notes
    fun toggleBookmark(verse: VerseEntity) {
        viewModelScope.launch {
            val saved = repository.toggleBookmark(verse)
            _messages.emit(if (saved) "Bookmarked" else "Bookmark removed")
        }
    }

    fun addBookmarks(verses: List<VerseEntity>) {
        if (verses.isEmpty()) return
        viewModelScope.launch {
            repository.addBookmarks(verses)
            _messages.emit("Bookmarked ${verses.size} ${if (verses.size == 1) "verse" else "verses"}")
        }
    }

    fun toggleFavourite(verse: VerseEntity) {
        viewModelScope.launch {
            val saved = repository.toggleFavourite(verse)
            _messages.emit(if (saved) "Added to favourites" else "Removed from favourites")
        }
    }

    fun addFavourites(verses: List<VerseEntity>) {
        if (verses.isEmpty()) return
        viewModelScope.launch {
            repository.addFavourites(verses)
            _messages.emit("Added ${verses.size} ${if (verses.size == 1) "verse" else "verses"} to favourites")
        }
    }

    fun removeFavourite(verseId: String) {
        viewModelScope.launch {
            repository.removeFavourite(verseId)
            _messages.emit("Removed from favourites")
        }
    }

    fun toggleVotdBookmark() {
        val votd = _homeState.value.verseOfTheDay ?: return
        viewModelScope.launch {
            val book = repository.findBookByUsfm(votd.translationCode, votd.usfmCode)
                ?: repository.findBookByName(votd.translationCode, votd.bookName)
                ?: return@launch
            val verseId = "${book.id}_${votd.chapterNumber}_${votd.verseNumber}"
            val saved = repository.toggleBookmarkByDetails(
                verseId = verseId,
                translationCode = votd.translationCode,
                bookId = book.id,
                bookName = votd.bookName,
                chapterNumber = votd.chapterNumber,
                verseNumber = votd.verseNumber,
                verseText = votd.text
            )
            _messages.emit(if (saved) "Verse bookmarked" else "Bookmark removed")
        }
    }

    fun removeBookmark(verseId: String) {
        viewModelScope.launch {
            repository.removeBookmark(verseId)
            _messages.emit("Bookmark removed")
        }
    }

    fun removeBookmarkById(id: Long) {
        viewModelScope.launch {
            repository.removeBookmarkById(id)
            _messages.emit("Bookmark removed")
        }
    }

    fun createBookmarkFolder(name: String, description: String = "") {
        if (name.isBlank()) return
        viewModelScope.launch {
            try {
                repository.createBookmarkFolder(name, description)
                _messages.emit("Folder \"$name\" created")
            } catch (_: Exception) {
                _messages.emit("A folder with that name already exists")
            }
        }
    }

    fun updateBookmarkFolder(folder: BookmarkFolderEntity, name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updateBookmarkFolder(folder, name, description)
            _messages.emit("Folder updated")
        }
    }

    fun deleteBookmarkFolder(folderId: Long) {
        viewModelScope.launch {
            repository.deleteBookmarkFolder(folderId)
            _messages.emit("Folder deleted")
        }
    }

    fun saveCustomBookmark(
        verseId: String,
        translationCode: String,
        bookId: String,
        usfmCode: String,
        bookName: String,
        chapterNumber: Int,
        verseNumber: Int,
        endVerseNumber: Int?,
        bookmarkType: String,
        verseText: String,
        label: String,
        description: String,
        folderId: Long?
    ) {
        viewModelScope.launch {
            repository.saveCustomBookmark(
                verseId = verseId,
                translationCode = translationCode,
                bookId = bookId,
                usfmCode = usfmCode,
                bookName = bookName,
                chapterNumber = chapterNumber,
                verseNumber = verseNumber,
                endVerseNumber = endVerseNumber,
                bookmarkType = bookmarkType,
                verseText = verseText,
                label = label,
                description = description,
                folderId = folderId
            )
            _messages.emit("Bookmark saved")
        }
    }

    fun updateBookmark(bookmark: BookmarkEntity, label: String, description: String, folderId: Long?) {
        viewModelScope.launch {
            repository.updateBookmark(bookmark, label, description, folderId)
            _messages.emit("Bookmark updated")
        }
    }

    fun setHighlight(verse: VerseEntity, colorKey: String?, customColorHex: Long? = null) {
        viewModelScope.launch {
            repository.setHighlight(verse, colorKey, customColorHex)
            _messages.emit(if (colorKey == null && customColorHex == null) "Highlight removed" else "Verse highlighted")
        }
    }

    fun setHighlights(verses: List<VerseEntity>, colorKey: String?, customColorHex: Long? = null) {
        if (verses.isEmpty()) return
        viewModelScope.launch {
            repository.setHighlights(verses, colorKey, customColorHex)
            _messages.emit(
                if (colorKey == null && customColorHex == null) "Cleared highlights"
                else "Highlighted ${verses.size} ${if (verses.size == 1) "verse" else "verses"}"
            )
        }
    }

    fun addCustomHighlightColor(argbHex: Long) {
        viewModelScope.launch {
            val updated = (settings.value.customHighlightColors + argbHex).distinct().takeLast(10)
            repository.updatePreference(
                PreferenceKeys.CUSTOM_HIGHLIGHT_COLORS,
                updated.joinToString(",") { it.toString(16).uppercase() }
            )
            _messages.emit("Custom ink added")
        }
    }

    fun removeHighlight(verseId: String) {
        viewModelScope.launch {
            repository.removeHighlight(verseId)
            _messages.emit("Highlight removed")
        }
    }

    fun saveNote(
        verse: VerseEntity? = null,
        title: String,
        body: String,
        tags: String = "",
        noteType: String? = null,
        attachedReferences: String = "",
        bookNameOverride: String? = null,
        usfmCodeOverride: String? = null,
        chapterNumberOverride: Int? = null
    ) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            repository.saveNote(
                verse = verse,
                title = if (title.isBlank()) "Study Note" else title,
                body = body,
                tags = tags,
                noteType = noteType,
                attachedReferences = attachedReferences,
                bookNameOverride = bookNameOverride,
                usfmCodeOverride = usfmCodeOverride,
                chapterNumberOverride = chapterNumberOverride
            )
            _messages.emit("Note saved offline")
        }
    }

    fun updateNote(
        note: NoteEntity,
        title: String,
        body: String,
        tags: String,
        noteType: String = note.noteType,
        attachedReferences: String = note.attachedReferences
    ) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            repository.updateExistingNote(
                note = note,
                title = if (title.isBlank()) "Study Note" else title,
                body = body,
                tags = tags,
                noteType = noteType,
                attachedReferences = attachedReferences
            )
            _messages.emit("Note updated")
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            repository.deleteNote(id)
            _messages.emit("Note deleted")
        }
    }

    fun recordReadingSession(book: BookEntity, chapterNumber: Int, startedAt: Long, durationSeconds: Int) {
        viewModelScope.launch {
            repository.recordReadingSession(book, chapterNumber, startedAt, durationSeconds)
        }
    }

    // Plans
    fun togglePlanDayCompleted(planId: String, dayNumber: Int, completed: Boolean) {
        viewModelScope.launch {
            repository.setPlanDayCompleted(planId, dayNumber, completed)
            if (completed) {
                _messages.emit("Day $dayNumber completed")
            }
        }
    }

    fun setActivePlan(planId: String) {
        viewModelScope.launch {
            repository.setActivePlan(planId)
            _messages.emit("Active reading plan updated")
        }
    }

    fun setPlanPaused(planId: String, paused: Boolean) {
        viewModelScope.launch {
            repository.setPlanPaused(planId, paused)
            _messages.emit(if (paused) "Plan paused" else "Plan resumed")
        }
    }

    fun catchUpPlan(pwp: PlanWithProgress) {
        viewModelScope.launch {
            val todayEpoch = System.currentTimeMillis() / 86_400_000L
            // Shift start date so the next uncompleted day aligns cleanly with today
            val adjustedStart = todayEpoch - pwp.completedCount.toLong()
            repository.setPlanStartDate(pwp.plan.id, adjustedStart)
            _messages.emit("Schedule adjusted to catch up from Day ${pwp.completedCount + 1}")
        }
    }

    fun setPlanReminder(plan: ReadingPlanEntity, enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setPlanReminder(plan.id, enabled, hour, minute)
            if (enabled) {
                ReadingReminderScheduler.scheduleDailyReminder(
                    context = appContext,
                    planId = plan.id,
                    planTitle = plan.title,
                    hour = hour,
                    minute = minute
                )
                _messages.emit(String.format("Reminder set for %02d:%02d", hour, minute))
            } else {
                ReadingReminderScheduler.cancelReminder(appContext, plan.id)
                _messages.emit("Reminder turned off")
            }
        }
    }

    fun createCustomPlan(
        title: String,
        description: String,
        scope: String,
        totalDays: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        viewModelScope.launch {
            val plan = repository.createCustomPlan(
                title = title,
                description = description,
                scope = scope,
                totalDays = totalDays,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            )
            if (reminderEnabled) {
                ReadingReminderScheduler.scheduleDailyReminder(
                    context = appContext,
                    planId = plan.id,
                    planTitle = plan.title,
                    hour = reminderHour,
                    minute = reminderMinute
                )
            }
            _messages.emit("Created plan \"${plan.title}\"")
        }
    }

    fun deleteCustomPlan(planId: String) {
        viewModelScope.launch {
            ReadingReminderScheduler.cancelReminder(appContext, planId)
            repository.deleteCustomPlan(planId)
            _messages.emit("Custom plan deleted")
        }
    }

    // Preferences & Themes
    fun setThemeMode(mode: OriaThemeMode) {
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.THEME_MODE, mode.storageKey)
        }
    }

    fun cycleThemeMode() {
        val current = settings.value.themeMode
        val next = when (current) {
            OriaThemeMode.LIGHT -> OriaThemeMode.SEPIA
            OriaThemeMode.SEPIA -> OriaThemeMode.DARK
            OriaThemeMode.DARK -> OriaThemeMode.AMOLED
            OriaThemeMode.AMOLED -> OriaThemeMode.LIGHT
        }
        setThemeMode(next)
    }

    fun setFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.55f)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.FONT_SCALE, clamped.toString())
        }
    }

    fun setReaderFont(font: OriaReaderFont) {
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.READER_FONT, font.storageKey)
        }
    }

    fun setLineSpacingMultiplier(multiplier: Float) {
        val clamped = multiplier.coerceIn(1.25f, 2.1f)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.LINE_SPACING, clamped.toString())
        }
    }

    fun setParagraphSpacingDp(dp: Float) {
        val clamped = dp.coerceIn(4f, 24f)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.PARAGRAPH_SPACING, clamped.toString())
        }
    }

    fun setHorizontalMarginDp(dp: Float) {
        val clamped = dp.coerceIn(10f, 34f)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.HORIZONTAL_MARGIN, clamped.toString())
        }
    }

    fun setFullScreenReading(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.FULL_SCREEN_READING, enabled.toString())
        }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.KEEP_SCREEN_AWAKE, enabled.toString())
        }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.USER_DISPLAY_NAME, name.trim())
            _messages.emit("Display name saved")
        }
    }

    fun setShowVerseNumbers(show: Boolean) {
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.SHOW_VERSE_NUMBERS, show.toString())
        }
    }

    fun setShowSectionHeadings(show: Boolean) {
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.SHOW_SECTION_HEADINGS, show.toString())
        }
    }

    fun setAudioSpeed(rate: Float) {
        val clamped = ScriptureAudioService.clampSpeechRate(rate)
        audioService.setSpeechRate(clamped)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.AUDIO_SPEED, clamped.toString())
        }
    }

    fun setAudioPitch(pitch: Float) {
        val clamped = ScriptureAudioService.clampPitch(pitch)
        audioService.setPitch(clamped)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.AUDIO_PITCH, clamped.toString())
        }
    }

    fun selectAudioVoice(voiceName: String) {
        audioService.selectVoice(voiceName)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.AUDIO_VOICE_NAME, voiceName)
        }
    }

    fun previewAudioVoice(voiceName: String) {
        audioService.previewVoice(voiceName)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.AUDIO_VOICE_NAME, voiceName)
        }
    }

    fun previewCurrentAudioVoice() {
        audioService.previewCurrentVoice()
    }

    fun applyNarratorPersona(persona: com.example.domain.audio.NarratorPersona) {
        audioService.applyPersona(persona)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.AUDIO_PITCH, ScriptureAudioService.clampPitch(persona.pitch).toString())
            repository.updatePreference(PreferenceKeys.AUDIO_SPEED, ScriptureAudioService.clampSpeechRate(persona.speechRate).toString())
        }
    }

    fun setAudioVerseByVerse(enabled: Boolean) {
        audioService.setVerseByVerseMode(enabled)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.AUDIO_VERSE_BY_VERSE, enabled.toString())
        }
    }

    fun setAudioAutoAdvance(enabled: Boolean) {
        audioService.setAutoAdvanceChapter(enabled)
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.AUDIO_AUTO_ADVANCE, enabled.toString())
        }
    }

    fun setAudioSleepTimer(minutes: Int) = audioService.setSleepTimer(minutes)

    fun playChapterAudio(
        verseByVerse: Boolean = settings.value.audioVerseByVerse,
        startVerseNumber: Int? = null
    ) {
        val st = _readerState.value
        val book = st.currentBook ?: return
        val chapter = st.currentChapter ?: return
        val readable = st.verses.filterNot { it.isOmittedInEdition || it.text.isBlank() }
        if (readable.isEmpty()) return

        val title = "${book.name} ${chapter.chapterNumber}"
        val activePersona = ScriptureAudioService.NARRATOR_PERSONAS.firstOrNull {
            it.id == audioState.value.activePersonaId
        }
        val pauseScale = activePersona?.pauseMultiplier ?: 1.0f
        val targetStartIdx = if (startVerseNumber != null) {
            readable.indexOfFirst { it.verseNumber == startVerseNumber }.coerceAtLeast(0)
        } else 0
        val queueItems = if (verseByVerse) {
            readable.mapIndexed { idx, v ->
                val (formattedText, textOffset) = ScriptureAudioService.formatEbookPassageWithOffset(
                    bookName = book.name,
                    chapterNumber = chapter.chapterNumber,
                    text = v.text,
                    includeChapterIntro = idx == targetStartIdx
                )
                val basePause = if (v.isParagraphStart || idx == readable.lastIndex) 520L else 240L
                AudioQueueItem(
                    label = "VERSE_${v.id}",
                    text = formattedText,
                    verseNumber = v.verseNumber,
                    pauseAfterMs = (basePause * pauseScale).toLong(),
                    textOffset = textOffset,
                    rawText = v.text
                )
            }
        } else {
            val fullText = readable.joinToString(" ") { it.text }
            listOf(
                AudioQueueItem(
                    label = "CHAPTER_${book.name}_${chapter.chapterNumber}",
                    text = ScriptureAudioService.formatEbookPassageText(
                        bookName = book.name,
                        chapterNumber = chapter.chapterNumber,
                        text = fullText,
                        includeChapterIntro = true
                    ),
                    verseNumber = null
                )
            )
        }
        val startIdx = if (verseByVerse) targetStartIdx else 0

        audioService.startQueue(
            title = title,
            items = queueItems,
            startIndex = startIdx,
            onQueueFinished = {
                viewModelScope.launch {
                    val prevId = _readerState.value.currentChapter?.id
                    navigateAdjacentChapter(forward = true)
                    // Wait briefly for next chapter verses to load, then continue reading
                    kotlinx.coroutines.delay(450L)
                    val nextState = _readerState.value
                    if (nextState.currentChapter?.id != prevId && nextState.verses.isNotEmpty() && settings.value.audioAutoAdvance) {
                        playChapterAudio(verseByVerse = settings.value.audioVerseByVerse)
                    }
                }
            }
        )
    }

    fun skipAudioChapter(forward: Boolean) {
        val wasActive = audioState.value.isSpeaking || audioState.value.isPaused
        viewModelScope.launch {
            val prevId = _readerState.value.currentChapter?.id
            navigateAdjacentChapter(forward = forward)
            kotlinx.coroutines.delay(420L)
            val nextState = _readerState.value
            if (nextState.currentChapter?.id != prevId && nextState.verses.isNotEmpty()) {
                if (wasActive) {
                    playChapterAudio(verseByVerse = settings.value.audioVerseByVerse)
                }
            }
        }
    }

    fun pauseAudio() = audioService.pause()
    fun resumeAudio() = audioService.resume()
    fun skipAudioNext() = audioService.skipNext()
    fun skipAudioPrev() = audioService.skipPrevious()

    fun toggleAudio(label: String, text: String) {
        val current = audioState.value
        if (current.isSpeaking && current.activeLabel == label) {
            audioService.stop()
        } else {
            audioService.speak(label, text)
        }
    }

    fun stopAudio() = audioService.stop()

    fun queueAiPrompt(prompt: String) {
        _pendingAiPrompt.value = prompt
        _pendingAiLaunch.value = AiLaunchRequest(
            tab = AiWorkspaceTab.CHAT,
            prompt = prompt
        )
    }

    fun queueAiLaunch(request: AiLaunchRequest) {
        _pendingAiLaunch.value = request
    }

    fun consumePendingAiPrompt(): String? {
        val prompt = _pendingAiPrompt.value
        _pendingAiPrompt.value = null
        return prompt
    }

    fun consumePendingAiLaunch(): AiLaunchRequest? {
        val req = _pendingAiLaunch.value
        _pendingAiLaunch.value = null
        _pendingAiPrompt.value = null
        return req
    }

    fun requestSyncStatusCheck() {
        viewModelScope.launch {
            when (val result = repository.requestManualSync()) {
                is SyncResult.LocalOnlyInfo -> _messages.emit(result.message)
                SyncResult.Completed -> _messages.emit("Library is up to date.")
                is SyncResult.Failed -> _messages.emit(result.reason)
            }
        }
    }

    fun addVerseToMemory(verse: VerseEntity, collectionLabel: String = "Personal Memory") {
        viewModelScope.launch {
            val added = repository.addVerseToMemory(verse, collectionLabel)
            if (added) {
                _messages.emit("Added ${verse.bookName} ${verse.chapterNumber}:${verse.verseNumber} to Memory")
            } else {
                _messages.emit("Already in your Memory deck")
            }
        }
    }

    fun seedStarterMemoryPack() {
        viewModelScope.launch {
            val count = repository.seedStarterMemoryPack(settings.value.defaultTranslation)
            if (count > 0) {
                _messages.emit("Loaded $count starter memory verses from ${settings.value.defaultTranslation}")
            } else {
                _messages.emit("Starter pack already loaded")
            }
        }
    }

    fun reviewMemoryCard(card: MemoryVerseEntity, rating: ReviewRating, accuracy: Float) {
        viewModelScope.launch {
            val updated = repository.reviewMemoryCard(card, rating, accuracy)
            _messages.emit("Scheduled next review in ${updated.intervalDays}d (${updated.masteryLevel.lowercase()})")
        }
    }

    fun deleteMemoryCard(id: Long) {
        viewModelScope.launch {
            repository.deleteMemoryCard(id)
            _messages.emit("Removed from Memory deck")
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreference(PreferenceKeys.APP_LOCK_ENABLED, enabled.toString())
            _messages.emit(if (enabled) "Device privacy lock enabled" else "Device privacy lock disabled")
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = repository.exportBackupJson()
                    appContext.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: error("Unable to open destination file.")
                }
            }
            if (result.isSuccess) {
                _messages.emit("Backup saved (private prayer journals remain encrypted on-device).")
            } else {
                _messages.emit("Backup failed: ${result.exceptionOrNull()?.message ?: "unknown error"}")
            }
        }
    }

    fun restoreBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = appContext.contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = input.readBytes()
                        if (bytes.size > 10_000_000) error("Backup file exceeds 10 MB limit.")
                        String(bytes, Charsets.UTF_8)
                    } ?: error("Unable to read backup file.")
                    repository.restoreBackupJson(raw).getOrThrow()
                }
            }
            result.onSuccess { s ->
                _messages.emit("Restored ${s.bookmarksImported} bookmarks, ${s.highlightsImported} highlights, ${s.notesMerged} notes, ${s.memoryVersesMerged} memory verses, ${s.progressImported} plan days.")
            }.onFailure { err ->
                _messages.emit("Restore failed: ${err.message ?: "invalid backup"}")
            }
        }
    }

    fun deleteAllLocalStudyData(alsoClearAiAndPrayers: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteAllLocalStudyData()
            alsoClearAiAndPrayers()
            OriaKeystoreVault.wipeKey()
            _messages.emit("Personal study data and private records deleted. Bible translations remain installed.")
        }
    }

    fun notifyMessage(msg: String) {
        viewModelScope.launch { _messages.emit(msg) }
    }

    override fun onCleared() {
        super.onCleared()
        audioService.release()
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    val db = OriaDatabase.getInstance(appContext)
                    val repo = OriaRepository(
                        bibleDao = db.bibleDao(),
                        studyDao = db.studyDao(),
                        historyAndPlanDao = db.historyAndPlanDao(),
                        bibleEngine = BibleEngine(),
                        importer = UsfmBibleImporter(appContext, db),
                        crossReferenceEngine = CrossReferenceEngine(appContext),
                        syncEngine = LocalOnlySyncEngine(),
                        memoryDao = db.memoryDao()
                    )
                    val audio = ScriptureAudioService(appContext)
                    return OriaViewModel(appContext, repo, audio) as T
                }
            }
    }
}

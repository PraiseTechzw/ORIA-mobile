package com.example.data.repository

import com.example.core.designsystem.OriaReaderFont
import com.example.core.designsystem.OriaThemeMode
import com.example.data.local.BibleDao
import com.example.data.local.BookEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.BookmarkFolderEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.FavouriteEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.HistoryAndPlanDao
import com.example.data.local.MemoryDao
import com.example.data.local.MemoryVerseEntity
import com.example.data.local.NoteEntity
import com.example.data.local.PreferenceKeys
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.ReadingPlanDayEntity
import com.example.data.local.ReadingPlanEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.ReadingSessionEntity
import com.example.data.local.ScripturePlanGenerator
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.StudyDao
import com.example.data.local.TranslationEntity
import com.example.data.local.UserPreferenceEntity
import com.example.data.local.VerseEntity
import com.example.domain.backup.BackupParseResult
import com.example.domain.backup.BackupRestoreSummary
import com.example.domain.backup.OriaBackupManager
import com.example.domain.backup.OriaBackupPayload
import com.example.domain.bible.BibleEngine
import com.example.domain.bible.BibleSearchEngine
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.bible.CrossReferenceEngine
import com.example.domain.bible.ImportProgress
import com.example.domain.bible.IntegrityReport
import com.example.domain.bible.SearchRequest
import com.example.domain.bible.SearchResponse
import com.example.domain.bible.UsfmBibleImporter
import com.example.domain.bible.VerseOfTheDay
import com.example.domain.memory.ReviewRating
import com.example.domain.memory.ScriptureMemoryEngine
import com.example.domain.sync.SyncEngine
import com.example.domain.sync.SyncResult
import com.example.domain.sync.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class UserSettings(
    val themeMode: OriaThemeMode = OriaThemeMode.LIGHT,
    val defaultTranslation: String = "KJV",
    val compareTranslation: String = "",
    val fontScale: Float = 1.0f,
    val readerFont: OriaReaderFont = OriaReaderFont.LORA,
    val lineSpacingMultiplier: Float = 1.62f,
    val paragraphSpacingDp: Float = 12f,
    val horizontalMarginDp: Float = 14f,
    val fullScreenReading: Boolean = false,
    val keepScreenAwake: Boolean = false,
    val userDisplayName: String = "",
    val showVerseNumbers: Boolean = true,
    val showSectionHeadings: Boolean = true,
    val audioSpeed: Float = 0.94f,
    val audioPitch: Float = 0.94f,
    val audioVoiceName: String = "",
    val audioAutoAdvance: Boolean = true,
    val audioVerseByVerse: Boolean = true,
    val customHighlightColors: List<Long> = emptyList(),
    val appLockEnabled: Boolean = false
)

data class OfflineLibraryStats(
    val translationsInstalled: Int = 0,
    val translationsTotal: Int = 0,
    val books: Int = 0,
    val chapters: Int = 0,
    val verses: Int = 0
)

data class ResolvedCrossReference(
    val label: String,
    val usfmCode: String,
    val bookName: String,
    val chapterNumber: Int,
    val startVerse: Int,
    val previewText: String
)

class OriaRepository(
    private val bibleDao: BibleDao,
    private val studyDao: StudyDao,
    private val historyAndPlanDao: HistoryAndPlanDao,
    val bibleEngine: BibleEngine,
    private val importer: UsfmBibleImporter,
    private val crossReferenceEngine: CrossReferenceEngine,
    private val syncEngine: SyncEngine,
    private val memoryDao: MemoryDao? = null
) {
    val syncStatus: StateFlow<SyncStatus> = syncEngine.status

    // Translations
    fun observeTranslations(): Flow<List<TranslationEntity>> = bibleDao.observeTranslations()
    fun observeInstalledTranslations(): Flow<List<TranslationEntity>> =
        bibleDao.observeInstalledTranslations()

    suspend fun getTranslationsNow(): List<TranslationEntity> =
        bibleDao.getTranslations()

    suspend fun getInstalledTranslationsNow(): List<TranslationEntity> =
        bibleDao.getTranslations().filter { it.isInstalled }

    suspend fun installTranslationFromAsset(
        code: String,
        onProgress: (ImportProgress) -> Unit = {}
    ): IntegrityReport {
        val manifest = CanonicalBibleCatalog.translations.firstOrNull { it.code == code }
            ?: throw IllegalArgumentException("Unknown translation: $code")
        return importer.installFromAsset(manifest, onProgress)
    }

    suspend fun downloadAndInstallTranslation(
        code: String,
        onProgress: (ImportProgress) -> Unit = {}
    ): IntegrityReport {
        val manifest = CanonicalBibleCatalog.translations.firstOrNull { it.code == code }
            ?: throw IllegalArgumentException("Unknown translation: $code")
        return importer.downloadAndInstall(manifest, onProgress)
    }

    suspend fun uninstallTranslation(code: String) = importer.uninstallTranslation(code)

    suspend fun verifyTranslationIntegrity(code: String): IntegrityReport =
        importer.verifyInstalledTranslation(code)

    suspend fun reconcileTranslationStats(code: String, report: IntegrityReport) {
        val complete = report.bookCount == CanonicalBibleCatalog.EXPECTED_BOOK_COUNT && report.verseCount > 0
        bibleDao.updateTranslationStats(
            code = code,
            isInstalled = complete,
            bookCount = report.bookCount,
            chapterCount = report.chapterCount,
            verseCount = report.verseCount,
            installedAt = if (complete) System.currentTimeMillis() else null
        )
    }

    // Books, Chapters, Verses
    suspend fun getBooks(translationCode: String): List<BookEntity> =
        bibleDao.getBooks(translationCode)

    suspend fun findBookByUsfm(translationCode: String, usfmCode: String): BookEntity? =
        bibleDao.findBookByUsfm(translationCode, usfmCode)

    suspend fun findBookByName(translationCode: String, bookName: String): BookEntity? =
        bibleDao.findBookByName(translationCode, bookName)

    suspend fun getChapters(bookId: String): List<ChapterEntity> =
        bibleDao.getChapters(bookId)

    fun observeChapterVerses(bookId: String, chapterNumber: Int): Flow<List<VerseEntity>> =
        bibleDao.observeChapterVerses(bookId, chapterNumber)

    suspend fun getChapterVersesByUsfm(
        translationCode: String,
        usfmCode: String,
        chapterNumber: Int
    ): List<VerseEntity> = bibleDao.getChapterVersesByUsfm(translationCode, usfmCode, chapterNumber)

    suspend fun getVerseOfTheDay(translationCode: String): VerseOfTheDay? {
        val (usfm, ch, v) = bibleEngine.todaysCuratedRef()
        val verse = bibleDao.getSingleVerse(translationCode, usfm, ch, v)
            ?: bibleDao.getSingleVerse(translationCode, "PSA", 23, 1)
            ?: return null
        return VerseOfTheDay(
            reference = bibleEngine.formatReference(verse.bookName, verse.chapterNumber, verse.verseNumber),
            usfmCode = verse.usfmCode,
            bookName = verse.bookName,
            chapterNumber = verse.chapterNumber,
            verseNumber = verse.verseNumber,
            text = verse.text,
            translationCode = translationCode
        )
    }

    suspend fun resolveCrossReferences(
        translationCode: String,
        usfmCode: String,
        chapterNumber: Int,
        verseNumber: Int
    ): List<ResolvedCrossReference> {
        val targets = crossReferenceEngine.getCrossReferences(usfmCode, chapterNumber, verseNumber)
        return targets.mapNotNull { t ->
            val endV = t.endVerse ?: t.startVerse
            val verses = bibleDao.getVerseRange(translationCode, t.usfmCode, t.chapterNumber, t.startVerse, endV)
            if (verses.isEmpty()) return@mapNotNull null
            val localBook = verses.first().bookName
            val label = if (t.endVerse != null && t.endVerse > t.startVerse) {
                "$localBook ${t.chapterNumber}:${t.startVerse}-${t.endVerse}"
            } else {
                "$localBook ${t.chapterNumber}:${t.startVerse}"
            }
            val preview = verses.joinToString(" ") { it.text }.trim()
                .ifBlank { "Omitted in this edition's main text." }
            ResolvedCrossReference(
                label = label,
                usfmCode = t.usfmCode,
                bookName = localBook,
                chapterNumber = t.chapterNumber,
                startVerse = t.startVerse,
                previewText = preview
            )
        }
    }

    // Search (FTS4 + Reference Parser)
    suspend fun searchAdvanced(request: SearchRequest, recordHistory: Boolean = true): SearchResponse {
        val response = BibleSearchEngine.search(bibleDao, request)
        val q = request.rawQuery.trim()
        if (recordHistory && q.isNotEmpty()) {
            historyAndPlanDao.upsertSearchHistory(
                SearchHistoryEntity(
                    query = q,
                    resultCount = response.results.size,
                    searchedAt = System.currentTimeMillis()
                )
            )
        }
        return response
    }

    suspend fun searchVerses(translationCode: String, rawQuery: String): List<VerseEntity> =
        searchAdvanced(
            SearchRequest(
                rawQuery = rawQuery,
                translationCodes = listOf(translationCode)
            )
        ).results

    suspend fun getOfflineLibraryStats(): OfflineLibraryStats = OfflineLibraryStats(
        translationsInstalled = bibleDao.countInstalledTranslations(),
        translationsTotal = bibleDao.countTranslations(),
        books = bibleDao.countBooks(),
        chapters = bibleDao.countChapters(),
        verses = bibleDao.countVerses()
    )

    // Bookmark Folders
    fun observeBookmarkFolders(): Flow<List<BookmarkFolderEntity>> =
        studyDao.observeBookmarkFolders()

    suspend fun createBookmarkFolder(name: String, description: String = ""): Long =
        studyDao.insertBookmarkFolder(
            BookmarkFolderEntity(name = name.trim(), description = description.trim())
        )

    suspend fun updateBookmarkFolder(folder: BookmarkFolderEntity, name: String, description: String) {
        studyDao.updateBookmarkFolder(folder.copy(name = name.trim(), description = description.trim()))
    }

    suspend fun deleteBookmarkFolder(folderId: Long) {
        studyDao.unassignBookmarksFromFolder(folderId)
        studyDao.deleteBookmarkFolder(folderId)
    }

    // Bookmarks
    fun observeBookmarks(): Flow<List<BookmarkEntity>> = studyDao.observeBookmarks()

    suspend fun toggleBookmark(verse: VerseEntity): Boolean {
        val exists = studyDao.isBookmarked(verse.id) > 0
        return if (exists) {
            studyDao.deleteBookmarkByVerseId(verse.id)
            false
        } else {
            studyDao.upsertBookmark(
                BookmarkEntity(
                    verseId = verse.id,
                    translationCode = verse.translationCode,
                    bookId = verse.bookId,
                    usfmCode = verse.usfmCode,
                    bookName = verse.bookName,
                    chapterNumber = verse.chapterNumber,
                    verseNumber = verse.verseNumber,
                    bookmarkType = "VERSE",
                    verseText = verse.text
                )
            )
            true
        }
    }

    suspend fun addBookmarks(verses: List<VerseEntity>) {
        verses.forEach { v ->
            studyDao.upsertBookmark(
                BookmarkEntity(
                    verseId = v.id,
                    translationCode = v.translationCode,
                    bookId = v.bookId,
                    usfmCode = v.usfmCode,
                    bookName = v.bookName,
                    chapterNumber = v.chapterNumber,
                    verseNumber = v.verseNumber,
                    bookmarkType = "VERSE",
                    verseText = v.text
                )
            )
        }
    }

    suspend fun saveCustomBookmark(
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
        studyDao.upsertBookmark(
            BookmarkEntity(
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
                label = label.trim(),
                description = description.trim(),
                folderId = folderId
            )
        )
    }

    suspend fun updateBookmark(
        bookmark: BookmarkEntity,
        label: String,
        description: String,
        folderId: Long?
    ) {
        studyDao.updateBookmark(
            bookmark.copy(
                label = label.trim(),
                description = description.trim(),
                folderId = folderId
            )
        )
    }

    suspend fun toggleBookmarkByDetails(
        verseId: String,
        translationCode: String,
        bookId: String,
        bookName: String,
        chapterNumber: Int,
        verseNumber: Int,
        verseText: String,
        usfmCode: String = ""
    ): Boolean {
        val exists = studyDao.isBookmarked(verseId) > 0
        return if (exists) {
            studyDao.deleteBookmarkByVerseId(verseId)
            false
        } else {
            studyDao.upsertBookmark(
                BookmarkEntity(
                    verseId = verseId,
                    translationCode = translationCode,
                    bookId = bookId,
                    usfmCode = usfmCode,
                    bookName = bookName,
                    chapterNumber = chapterNumber,
                    verseNumber = verseNumber,
                    verseText = verseText
                )
            )
            true
        }
    }

    suspend fun removeBookmark(verseId: String) = studyDao.deleteBookmarkByVerseId(verseId)
    suspend fun removeBookmarkById(id: Long) = studyDao.deleteBookmarkById(id)

    // Favourites
    fun observeFavourites(): Flow<List<FavouriteEntity>> = studyDao.observeFavourites()

    suspend fun toggleFavourite(verse: VerseEntity): Boolean {
        val exists = studyDao.isFavourite(verse.id) > 0
        return if (exists) {
            studyDao.deleteFavouriteByVerseId(verse.id)
            false
        } else {
            studyDao.upsertFavourite(
                FavouriteEntity(
                    verseId = verse.id,
                    translationCode = verse.translationCode,
                    usfmCode = verse.usfmCode,
                    bookName = verse.bookName,
                    chapterNumber = verse.chapterNumber,
                    verseNumber = verse.verseNumber,
                    verseText = verse.text
                )
            )
            true
        }
    }

    suspend fun addFavourites(verses: List<VerseEntity>) {
        verses.forEach { v ->
            studyDao.upsertFavourite(
                FavouriteEntity(
                    verseId = v.id,
                    translationCode = v.translationCode,
                    usfmCode = v.usfmCode,
                    bookName = v.bookName,
                    chapterNumber = v.chapterNumber,
                    verseNumber = v.verseNumber,
                    verseText = v.text
                )
            )
        }
    }

    suspend fun removeFavourite(verseId: String) = studyDao.deleteFavouriteByVerseId(verseId)

    // Highlights
    fun observeHighlights(): Flow<List<HighlightEntity>> = studyDao.observeHighlights()

    suspend fun setHighlight(verse: VerseEntity, colorKey: String?, customColorHex: Long? = null) {
        if (colorKey == null && customColorHex == null) {
            studyDao.deleteHighlightByVerseId(verse.id)
        } else {
            studyDao.upsertHighlight(
                HighlightEntity(
                    verseId = verse.id,
                    translationCode = verse.translationCode,
                    bookId = verse.bookId,
                    usfmCode = verse.usfmCode,
                    bookName = verse.bookName,
                    chapterNumber = verse.chapterNumber,
                    verseNumber = verse.verseNumber,
                    verseText = verse.text,
                    colorKey = colorKey ?: "custom_${customColorHex?.toString(16)}",
                    customColorHex = customColorHex
                )
            )
        }
    }

    suspend fun setHighlights(verses: List<VerseEntity>, colorKey: String?, customColorHex: Long? = null) {
        verses.forEach { setHighlight(it, colorKey, customColorHex) }
    }

    suspend fun removeHighlight(verseId: String) = studyDao.deleteHighlightByVerseId(verseId)

    // Notes
    fun observeNotes(): Flow<List<NoteEntity>> = studyDao.observeNotes()

    suspend fun saveNote(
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
        val now = System.currentTimeMillis()
        val resolvedType = noteType ?: when {
            verse != null -> "VERSE"
            chapterNumberOverride != null -> "CHAPTER"
            else -> "GENERAL"
        }
        studyDao.insertNote(
            NoteEntity(
                verseId = verse?.id,
                translationCode = verse?.translationCode,
                bookId = verse?.bookId,
                usfmCode = verse?.usfmCode ?: usfmCodeOverride,
                bookName = verse?.bookName ?: bookNameOverride,
                chapterNumber = verse?.chapterNumber ?: chapterNumberOverride,
                verseNumber = verse?.verseNumber,
                noteType = resolvedType,
                title = title.trim(),
                body = body.trim(),
                tags = tags.trim(),
                attachedReferences = attachedReferences.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateExistingNote(
        note: NoteEntity,
        title: String,
        body: String,
        tags: String,
        noteType: String = note.noteType,
        attachedReferences: String = note.attachedReferences
    ) {
        studyDao.updateNote(
            note.copy(
                title = title.trim(),
                body = body.trim(),
                tags = tags.trim(),
                noteType = noteType,
                attachedReferences = attachedReferences.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteNote(id: Long) = studyDao.deleteNoteById(id)

    // Reading History & Sessions
    fun observeRecentHistory(): Flow<List<ReadingHistoryEntity>> =
        historyAndPlanDao.observeRecentHistory()

    fun observeAllHistory(): Flow<List<ReadingHistoryEntity>> =
        historyAndPlanDao.observeAllHistory()

    fun observeLastRead(): Flow<ReadingHistoryEntity?> = historyAndPlanDao.observeLastRead()

    fun observeUniqueChaptersReadCount(): Flow<Int> =
        historyAndPlanDao.observeUniqueChaptersReadCount()

    fun observeAllSessions(): Flow<List<ReadingSessionEntity>> =
        historyAndPlanDao.observeAllSessions()

    suspend fun recordChapterRead(
        book: BookEntity,
        chapterNumber: Int,
        verseNumber: Int = 1
    ) {
        historyAndPlanDao.insertReadingHistory(
            ReadingHistoryEntity(
                bookId = book.id,
                bookName = book.name,
                chapterNumber = chapterNumber,
                verseNumber = verseNumber,
                translationCode = book.translationCode,
                visitedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordReadingSession(
        book: BookEntity,
        chapterNumber: Int,
        startedAt: Long,
        durationSeconds: Int
    ) {
        if (durationSeconds < 3) return
        historyAndPlanDao.insertReadingSession(
            ReadingSessionEntity(
                bookId = book.id,
                usfmCode = book.usfmCode,
                bookName = book.name,
                chapterNumber = chapterNumber,
                translationCode = book.translationCode,
                startedAt = startedAt,
                durationSeconds = durationSeconds
            )
        )
    }

    suspend fun clearReadingHistory() {
        historyAndPlanDao.clearReadingHistory()
        historyAndPlanDao.clearReadingSessions()
    }

    // Reading Plans & Progress
    fun observePlans(): Flow<List<ReadingPlanEntity>> = historyAndPlanDao.observePlans()
    fun observeAllPlanDays(): Flow<List<ReadingPlanDayEntity>> =
        historyAndPlanDao.observeAllPlanDays()

    fun observeAllProgress(): Flow<List<ReadingProgressEntity>> =
        historyAndPlanDao.observeAllProgress()

    suspend fun setActivePlan(planId: String) {
        historyAndPlanDao.setActivePlan(planId)
        val todayEpoch = System.currentTimeMillis() / 86_400_000L
        historyAndPlanDao.setPlanStartDate(planId, todayEpoch)
    }

    suspend fun setPlanPaused(planId: String, paused: Boolean) =
        historyAndPlanDao.setPlanPaused(planId, paused)

    suspend fun setPlanStartDate(planId: String, epochDay: Long) =
        historyAndPlanDao.setPlanStartDate(planId, epochDay)

    suspend fun setPlanReminder(planId: String, enabled: Boolean, hour: Int, minute: Int) =
        historyAndPlanDao.setPlanReminder(planId, enabled, hour, minute)

    suspend fun createCustomPlan(
        title: String,
        description: String,
        scope: String,
        totalDays: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ): ReadingPlanEntity {
        val (plan, days) = ScripturePlanGenerator.buildCustomPlan(
            title = title,
            description = description,
            scope = scope,
            totalDays = totalDays,
            reminderEnabled = reminderEnabled,
            reminderHour = reminderHour,
            reminderMinute = reminderMinute
        )
        historyAndPlanDao.insertPlans(listOf(plan))
        historyAndPlanDao.insertPlanDays(days)
        historyAndPlanDao.setActivePlan(plan.id)
        return plan
    }

    suspend fun deleteCustomPlan(planId: String) {
        historyAndPlanDao.deleteProgressForPlan(planId)
        historyAndPlanDao.deleteCustomPlan(planId)
    }

    suspend fun setPlanDayCompleted(planId: String, dayNumber: Int, completed: Boolean) {
        if (completed) {
            historyAndPlanDao.upsertProgress(
                ReadingProgressEntity(
                    id = "${planId}_${dayNumber}",
                    planId = planId,
                    dayNumber = dayNumber,
                    isCompleted = true,
                    completedAt = System.currentTimeMillis()
                )
            )
        } else {
            historyAndPlanDao.deleteProgress(planId, dayNumber)
        }
    }

    // Search History
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>> =
        historyAndPlanDao.observeSearchHistory()

    suspend fun deleteSearchHistoryItem(id: Long) = historyAndPlanDao.deleteSearchHistoryItem(id)
    suspend fun clearSearchHistory() = historyAndPlanDao.clearSearchHistory()

    // Preferences
    fun observeSettings(): Flow<UserSettings> = historyAndPlanDao.observePreferences().map { list ->
        val map = list.associate { it.key to it.value }
        val customColors = map[PreferenceKeys.CUSTOM_HIGHLIGHT_COLORS]
            ?.split(",")
            ?.mapNotNull { it.trim().toLongOrNull(16) }
            .orEmpty()
        UserSettings(
            themeMode = OriaThemeMode.fromKey(map[PreferenceKeys.THEME_MODE]),
            defaultTranslation = map[PreferenceKeys.DEFAULT_TRANSLATION] ?: "KJV",
            compareTranslation = map[PreferenceKeys.COMPARE_TRANSLATION].orEmpty(),
            fontScale = map[PreferenceKeys.FONT_SCALE]?.toFloatOrNull()?.coerceIn(0.85f, 1.55f) ?: 1.0f,
            readerFont = OriaReaderFont.fromKey(map[PreferenceKeys.READER_FONT]),
            lineSpacingMultiplier = map[PreferenceKeys.LINE_SPACING]?.toFloatOrNull()?.coerceIn(1.25f, 2.1f) ?: 1.62f,
            paragraphSpacingDp = map[PreferenceKeys.PARAGRAPH_SPACING]?.toFloatOrNull()?.coerceIn(4f, 24f) ?: 12f,
            horizontalMarginDp = map[PreferenceKeys.HORIZONTAL_MARGIN]?.toFloatOrNull()?.coerceIn(10f, 34f) ?: 14f,
            fullScreenReading = map[PreferenceKeys.FULL_SCREEN_READING]?.toBooleanStrictOrNull() ?: false,
            keepScreenAwake = map[PreferenceKeys.KEEP_SCREEN_AWAKE]?.toBooleanStrictOrNull() ?: false,
            userDisplayName = map[PreferenceKeys.USER_DISPLAY_NAME].orEmpty(),
            showVerseNumbers = map[PreferenceKeys.SHOW_VERSE_NUMBERS]?.toBooleanStrictOrNull() ?: true,
            showSectionHeadings = map[PreferenceKeys.SHOW_SECTION_HEADINGS]?.toBooleanStrictOrNull() ?: true,
            audioSpeed = map[PreferenceKeys.AUDIO_SPEED]?.toFloatOrNull()?.coerceIn(0.6f, 1.8f) ?: 0.94f,
            audioPitch = map[PreferenceKeys.AUDIO_PITCH]?.toFloatOrNull()?.coerceIn(0.7f, 1.35f) ?: 0.94f,
            audioVoiceName = map[PreferenceKeys.AUDIO_VOICE_NAME].orEmpty(),
            audioAutoAdvance = map[PreferenceKeys.AUDIO_AUTO_ADVANCE]?.toBooleanStrictOrNull() ?: true,
            audioVerseByVerse = map[PreferenceKeys.AUDIO_VERSE_BY_VERSE]?.toBooleanStrictOrNull() ?: true,
            customHighlightColors = customColors,
            appLockEnabled = map[PreferenceKeys.APP_LOCK_ENABLED]?.toBooleanStrictOrNull() ?: false
        )
    }

    suspend fun updatePreference(key: String, value: String) {
        historyAndPlanDao.upsertPreference(
            UserPreferenceEntity(key = key, value = value, updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun requestManualSync(): SyncResult = syncEngine.requestManualSync()

    suspend fun getAllBookmarksNow(): List<BookmarkEntity> = studyDao.observeBookmarks().first()
    suspend fun getAllHighlightsNow(): List<HighlightEntity> = studyDao.observeHighlights().first()
    suspend fun getAllNotesNow(): List<NoteEntity> = studyDao.observeNotes().first()
    suspend fun getAllReadingProgressNow(): List<ReadingProgressEntity> = historyAndPlanDao.observeAllProgress().first()

    suspend fun upsertSyncedBookmark(entity: BookmarkEntity) { studyDao.upsertBookmark(entity) }
    suspend fun upsertSyncedHighlight(entity: HighlightEntity) { studyDao.upsertHighlight(entity) }
    suspend fun upsertSyncedNote(entity: NoteEntity) {
        if (entity.id > 0L) studyDao.updateNote(entity) else studyDao.insertNote(entity)
    }
    suspend fun upsertSyncedProgress(entity: ReadingProgressEntity) { historyAndPlanDao.upsertProgress(entity) }

    suspend fun exportBackupJson(): String {
        val payload = OriaBackupPayload(
            schemaVersion = OriaBackupManager.CURRENT_SCHEMA_VERSION,
            exportedAt = System.currentTimeMillis(),
            bookmarks = studyDao.observeBookmarks().first(),
            highlights = studyDao.observeHighlights().first(),
            notes = studyDao.observeNotes().first(),
            memoryVerses = memoryDao?.observeAllMemoryVerses()?.first().orEmpty(),
            readingProgress = historyAndPlanDao.observeAllProgress().first()
        )
        return OriaBackupManager.serialize(payload)
    }

    suspend fun restoreBackupJson(rawJson: String): Result<BackupRestoreSummary> {
        val parsed = OriaBackupManager.parse(rawJson)
        if (parsed is BackupParseResult.Invalid) {
            return Result.failure(IllegalArgumentException(parsed.reason))
        }
        val payload = (parsed as BackupParseResult.Valid).payload

        var bookmarksImported = 0
        payload.bookmarks.forEach { b ->
            studyDao.upsertBookmark(b.copy(id = 0L, folderId = null))
            bookmarksImported++
        }

        var highlightsImported = 0
        payload.highlights.forEach { h ->
            studyDao.upsertHighlight(h.copy(id = 0L))
            highlightsImported++
        }

        val existingNotes = studyDao.observeNotes().first()
        val (notesToInsert, notesToUpdate) = OriaBackupManager.mergeNotes(existingNotes, payload.notes)
        notesToInsert.forEach { studyDao.insertNote(it) }
        notesToUpdate.forEach { studyDao.updateNote(it) }

        var memoryMerged = 0
        val dao = memoryDao
        if (dao != null) {
            val existingMem = dao.observeAllMemoryVerses().first()
            val toUpsert = OriaBackupManager.mergeMemoryVerses(existingMem, payload.memoryVerses)
            toUpsert.forEach { m ->
                val prior = dao.findByKey(m.verseKey)
                dao.upsertMemoryVerse(m.copy(id = prior?.id ?: 0L))
                memoryMerged++
            }
        }

        var progressImported = 0
        payload.readingProgress.forEach { p ->
            historyAndPlanDao.upsertProgress(p)
            progressImported++
        }

        return Result.success(
            BackupRestoreSummary(
                bookmarksImported = bookmarksImported,
                highlightsImported = highlightsImported,
                notesMerged = notesToInsert.size + notesToUpdate.size,
                memoryVersesMerged = memoryMerged,
                progressImported = progressImported
            )
        )
    }

    suspend fun deleteAllLocalStudyData() {
        studyDao.clearBookmarks()
        studyDao.clearBookmarkFolders()
        studyDao.clearFavourites()
        studyDao.clearHighlights()
        studyDao.clearNotes()
        historyAndPlanDao.clearReadingHistory()
        historyAndPlanDao.clearReadingSessions()
        historyAndPlanDao.clearSearchHistory()
        historyAndPlanDao.clearAllReadingProgress()
        memoryDao?.clearAllMemoryVerses()
    }

    // Scripture Memorisation (SM-2 Spaced Repetition)
    fun observeMemoryVerses(): Flow<List<MemoryVerseEntity>> =
        memoryDao?.observeAllMemoryVerses() ?: kotlinx.coroutines.flow.flowOf(emptyList())

    fun observeDueMemoryCount(): Flow<Int> =
        memoryDao?.observeDueCount() ?: kotlinx.coroutines.flow.flowOf(0)

    suspend fun addVerseToMemory(
        verse: VerseEntity,
        collectionLabel: String = "Personal Memory"
    ): Boolean {
        val dao = memoryDao ?: return false
        val key = ScriptureMemoryEngine.buildKey(
            verse.translationCode, verse.usfmCode, verse.chapterNumber, verse.verseNumber
        )
        if (dao.findByKey(key) != null) return false
        dao.upsertMemoryVerse(
            MemoryVerseEntity(
                verseKey = key,
                translationCode = verse.translationCode,
                usfmCode = verse.usfmCode,
                bookName = verse.bookName,
                chapterNumber = verse.chapterNumber,
                startVerse = verse.verseNumber,
                verseText = verse.text,
                collectionLabel = collectionLabel.ifBlank { "Personal Memory" }
            )
        )
        return true
    }

    suspend fun seedStarterMemoryPack(preferredTranslation: String): Int {
        val dao = memoryDao ?: return 0
        val activeCode = if (bibleDao.getTranslation(preferredTranslation)?.isInstalled == true) {
            preferredTranslation
        } else {
            bibleDao.getTranslations().firstOrNull { it.isInstalled }?.code ?: return 0
        }
        var added = 0
        for (ref in ScriptureMemoryEngine.starterCatalog) {
            val key = ScriptureMemoryEngine.buildKey(activeCode, ref.usfmCode, ref.chapterNumber, ref.verseNumber)
            if (dao.findByKey(key) != null) continue
            val verse = bibleDao.getSingleVerse(activeCode, ref.usfmCode, ref.chapterNumber, ref.verseNumber) ?: continue
            if (verse.text.isBlank()) continue
            dao.upsertMemoryVerse(
                MemoryVerseEntity(
                    verseKey = key,
                    translationCode = activeCode,
                    usfmCode = verse.usfmCode,
                    bookName = verse.bookName,
                    chapterNumber = verse.chapterNumber,
                    startVerse = verse.verseNumber,
                    verseText = verse.text,
                    collectionLabel = ref.collectionLabel
                )
            )
            added++
        }
        return added
    }

    suspend fun reviewMemoryCard(card: MemoryVerseEntity, rating: ReviewRating, accuracy: Float): MemoryVerseEntity {
        val updated = ScriptureMemoryEngine.scheduleReview(card, rating, accuracy)
        memoryDao?.updateMemoryVerse(updated)
        return updated
    }

    suspend fun deleteMemoryCard(id: Long) {
        memoryDao?.deleteMemoryVerse(id)
    }
}

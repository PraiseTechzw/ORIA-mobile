package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteQuery
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {
    @Query("SELECT * FROM translations ORDER BY isDefault DESC, isInstalled DESC, code ASC")
    fun observeTranslations(): Flow<List<TranslationEntity>>

    @Query("SELECT * FROM translations ORDER BY isDefault DESC, isInstalled DESC, code ASC")
    suspend fun getTranslations(): List<TranslationEntity>

    @Query("SELECT * FROM translations WHERE code = :code LIMIT 1")
    suspend fun getTranslation(code: String): TranslationEntity?

    @Query("SELECT * FROM translations WHERE isInstalled = 1 ORDER BY isDefault DESC, code ASC")
    fun observeInstalledTranslations(): Flow<List<TranslationEntity>>

    @Query("SELECT * FROM books WHERE translationCode = :translationCode ORDER BY bookOrder ASC")
    fun observeBooks(translationCode: String): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE translationCode = :translationCode ORDER BY bookOrder ASC")
    suspend fun getBooks(translationCode: String): List<BookEntity>

    @Query("SELECT * FROM books WHERE translationCode = :translationCode AND usfmCode = :usfmCode LIMIT 1")
    suspend fun findBookByUsfm(translationCode: String, usfmCode: String): BookEntity?

    @Query("SELECT * FROM books WHERE translationCode = :translationCode AND name = :bookName LIMIT 1")
    suspend fun findBookByName(translationCode: String, bookName: String): BookEntity?

    @Query("SELECT * FROM chapters WHERE bookId = :bookId ORDER BY chapterNumber ASC")
    fun observeChapters(bookId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE bookId = :bookId ORDER BY chapterNumber ASC")
    suspend fun getChapters(bookId: String): List<ChapterEntity>

    @Query(
        "SELECT * FROM verses WHERE bookId = :bookId AND chapterNumber = :chapterNumber " +
            "ORDER BY verseNumber ASC"
    )
    fun observeChapterVerses(bookId: String, chapterNumber: Int): Flow<List<VerseEntity>>

    @Query(
        "SELECT * FROM verses WHERE translationCode = :translationCode " +
            "AND usfmCode = :usfmCode AND chapterNumber = :chapterNumber " +
            "ORDER BY verseNumber ASC"
    )
    suspend fun getChapterVersesByUsfm(
        translationCode: String,
        usfmCode: String,
        chapterNumber: Int
    ): List<VerseEntity>

    @Query(
        "SELECT * FROM verses WHERE translationCode = :translationCode " +
            "AND usfmCode = :usfmCode AND chapterNumber = :chapterNumber " +
            "AND verseNumber = :verseNumber LIMIT 1"
    )
    suspend fun getSingleVerse(
        translationCode: String,
        usfmCode: String,
        chapterNumber: Int,
        verseNumber: Int
    ): VerseEntity?

    @Query(
        "SELECT * FROM verses WHERE translationCode = :translationCode " +
            "AND usfmCode = :usfmCode AND chapterNumber = :chapterNumber " +
            "AND verseNumber BETWEEN :startVerse AND :endVerse " +
            "ORDER BY verseNumber ASC"
    )
    suspend fun getVerseRange(
        translationCode: String,
        usfmCode: String,
        chapterNumber: Int,
        startVerse: Int,
        endVerse: Int
    ): List<VerseEntity>

    @Query(
        "SELECT * FROM verses WHERE translationCode = :translationCode " +
            "AND isOmittedInEdition = 0 " +
            "AND (text LIKE '%' || :query || '%' OR bookName LIKE '%' || :query || '%') " +
            "ORDER BY id ASC LIMIT 80"
    )
    suspend fun searchVerses(translationCode: String, query: String): List<VerseEntity>

    @RawQuery
    suspend fun rawSearchVerses(query: SupportSQLiteQuery): List<VerseEntity>

    @Query("INSERT INTO verses_fts(verses_fts) VALUES('rebuild')")
    suspend fun rebuildFtsIndex()

    @Query("SELECT COUNT(*) FROM translations")
    suspend fun countTranslations(): Int

    @Query("SELECT COUNT(*) FROM translations WHERE isInstalled = 1")
    suspend fun countInstalledTranslations(): Int

    @Query("SELECT COUNT(*) FROM books")
    suspend fun countBooks(): Int

    @Query("SELECT COUNT(*) FROM chapters")
    suspend fun countChapters(): Int

    @Query("SELECT COUNT(*) FROM verses")
    suspend fun countVerses(): Int

    @Query("SELECT COUNT(*) FROM books WHERE translationCode = :code")
    suspend fun countBooksForTranslation(code: String): Int

    @Query("SELECT COUNT(*) FROM chapters WHERE bookId IN (SELECT id FROM books WHERE translationCode = :code)")
    suspend fun countChaptersForTranslation(code: String): Int

    @Query("SELECT COUNT(*) FROM verses WHERE translationCode = :code")
    suspend fun countVersesForTranslation(code: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTranslations(items: List<TranslationEntity>)

    @Query(
        "UPDATE translations SET name = :name, shortName = :shortName, language = :language, " +
            "languageCode = :languageCode, description = :description, publisher = :publisher, " +
            "licenseName = :licenseName, licenseUrl = :licenseUrl, attributionText = :attributionText, " +
            "versionLabel = :versionLabel, sourceUrl = :sourceUrl, sourceFormat = :sourceFormat, " +
            "downloadSizeBytes = :downloadSizeBytes, isDefault = :isDefault, isOfflineAvailable = 1 " +
            "WHERE code = :code"
    )
    suspend fun updateTranslationMetadata(
        code: String,
        name: String,
        shortName: String,
        language: String,
        languageCode: String,
        description: String,
        publisher: String,
        licenseName: String,
        licenseUrl: String,
        attributionText: String,
        versionLabel: String,
        sourceUrl: String,
        sourceFormat: String,
        downloadSizeBytes: Long,
        isDefault: Boolean
    )

    @Query(
        "UPDATE translations SET isInstalled = :isInstalled, bookCount = :bookCount, " +
            "chapterCount = :chapterCount, verseCount = :verseCount, installedAt = :installedAt " +
            "WHERE code = :code"
    )
    suspend fun updateTranslationStats(
        code: String,
        isInstalled: Boolean,
        bookCount: Int,
        chapterCount: Int,
        verseCount: Int,
        installedAt: Long?
    )

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun upsertTranslationIgnore(item: TranslationEntity)

    @Query("DELETE FROM verses WHERE translationCode = :code")
    suspend fun deleteVersesForTranslation(code: String)

    @Query("DELETE FROM chapters WHERE bookId IN (SELECT id FROM books WHERE translationCode = :code)")
    suspend fun deleteChaptersForTranslation(code: String)

    @Query("DELETE FROM books WHERE translationCode = :code")
    suspend fun deleteBooksForTranslation(code: String)

    @Query(
        "UPDATE translations SET isInstalled = 0, bookCount = 0, chapterCount = 0, " +
            "verseCount = 0, installedAt = NULL WHERE code = :code"
    )
    suspend fun markTranslationUninstalled(code: String)
}

@Dao
interface StudyDao {
    // Bookmark Folders
    @Query("SELECT * FROM bookmark_folders ORDER BY name COLLATE NOCASE ASC")
    fun observeBookmarkFolders(): Flow<List<BookmarkFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookmarkFolder(folder: BookmarkFolderEntity): Long

    @Update
    suspend fun updateBookmarkFolder(folder: BookmarkFolderEntity)

    @Query("UPDATE bookmarks SET folderId = NULL WHERE folderId = :folderId")
    suspend fun unassignBookmarksFromFolder(folderId: Long)

    @Query("DELETE FROM bookmark_folders WHERE id = :folderId")
    suspend fun deleteBookmarkFolder(folderId: Long)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT COUNT(*) FROM bookmarks WHERE verseId = :verseId")
    suspend fun isBookmarked(verseId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Update
    suspend fun updateBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE verseId = :verseId")
    suspend fun deleteBookmarkByVerseId(verseId: String)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    // Favourites (distinct from quick bookmarks)
    @Query("SELECT * FROM favourites ORDER BY createdAt DESC")
    fun observeFavourites(): Flow<List<FavouriteEntity>>

    @Query("SELECT COUNT(*) FROM favourites WHERE verseId = :verseId")
    suspend fun isFavourite(verseId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavourite(favourite: FavouriteEntity)

    @Query("DELETE FROM favourites WHERE verseId = :verseId")
    suspend fun deleteFavouriteByVerseId(verseId: String)

    // Highlights
    @Query("SELECT * FROM highlights ORDER BY createdAt DESC")
    fun observeHighlights(): Flow<List<HighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHighlight(highlight: HighlightEntity)

    @Query("DELETE FROM highlights WHERE verseId = :verseId")
    suspend fun deleteHighlightByVerseId(verseId: String)

    // Notes
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM bookmark_folders")
    suspend fun clearBookmarkFolders()

    @Query("DELETE FROM favourites")
    suspend fun clearFavourites()

    @Query("DELETE FROM highlights")
    suspend fun clearHighlights()

    @Query("DELETE FROM notes")
    suspend fun clearNotes()
}

@Dao
interface HistoryAndPlanDao {
    @Query("SELECT * FROM reading_history ORDER BY visitedAt DESC LIMIT 100")
    fun observeRecentHistory(): Flow<List<ReadingHistoryEntity>>

    @Query("SELECT * FROM reading_history ORDER BY visitedAt DESC")
    fun observeAllHistory(): Flow<List<ReadingHistoryEntity>>

    @Query("SELECT * FROM reading_history ORDER BY visitedAt DESC LIMIT 1")
    fun observeLastRead(): Flow<ReadingHistoryEntity?>

    @Query("SELECT COUNT(DISTINCT (bookId || '_' || chapterNumber)) FROM reading_history")
    fun observeUniqueChaptersReadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingHistory(entry: ReadingHistoryEntity)

    @Query("DELETE FROM reading_history")
    suspend fun clearReadingHistory()

    // Reading Sessions (for Insights: duration, streak, weekly/monthly activity)
    @Query("SELECT * FROM reading_sessions ORDER BY startedAt DESC")
    fun observeAllSessions(): Flow<List<ReadingSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingSession(session: ReadingSessionEntity)

    @Query("DELETE FROM reading_sessions")
    suspend fun clearReadingSessions()

    // Plans
    @Query("SELECT * FROM reading_plans ORDER BY isActive DESC, isCustom DESC, title ASC")
    fun observePlans(): Flow<List<ReadingPlanEntity>>

    @Query("SELECT * FROM reading_plan_days ORDER BY planId ASC, dayNumber ASC")
    fun observeAllPlanDays(): Flow<List<ReadingPlanDayEntity>>

    @Query("SELECT * FROM reading_progress ORDER BY completedAt DESC")
    fun observeAllProgress(): Flow<List<ReadingProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlansIgnoreExisting(plans: List<ReadingPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<ReadingPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlanDaysIgnoreExisting(days: List<ReadingPlanDayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanDays(days: List<ReadingPlanDayEntity>)

    @Query("SELECT COUNT(*) FROM reading_plan_days WHERE planId = :planId")
    suspend fun countDaysForPlan(planId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: ReadingProgressEntity)

    @Query("DELETE FROM reading_progress WHERE planId = :planId AND dayNumber = :dayNumber")
    suspend fun deleteProgress(planId: String, dayNumber: Int)

    @Query("UPDATE reading_plans SET isActive = (id = :planId), isPaused = CASE WHEN id = :planId THEN 0 ELSE isPaused END")
    suspend fun setActivePlan(planId: String)

    @Query("UPDATE reading_plans SET startDateEpochDay = :epochDay WHERE id = :planId")
    suspend fun setPlanStartDate(planId: String, epochDay: Long)

    @Query("UPDATE reading_plans SET isPaused = :paused WHERE id = :planId")
    suspend fun setPlanPaused(planId: String, paused: Boolean)

    @Query("UPDATE reading_plans SET reminderEnabled = :enabled, reminderHour = :hour, reminderMinute = :minute WHERE id = :planId")
    suspend fun setPlanReminder(planId: String, enabled: Boolean, hour: Int, minute: Int)

    @Query("DELETE FROM reading_plans WHERE id = :planId AND isCustom = 1")
    suspend fun deleteCustomPlan(planId: String)

    @Query("DELETE FROM reading_progress WHERE planId = :planId")
    suspend fun deleteProgressForPlan(planId: String)

    // Preferences & Search History
    @Query("SELECT * FROM user_preferences")
    fun observePreferences(): Flow<List<UserPreferenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreference(pref: UserPreferenceEntity)

    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 20")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearchHistory(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE id = :id")
    suspend fun deleteSearchHistoryItem(id: Long)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()

    @Query("DELETE FROM reading_progress")
    suspend fun clearAllReadingProgress()
}

@Dao
interface AiStudioDao {
    // Conversations & Messages
    @Query("SELECT * FROM ai_conversations ORDER BY updatedAt DESC")
    fun observeConversations(): Flow<List<AiConversationEntity>>

    @Query("SELECT * FROM ai_conversations WHERE id = :id LIMIT 1")
    suspend fun getConversation(id: Long): AiConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: AiConversationEntity): Long

    @Query("UPDATE ai_conversations SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun renameConversation(id: Long, title: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE ai_conversations SET updatedAt = :updatedAt WHERE id = :id")
    suspend fun touchConversation(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM ai_conversations WHERE id = :id")
    suspend fun deleteConversation(id: Long)

    @Query("DELETE FROM ai_conversations")
    suspend fun deleteAllConversations()

    @Query("SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY createdAt ASC, id ASC")
    fun observeMessages(conversationId: Long): Flow<List<AiMessageEntity>>

    @Query("SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY createdAt ASC, id ASC")
    suspend fun getMessages(conversationId: Long): List<AiMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AiMessageEntity): Long

    @Query("UPDATE ai_messages SET isPinned = :pinned WHERE id = :id")
    suspend fun setMessagePinned(id: Long, pinned: Boolean)

    @Query("SELECT COUNT(*) FROM ai_messages")
    suspend fun countMessages(): Int

    // Sermons
    @Query("SELECT * FROM sermons ORDER BY updatedAt DESC")
    fun observeSermons(): Flow<List<SermonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSermon(sermon: SermonEntity): Long

    @Update
    suspend fun updateSermon(sermon: SermonEntity)

    @Query("DELETE FROM sermons WHERE id = :id")
    suspend fun deleteSermon(id: Long)

    // Bible Lessons
    @Query("SELECT * FROM bible_lessons ORDER BY updatedAt DESC")
    fun observeLessons(): Flow<List<BibleLessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLesson(lesson: BibleLessonEntity): Long

    @Update
    suspend fun updateLesson(lesson: BibleLessonEntity)

    @Query("DELETE FROM bible_lessons WHERE id = :id")
    suspend fun deleteLesson(id: Long)

    // Prayers
    @Query("SELECT * FROM prayer_entries ORDER BY createdAt DESC")
    fun observePrayers(): Flow<List<PrayerEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayer(prayer: PrayerEntryEntity): Long

    @Update
    suspend fun updatePrayer(prayer: PrayerEntryEntity)

    @Query("DELETE FROM prayer_entries WHERE id = :id")
    suspend fun deletePrayer(id: Long)

    // Quiz Attempts
    @Query("SELECT * FROM quiz_attempts ORDER BY createdAt DESC LIMIT 50")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity): Long

    @Query("DELETE FROM quiz_attempts WHERE id = :id")
    suspend fun deleteQuizAttempt(id: Long)

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearQuizHistory()

    @Query("DELETE FROM sermons")
    suspend fun clearSermons()

    @Query("DELETE FROM bible_lessons")
    suspend fun clearLessons()

    @Query("DELETE FROM prayer_entries")
    suspend fun clearPrayers()
}

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memory_verses ORDER BY nextReviewAt ASC, createdAt DESC")
    fun observeAllMemoryVerses(): Flow<List<MemoryVerseEntity>>

    @Query("SELECT * FROM memory_verses WHERE nextReviewAt <= :nowMs ORDER BY nextReviewAt ASC")
    fun observeDueMemoryVerses(nowMs: Long = System.currentTimeMillis()): Flow<List<MemoryVerseEntity>>

    @Query("SELECT COUNT(*) FROM memory_verses WHERE nextReviewAt <= :nowMs")
    fun observeDueCount(nowMs: Long = System.currentTimeMillis()): Flow<Int>

    @Query("SELECT * FROM memory_verses WHERE verseKey = :verseKey LIMIT 1")
    suspend fun findByKey(verseKey: String): MemoryVerseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemoryVerse(card: MemoryVerseEntity): Long

    @Update
    suspend fun updateMemoryVerse(card: MemoryVerseEntity)

    @Query("DELETE FROM memory_verses WHERE id = :id")
    suspend fun deleteMemoryVerse(id: Long)

    @Query("SELECT COUNT(*) FROM memory_verses")
    suspend fun countAll(): Int

    @Query("DELETE FROM memory_verses")
    suspend fun clearAllMemoryVerses()
}

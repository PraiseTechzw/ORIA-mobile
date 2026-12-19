package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.bible.ImportProgress
import com.example.domain.bible.UsfmBibleImporter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        TranslationEntity::class,
        BookEntity::class,
        ChapterEntity::class,
        VerseEntity::class,
        VerseFtsEntity::class,
        BookmarkFolderEntity::class,
        BookmarkEntity::class,
        FavouriteEntity::class,
        HighlightEntity::class,
        NoteEntity::class,
        ReadingHistoryEntity::class,
        ReadingSessionEntity::class,
        ReadingPlanEntity::class,
        ReadingPlanDayEntity::class,
        ReadingProgressEntity::class,
        UserPreferenceEntity::class,
        SearchHistoryEntity::class,
        AiConversationEntity::class,
        AiMessageEntity::class,
        SermonEntity::class,
        BibleLessonEntity::class,
        PrayerEntryEntity::class,
        QuizAttemptEntity::class,
        MemoryVerseEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class OriaDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao
    abstract fun studyDao(): StudyDao
    abstract fun historyAndPlanDao(): HistoryAndPlanDao
    abstract fun aiStudioDao(): AiStudioDao
    abstract fun memoryDao(): MemoryDao

    companion object {
        private const val DB_NAME = "oria_scripture.db"

        @Volatile
        private var INSTANCE: OriaDatabase? = null

        private val seedScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val seedMutex = Mutex()

        private val _seedingProgress = MutableStateFlow<ImportProgress?>(null)
        val seedingProgress: StateFlow<ImportProgress?> = _seedingProgress.asStateFlow()

        fun getInstance(context: Context): OriaDatabase {
            val appContext = context.applicationContext
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(appContext).also { instance ->
                    INSTANCE = instance
                    seedScope.launch {
                        ensureCatalogAndDefaultBible(appContext, instance)
                    }
                }
            }
        }

        private fun buildDatabase(context: Context): OriaDatabase {
            return Room.databaseBuilder(
                context,
                OriaDatabase::class.java,
                DB_NAME
            )
                .addMigrations(*OriaMigrations.ALL_MIGRATIONS)
                .addCallback(object : Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        if (!db.isReadOnly) {
                            db.setForeignKeyConstraintsEnabled(true)
                        }
                    }
                })
                .build()
        }

        suspend fun ensureCatalogAndDefaultBible(
            context: Context,
            database: OriaDatabase
        ) = seedMutex.withLock {
            val bibleDao = database.bibleDao()
            val planDao = database.historyAndPlanDao()

            // Safely seed or refresh catalog metadata WITHOUT ever deleting parent rows
            // (OnConflictStrategy.REPLACE previously triggered ON DELETE CASCADE and wiped books/chapters/verses!)
            val catalogRows = CanonicalBibleCatalog.translations.map { m ->
                TranslationEntity(
                    code = m.code,
                    name = m.name,
                    shortName = m.shortName,
                    language = m.language,
                    languageCode = m.languageCode,
                    description = m.description,
                    publisher = m.publisher,
                    licenseName = m.licenseName,
                    licenseUrl = m.licenseUrl,
                    attributionText = m.attributionText,
                    versionLabel = m.versionLabel,
                    sourceUrl = m.sourceUrl,
                    sourceFormat = m.sourceFormat,
                    downloadSizeBytes = m.downloadSizeBytes,
                    isDefault = m.isDefault,
                    isOfflineAvailable = true,
                    isInstalled = false,
                    bookCount = 0,
                    chapterCount = 0,
                    verseCount = 0,
                    installedAt = null
                )
            }
            bibleDao.insertTranslations(catalogRows)
            for (m in CanonicalBibleCatalog.translations) {
                bibleDao.updateTranslationMetadata(
                    code = m.code,
                    name = m.name,
                    shortName = m.shortName,
                    language = m.language,
                    languageCode = m.languageCode,
                    description = m.description,
                    publisher = m.publisher,
                    licenseName = m.licenseName,
                    licenseUrl = m.licenseUrl,
                    attributionText = m.attributionText,
                    versionLabel = m.versionLabel,
                    sourceUrl = m.sourceUrl,
                    sourceFormat = m.sourceFormat,
                    downloadSizeBytes = m.downloadSizeBytes,
                    isDefault = m.isDefault
                )
            }

            // Seed full canonical reading plans if absent (never overwrites user state or progress)
            val (presetPlans, presetDays) = ScripturePlanGenerator.buildAllPresetPlans()
            planDao.insertPlansIgnoreExisting(presetPlans)
            planDao.insertPlanDaysIgnoreExisting(presetDays)
            planDao.insertPlansIgnoreExisting(ScriptureSeedPlans.plans.map { it.copy(isActive = false) })
            planDao.insertPlanDaysIgnoreExisting(ScriptureSeedPlans.planDays)

            // Clean any orphaned chapters/verses left by prior installs when FK constraints were off
            val rawDb = database.openHelper.writableDatabase
            rawDb.execSQL("DELETE FROM verses WHERE bookId NOT IN (SELECT id FROM books)")
            rawDb.execSQL("DELETE FROM chapters WHERE bookId NOT IN (SELECT id FROM books)")

            // Reconcile every translation row against REAL SQLite row counts and collect any corrupted ones to self-heal
            val importer = UsfmBibleImporter(context, database)
            val translationsToHeal = mutableListOf<String>()
            var anyCompleteInstalled = false
            for (tr in bibleDao.getTranslations()) {
                val realBooks = bibleDao.countBooksForTranslation(tr.code)
                val realChapters = bibleDao.countChaptersForTranslation(tr.code)
                val realVerses = bibleDao.countVersesForTranslation(tr.code)
                val isComplete = realBooks == CanonicalBibleCatalog.EXPECTED_BOOK_COUNT && realVerses > 0

                if (isComplete) {
                    anyCompleteInstalled = true
                    if (!tr.isInstalled || tr.bookCount != realBooks || tr.chapterCount != realChapters || tr.verseCount != realVerses) {
                        bibleDao.updateTranslationStats(
                            code = tr.code,
                            isInstalled = true,
                            bookCount = realBooks,
                            chapterCount = realChapters,
                            verseCount = realVerses,
                            installedAt = tr.installedAt ?: System.currentTimeMillis()
                        )
                    }
                } else {
                    if (tr.isInstalled) {
                        // Remember translations that the user had installed before the FK cascade bug wiped them
                        translationsToHeal.add(tr.code)
                    }
                    if (tr.isInstalled || tr.bookCount != realBooks || tr.chapterCount != realChapters || tr.verseCount != realVerses) {
                        bibleDao.updateTranslationStats(
                            code = tr.code,
                            isInstalled = false,
                            bookCount = realBooks,
                            chapterCount = realChapters,
                            verseCount = realVerses,
                            installedAt = null
                        )
                    }
                }
            }

            if (!anyCompleteInstalled && "KJV" !in translationsToHeal) {
                translationsToHeal.add(0, "KJV")
            }

            if (translationsToHeal.isNotEmpty()) {
                try {
                    for (code in translationsToHeal) {
                        val manifest = CanonicalBibleCatalog.translations.firstOrNull { it.code == code } ?: continue
                        importer.installFromAsset(manifest) { progress ->
                            _seedingProgress.value = progress
                        }
                    }
                } finally {
                    _seedingProgress.value = null
                }
            } else {
                // Ensure FTS4 index stays in sync on upgrade
                bibleDao.rebuildFtsIndex()
            }
        }
    }
}

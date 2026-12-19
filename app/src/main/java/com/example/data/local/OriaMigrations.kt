package com.example.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Centralized Room database migrations for ORIA.
 * Preserves all user-authored bookmarks, favourites, highlights, notes, reading progress,
 * preferences, and search history across schema upgrades.
 */
object OriaMigrations {

    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE translations ADD COLUMN shortName TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE translations ADD COLUMN languageCode TEXT NOT NULL DEFAULT 'en'")
            db.execSQL("ALTER TABLE translations ADD COLUMN publisher TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE translations ADD COLUMN licenseName TEXT NOT NULL DEFAULT 'Public Domain'")
            db.execSQL("ALTER TABLE translations ADD COLUMN licenseUrl TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE translations ADD COLUMN attributionText TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE translations ADD COLUMN versionLabel TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE translations ADD COLUMN sourceUrl TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE translations ADD COLUMN sourceFormat TEXT NOT NULL DEFAULT 'USFM 3.0'")
            db.execSQL("ALTER TABLE translations ADD COLUMN downloadSizeBytes INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE translations ADD COLUMN isInstalled INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE translations ADD COLUMN bookCount INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE translations ADD COLUMN chapterCount INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE translations ADD COLUMN installedAt INTEGER")

            db.execSQL("DELETE FROM verses")
            db.execSQL("DELETE FROM chapters")
            db.execSQL("DELETE FROM books")
            db.execSQL("DELETE FROM translations")

            db.execSQL("ALTER TABLE books ADD COLUMN usfmCode TEXT NOT NULL DEFAULT ''")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_books_translationCode_usfmCode ON books (translationCode, usfmCode)")

            db.execSQL("ALTER TABLE verses ADD COLUMN usfmCode TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE verses ADD COLUMN heading TEXT")
            db.execSQL("ALTER TABLE verses ADD COLUMN isParagraphStart INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE verses ADD COLUMN isPoetry INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE verses ADD COLUMN isOmittedInEdition INTEGER NOT NULL DEFAULT 0")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_verses_translationCode_usfmCode_chapterNumber_verseNumber ON verses (translationCode, usfmCode, chapterNumber, verseNumber)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS favourites (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    verseId TEXT NOT NULL,
                    translationCode TEXT NOT NULL,
                    usfmCode TEXT NOT NULL,
                    bookName TEXT NOT NULL,
                    chapterNumber INTEGER NOT NULL,
                    verseNumber INTEGER NOT NULL,
                    verseText TEXT NOT NULL,
                    createdAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_favourites_verseId ON favourites (verseId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_favourites_createdAt ON favourites (createdAt)")
        }
    }

    val MIGRATION_2_3: Migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 1. Bookmark folders
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS bookmark_folders (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    description TEXT NOT NULL DEFAULT '',
                    createdAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_bookmark_folders_name ON bookmark_folders (name)")

            // 2. Expand bookmarks with folderId, type, range, description, usfmCode
            db.execSQL("ALTER TABLE bookmarks ADD COLUMN usfmCode TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE bookmarks ADD COLUMN endVerseNumber INTEGER")
            db.execSQL("ALTER TABLE bookmarks ADD COLUMN bookmarkType TEXT NOT NULL DEFAULT 'VERSE'")
            db.execSQL("ALTER TABLE bookmarks ADD COLUMN description TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE bookmarks ADD COLUMN folderId INTEGER")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_bookmarks_folderId ON bookmarks (folderId)")

            // 3. Expand highlights with usfmCode and customColorHex
            db.execSQL("ALTER TABLE highlights ADD COLUMN usfmCode TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE highlights ADD COLUMN customColorHex INTEGER")

            // 4. Expand notes with usfmCode, noteType, attachedReferences
            db.execSQL("ALTER TABLE notes ADD COLUMN usfmCode TEXT")
            db.execSQL("ALTER TABLE notes ADD COLUMN noteType TEXT NOT NULL DEFAULT 'GENERAL'")
            db.execSQL("ALTER TABLE notes ADD COLUMN attachedReferences TEXT NOT NULL DEFAULT ''")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_noteType ON notes (noteType)")

            // 5. Expand reading_plans & reading_plan_days
            db.execSQL("ALTER TABLE reading_plans ADD COLUMN isPaused INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE reading_plans ADD COLUMN isCustom INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE reading_plans ADD COLUMN startDateEpochDay INTEGER")
            db.execSQL("ALTER TABLE reading_plans ADD COLUMN reminderEnabled INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE reading_plans ADD COLUMN reminderHour INTEGER NOT NULL DEFAULT 7")
            db.execSQL("ALTER TABLE reading_plans ADD COLUMN reminderMinute INTEGER NOT NULL DEFAULT 30")

            db.execSQL("ALTER TABLE reading_plan_days ADD COLUMN usfmCode TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE reading_plan_days ADD COLUMN endChapterNumber INTEGER")
            db.execSQL("ALTER TABLE reading_plan_days ADD COLUMN passageLabel TEXT NOT NULL DEFAULT ''")

            // 6. Create reading_sessions for real reading time & activity insights
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS reading_sessions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    bookId TEXT NOT NULL,
                    usfmCode TEXT NOT NULL,
                    bookName TEXT NOT NULL,
                    chapterNumber INTEGER NOT NULL,
                    translationCode TEXT NOT NULL,
                    startedAt INTEGER NOT NULL,
                    durationSeconds INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_reading_sessions_startedAt ON reading_sessions (startedAt)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_reading_sessions_usfmCode ON reading_sessions (usfmCode)")

            // 7. Create SQLite FTS4 virtual table mirroring verses and rebuild index immediately
            db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS `verses_fts` USING FTS4(`bookName` TEXT NOT NULL, `text` TEXT NOT NULL, content=`verses`)")
            db.execSQL("INSERT INTO verses_fts(verses_fts) VALUES('rebuild')")
        }
    }

    val MIGRATION_3_4: Migration = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS ai_conversations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    mode TEXT NOT NULL DEFAULT 'CHAT',
                    languageCode TEXT NOT NULL DEFAULT 'en',
                    contextReference TEXT NOT NULL DEFAULT '',
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_conversations_updatedAt ON ai_conversations (updatedAt)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_conversations_mode ON ai_conversations (mode)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS ai_messages (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    conversationId INTEGER NOT NULL,
                    isUser INTEGER NOT NULL,
                    text TEXT NOT NULL,
                    lens TEXT NOT NULL DEFAULT 'BALANCED',
                    languageCode TEXT NOT NULL DEFAULT 'en',
                    quotedReference TEXT NOT NULL DEFAULT '',
                    quotedScriptureText TEXT NOT NULL DEFAULT '',
                    quotedTranslationCode TEXT NOT NULL DEFAULT '',
                    structuredJson TEXT NOT NULL DEFAULT '',
                    isPinned INTEGER NOT NULL DEFAULT 0,
                    createdAt INTEGER NOT NULL,
                    FOREIGN KEY(conversationId) REFERENCES ai_conversations(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_messages_conversationId ON ai_messages (conversationId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_messages_createdAt ON ai_messages (createdAt)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS sermons (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    mainReference TEXT NOT NULL,
                    mainScriptureText TEXT NOT NULL DEFAULT '',
                    mainTranslationCode TEXT NOT NULL DEFAULT '',
                    audience TEXT NOT NULL DEFAULT 'Church Congregation',
                    introduction TEXT NOT NULL DEFAULT '',
                    mainPointsText TEXT NOT NULL DEFAULT '',
                    supportingScripturesText TEXT NOT NULL DEFAULT '',
                    historicalContext TEXT NOT NULL DEFAULT '',
                    illustrationsText TEXT NOT NULL DEFAULT '',
                    practicalApplicationsText TEXT NOT NULL DEFAULT '',
                    conclusion TEXT NOT NULL DEFAULT '',
                    discussionQuestionsText TEXT NOT NULL DEFAULT '',
                    prayerPointsText TEXT NOT NULL DEFAULT '',
                    languageCode TEXT NOT NULL DEFAULT 'en',
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_sermons_updatedAt ON sermons (updatedAt)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS bible_lessons (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    lessonType TEXT NOT NULL,
                    audienceAge TEXT NOT NULL,
                    passageReference TEXT NOT NULL,
                    scriptureText TEXT NOT NULL DEFAULT '',
                    translationCode TEXT NOT NULL DEFAULT '',
                    objective TEXT NOT NULL DEFAULT '',
                    introduction TEXT NOT NULL DEFAULT '',
                    teachingPointsText TEXT NOT NULL DEFAULT '',
                    activitiesText TEXT NOT NULL DEFAULT '',
                    discussionQuestionsText TEXT NOT NULL DEFAULT '',
                    application TEXT NOT NULL DEFAULT '',
                    closingPrayer TEXT NOT NULL DEFAULT '',
                    languageCode TEXT NOT NULL DEFAULT 'en',
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_bible_lessons_updatedAt ON bible_lessons (updatedAt)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_bible_lessons_lessonType ON bible_lessons (lessonType)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS prayer_entries (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    topic TEXT NOT NULL,
                    scriptureReference TEXT NOT NULL DEFAULT '',
                    scriptureText TEXT NOT NULL DEFAULT '',
                    translationCode TEXT NOT NULL DEFAULT '',
                    prayerBody TEXT NOT NULL,
                    reflectionNote TEXT NOT NULL DEFAULT '',
                    isAiDrafted INTEGER NOT NULL DEFAULT 0,
                    isFavorite INTEGER NOT NULL DEFAULT 0,
                    isAnswered INTEGER NOT NULL DEFAULT 0,
                    languageCode TEXT NOT NULL DEFAULT 'en',
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_prayer_entries_createdAt ON prayer_entries (createdAt)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_prayer_entries_topic ON prayer_entries (topic)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS quiz_attempts (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    scopeType TEXT NOT NULL,
                    scopeLabel TEXT NOT NULL,
                    difficulty TEXT NOT NULL,
                    questionType TEXT NOT NULL,
                    score INTEGER NOT NULL,
                    totalQuestions INTEGER NOT NULL,
                    languageCode TEXT NOT NULL DEFAULT 'en',
                    createdAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_quiz_attempts_createdAt ON quiz_attempts (createdAt)")
        }
    }

    val MIGRATION_4_5: Migration = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS memory_verses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    verseKey TEXT NOT NULL,
                    translationCode TEXT NOT NULL,
                    usfmCode TEXT NOT NULL,
                    bookName TEXT NOT NULL,
                    chapterNumber INTEGER NOT NULL,
                    startVerse INTEGER NOT NULL,
                    endVerse INTEGER,
                    verseText TEXT NOT NULL,
                    collectionLabel TEXT NOT NULL DEFAULT 'Core Scripture',
                    easeFactor REAL NOT NULL DEFAULT 2.5,
                    intervalDays INTEGER NOT NULL DEFAULT 0,
                    repetitions INTEGER NOT NULL DEFAULT 0,
                    nextReviewAt INTEGER NOT NULL,
                    lastReviewedAt INTEGER,
                    lastAccuracy REAL NOT NULL DEFAULT 0.0,
                    masteryLevel TEXT NOT NULL DEFAULT 'NEW',
                    totalReviews INTEGER NOT NULL DEFAULT 0,
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_memory_verses_verseKey ON memory_verses (verseKey)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_memory_verses_nextReviewAt ON memory_verses (nextReviewAt)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_memory_verses_masteryLevel ON memory_verses (masteryLevel)")

            db.execSQL("ALTER TABLE prayer_entries ADD COLUMN isEncrypted INTEGER NOT NULL DEFAULT 0")
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
}

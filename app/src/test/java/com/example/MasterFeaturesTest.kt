package com.example

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.core.security.OriaKeystoreVault
import com.example.data.local.MemoryVerseEntity
import com.example.data.local.OriaDatabase
import com.example.data.local.OriaMigrations
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.ReadingPlanDayEntity
import com.example.data.local.TranslationEntity
import com.example.domain.ai.QuizDifficulty
import com.example.domain.ai.ScriptureReferenceVerifier
import com.example.domain.memory.ReviewRating
import com.example.domain.memory.ScriptureMemoryEngine
import com.example.domain.study.LocalStudyRecommender
import com.example.domain.study.OfflineQuizGenerator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasterFeaturesTest {

    private fun buildDb(name: String? = null): OriaDatabase {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val builder = if (name == null) {
            Room.inMemoryDatabaseBuilder(ctx, OriaDatabase::class.java)
        } else {
            Room.databaseBuilder(ctx, OriaDatabase::class.java, name)
        }
        return builder
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .addMigrations(*OriaMigrations.ALL_MIGRATIONS)
            .build()
    }

    private suspend fun seedSamplePsalm23(db: OriaDatabase) {
        val dao = db.bibleDao()
        dao.insertTranslations(
            listOf(
                TranslationEntity(
                    code = "KJV",
                    name = "King James Version",
                    language = "English",
                    description = "Test KJV",
                    isInstalled = true,
                    bookCount = 1,
                    chapterCount = 1,
                    verseCount = 6
                )
            )
        )
        val sqlite = db.openHelper.writableDatabase
        sqlite.execSQL(
            "INSERT INTO books (id, translationCode, usfmCode, bookOrder, name, abbreviation, testament, category, chapterCount) " +
                "VALUES ('KJV_PSA', 'KJV', 'PSA', 19, 'Psalms', 'Ps', 'OT', 'Poetry', 1)"
        )
        sqlite.execSQL(
            "INSERT INTO chapters (id, bookId, chapterNumber, summary, verseCount) " +
                "VALUES ('KJV_PSA_23', 'KJV_PSA', 23, 'The Shepherd Psalm', 6)"
        )
        val verses = listOf(
            "The LORD is my shepherd; I shall not want.",
            "He maketh me to lie down in green pastures: he leadeth me beside the still waters.",
            "He restoreth my soul: he leadeth me in the paths of righteousness for his name's sake.",
            "Yea, though I walk through the valley of the shadow of death, I will fear no evil: for thou art with me; thy rod and thy staff they comfort me.",
            "Thou preparest a table before me in the presence of mine enemies: thou anointest my head with oil; my cup runneth over.",
            "Surely goodness and mercy shall follow me all the days of my life: and I will dwell in the house of the LORD for ever."
        )
        verses.forEachIndexed { idx, txt ->
            sqlite.execSQL(
                "INSERT INTO verses (id, translationCode, bookId, usfmCode, bookName, chapterNumber, verseNumber, text, isParagraphStart, isPoetry, isOmittedInEdition) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, 0, 0)",
                arrayOf<Any>("KJV_PSA_23_${idx + 1}", "KJV", "KJV_PSA", "PSA", "Psalms", 23, idx + 1, txt)
            )
        }
    }

    @Test
    fun memoryEngine_sm2ProgressionAndResetOnAgain() {
        val base = MemoryVerseEntity(
            verseKey = "KJV_JHN_3_16",
            translationCode = "KJV",
            usfmCode = "JHN",
            bookName = "John",
            chapterNumber = 3,
            startVerse = 16,
            verseText = "For God so loved the world."
        )
        val t0 = 1_700_000_000_000L

        val r1 = ScriptureMemoryEngine.scheduleReview(base, ReviewRating.GOOD, 1f, t0)
        assertEquals(1, r1.repetitions)
        assertEquals(1, r1.intervalDays)
        assertEquals("LEARNING", r1.masteryLevel)

        val r2 = ScriptureMemoryEngine.scheduleReview(r1, ReviewRating.GOOD, 1f, t0 + 86_400_000L)
        assertEquals(2, r2.repetitions)
        assertEquals(6, r2.intervalDays)
        assertEquals("REVIEWING", r2.masteryLevel)

        val r3 = ScriptureMemoryEngine.scheduleReview(r2, ReviewRating.EASY, 1f, t0 + 7 * 86_400_000L)
        assertEquals(3, r3.repetitions)
        assertTrue(r3.intervalDays >= 21)
        assertEquals("MASTERED", r3.masteryLevel)

        val lapse = ScriptureMemoryEngine.scheduleReview(r3, ReviewRating.AGAIN, 0.2f, t0 + 30 * 86_400_000L)
        assertEquals(0, lapse.repetitions)
        assertEquals(1, lapse.intervalDays)
        assertEquals("LEARNING", lapse.masteryLevel)
    }

    @Test
    fun memoryEngine_cluesAndRecallAccuracy() {
        val verse = "The LORD is my shepherd; I shall not want."
        val clue = ScriptureMemoryEngine.generateFirstLetterClue(verse)
        assertTrue(clue.startsWith("T__ L___ i_ m_ s_______;"))

        val (masked, hidden) = ScriptureMemoryEngine.generateBlankClue(verse, hideEvery = 2)
        assertTrue(masked.contains("_____"))
        assertTrue(hidden.isNotEmpty())

        assertEquals(1f, ScriptureMemoryEngine.calculateRecallAccuracy(verse, verse), 0.001f)
        val partial = ScriptureMemoryEngine.calculateRecallAccuracy(verse, "The LORD is my shepherd")
        assertTrue(partial in 0.5f..0.9f)
        assertEquals(0f, ScriptureMemoryEngine.calculateRecallAccuracy(verse, ""), 0.001f)
    }

    @Test
    fun scriptureReferenceVerifier_validatesAgainstLocalSqlite() = runBlocking {
        val db = buildDb()
        try {
            seedSamplePsalm23(db)
            val aiResponse = "Consider Psalm 23:1 and Psalm 23:4 for comfort. Avoid bogus Psalm 23:99 and John 99:12."
            val summary = ScriptureReferenceVerifier.verifyReferencesInText(
                text = aiResponse,
                bibleDao = db.bibleDao(),
                preferredTranslation = "KJV"
            )
            assertEquals(4, summary.totalCount)
            assertEquals(2, summary.verifiedCount)
            assertEquals(2, summary.unverifiedCount)
            assertTrue(summary.items.any { it.existsInLocalBible && it.normalizedLabel == "Psalms 23:1" })
            assertTrue(summary.items.any { !it.existsInLocalBible && it.rawLabel.contains("23:99") })
        } finally {
            db.close()
        }
    }

    @Test
    fun offlineQuizGenerator_buildsGroundedMixedQuizFromSqlite() = runBlocking {
        val db = buildDb()
        try {
            seedSamplePsalm23(db)
            val quiz = OfflineQuizGenerator.generateFromPassage(
                bibleDao = db.bibleDao(),
                rawPassageRef = "Psalm 23",
                translationCode = "KJV",
                difficulty = QuizDifficulty.INTERMEDIATE,
                questionCount = 5,
                seed = 42L
            )
            assertNotNull(quiz)
            assertEquals(5, quiz!!.questions.size)
            assertTrue(quiz.title.startsWith("Offline Quiz:"))
            assertTrue(quiz.questions.any { it.type == "MULTIPLE_CHOICE" && it.options.size == 4 })
            assertTrue(quiz.questions.any { it.type == "TRUE_FALSE" && it.options == listOf("True", "False") })
            assertTrue(quiz.questions.any { it.type == "FILL_BLANK" && it.options.isEmpty() })
            assertTrue(quiz.questions.all { it.scriptureReference.startsWith("Psalms 23:") })
        } finally {
            db.close()
        }
    }

    @Test
    fun localStudyRecommender_prioritizesDueMemoryPlanAndLastRead() {
        val now = 2_000_000_000L
        val dueCard = MemoryVerseEntity(
            verseKey = "KJV_PSA_23_1",
            translationCode = "KJV",
            usfmCode = "PSA",
            bookName = "Psalms",
            chapterNumber = 23,
            startVerse = 1,
            verseText = "The LORD is my shepherd.",
            nextReviewAt = now - 1000L
        )
        val planDay = ReadingPlanDayEntity(
            id = "p1_d1",
            planId = "p1",
            dayNumber = 1,
            title = "The Beginning",
            bookName = "Genesis",
            usfmCode = "GEN",
            chapterNumber = 1,
            passageLabel = "Genesis 1",
            reflection = "Creation"
        )
        val lastRead = ReadingHistoryEntity(
            bookId = "KJV_PSA",
            bookName = "Psalms",
            chapterNumber = 22,
            translationCode = "KJV"
        )
        val recs = LocalStudyRecommender.buildRecommendations(listOf(dueCard), planDay, lastRead, now)
        assertEquals(3, recs.size)
        assertEquals("MEMORY", recs[0].category)
        assertEquals("PLAN", recs[1].category)
        assertEquals("STUDY", recs[2].category)
    }

    @Test
    fun keystoreVault_handlesHostJvmGracefullyWithoutDataLoss() {
        val secret = "Lord, guide my steps today."
        val (payload, didEncrypt) = OriaKeystoreVault.encryptIfAvailable(secret)
        val restored = OriaKeystoreVault.decryptIfNeeded(payload, didEncrypt)
        assertEquals(secret, restored)
        // Unencrypted passthrough must always return exact original text
        assertFalse(OriaKeystoreVault.decryptIfNeeded("plain prayer", false).isEmpty())
        assertEquals("plain prayer", OriaKeystoreVault.decryptIfNeeded("plain prayer", false))
    }

    @Test
    fun memoryDao_persistsAcrossDatabaseCloseAndReopen() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbFile = File(ctx.cacheDir, "memory_persist_test.db")
        if (dbFile.exists()) dbFile.delete()
        try {
            val db1 = buildDb(dbFile.absolutePath)
            val id = db1.memoryDao().upsertMemoryVerse(
                MemoryVerseEntity(
                    verseKey = "KJV_PSA_23_1",
                    translationCode = "KJV",
                    usfmCode = "PSA",
                    bookName = "Psalms",
                    chapterNumber = 23,
                    startVerse = 1,
                    verseText = "The LORD is my shepherd; I shall not want."
                )
            )
            assertTrue(id > 0L)
            db1.close()

            val db2 = buildDb(dbFile.absolutePath)
            val loaded = db2.memoryDao().observeAllMemoryVerses().first()
            assertEquals(1, loaded.size)
            assertEquals("KJV_PSA_23_1", loaded.first().verseKey)
            assertEquals("Psalms 23:1", loaded.first().referenceLabel)
            db2.close()
        } finally {
            dbFile.delete()
        }
    }

    @Test
    fun migration4To5_createsMemoryTableAndIsEncryptedColumnPreservingData() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbFile = File(ctx.cacheDir, "mig_4_5_test.db")
        if (dbFile.exists()) dbFile.delete()
        try {
            val callback = object : SupportSQLiteOpenHelper.Callback(4) {
                override fun onCreate(db: SupportSQLiteDatabase) {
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
                    db.execSQL(
                        "INSERT INTO prayer_entries (title, topic, prayerBody, createdAt, updatedAt) VALUES ('Morning', 'Gratitude', 'Thank you Lord.', 100, 100)"
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }
            val helper = FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(ctx)
                    .name(dbFile.absolutePath)
                    .callback(callback)
                    .build()
            )
            val sqlite = helper.writableDatabase
            OriaMigrations.MIGRATION_4_5.migrate(sqlite)

            // Verify existing prayer preserved with default isEncrypted = 0
            sqlite.query("SELECT title, isEncrypted FROM prayer_entries").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("Morning", c.getString(0))
                assertEquals(0, c.getInt(1))
            }

            // Verify memory_verses table exists and accepts inserts
            sqlite.execSQL(
                """
                INSERT INTO memory_verses (verseKey, translationCode, usfmCode, bookName, chapterNumber, startVerse, verseText, nextReviewAt, createdAt, updatedAt)
                VALUES ('KJV_JHN_3_16', 'KJV', 'JHN', 'John', 3, 16, 'For God so loved the world.', 100, 100, 100)
                """.trimIndent()
            )
            sqlite.query("SELECT verseKey, masteryLevel FROM memory_verses").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("KJV_JHN_3_16", c.getString(0))
                assertEquals("NEW", c.getString(1))
            }
            helper.close()
        } finally {
            dbFile.delete()
        }
    }
}

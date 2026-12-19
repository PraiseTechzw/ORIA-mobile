package com.example

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BookEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.BookmarkFolderEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.NoteEntity
import com.example.data.local.OriaDatabase
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.ReadingSessionEntity
import com.example.data.local.ScripturePlanGenerator
import com.example.data.local.TranslationEntity
import com.example.data.local.VerseEntity
import com.example.domain.bible.BibleSearchEngine
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.bible.SearchMatchMode
import com.example.domain.bible.SearchRequest
import com.example.domain.bible.SearchScope
import com.example.domain.insights.ReadingInsightsCalculator
import com.example.domain.reference.BibleReferenceDataA
import com.example.domain.reference.BibleReferenceDataB
import com.example.domain.reference.BibleReferenceDataC
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudyEnvironmentTest {

    @Test
    fun parseReference_handlesStandardAndShorthandFormats() {
        val jn = BibleSearchEngine.parseReference("John 3:16")
        assertNotNull(jn)
        assertEquals("JHN", jn!!.usfmCode)
        assertEquals(3, jn.chapterNumber)
        assertEquals(16, jn.startVerse)
        assertNull(jn.endVerse)

        val cor = BibleSearchEngine.parseReference("1 Cor 13:4-7")
        assertNotNull(cor)
        assertEquals("1CO", cor!!.usfmCode)
        assertEquals(13, cor.chapterNumber)
        assertEquals(4, cor.startVerse)
        assertEquals(7, cor.endVerse)

        val ps = BibleSearchEngine.parseReference("Ps 23")
        assertNotNull(ps)
        assertEquals("PSA", ps!!.usfmCode)
        assertEquals(23, ps.chapterNumber)
        assertNull(ps.startVerse)

        assertNull(BibleSearchEngine.parseReference("NotABook 99:1"))
        assertNull(BibleSearchEngine.parseReference("John 999:1"))
    }

    @Test
    fun buildFtsExpression_andHighlightTerms_workAccurately() {
        assertEquals("\"still waters\"", BibleSearchEngine.buildFtsMatchExpression("still waters", SearchMatchMode.EXACT_PHRASE))
        assertEquals("\"good shepherd\"", BibleSearchEngine.buildFtsMatchExpression("\"good shepherd\"", SearchMatchMode.ALL_WORDS))
        assertEquals("faith* hope*", BibleSearchEngine.buildFtsMatchExpression("faith hope", SearchMatchMode.ALL_WORDS))
        assertEquals("grace* OR peace*", BibleSearchEngine.buildFtsMatchExpression("grace peace", SearchMatchMode.SINGLE_OR_ANY))

        val terms = BibleSearchEngine.extractHighlightTerms("\"still waters\" shepherd")
        assertEquals(listOf("still", "waters", "shepherd"), terms)
    }

    @Test
    fun scripturePlanGenerator_producesCompleteCanonicalSchedules() {
        val (plans, days) = ScripturePlanGenerator.buildAllPresetPlans()
        assertEquals(6, plans.size)

        val byPlan = days.groupBy { it.planId }
        assertEquals(365, byPlan["plan_one_year"]?.size)
        assertEquals(90, byPlan["plan_90_day"]?.size)
        assertEquals(365, byPlan["plan_chronological"]?.size)
        assertEquals(30, byPlan["plan_nt_30"]?.size)
        assertEquals(31, byPlan["plan_psalms_proverbs"]?.size)
        assertEquals(30, byPlan["plan_gospels_30"]?.size)

        val (customPlan, customDays) = ScripturePlanGenerator.buildCustomPlan(
            title = "Gospels Sprint",
            description = "Morning study",
            scope = "GOSPELS",
            totalDays = 20,
            reminderEnabled = true,
            reminderHour = 6,
            reminderMinute = 30
        )
        assertTrue(customPlan.isCustom)
        assertEquals(20, customPlan.totalDays)
        assertEquals(20, customDays.size)
        assertTrue(customDays.all { it.usfmCode in setOf("MAT", "MRK", "LUK", "JHN") })
    }

    @Test
    fun readingInsightsCalculator_computesStreaksAndBuckets() {
        val now = 1_735_000_000_000L
        val dayMs = TimeUnit.DAYS.toMillis(1)
        val history = listOf(
            ReadingHistoryEntity(bookId = "KJV_OBA", bookName = "Obadiah", chapterNumber = 1, translationCode = "KJV", visitedAt = now),
            ReadingHistoryEntity(bookId = "KJV_PSA", bookName = "Psalms", chapterNumber = 23, translationCode = "KJV", visitedAt = now - dayMs),
            ReadingHistoryEntity(bookId = "KJV_PSA", bookName = "Psalms", chapterNumber = 24, translationCode = "KJV", visitedAt = now - 2 * dayMs),
            ReadingHistoryEntity(bookId = "KJV_JHN", bookName = "John", chapterNumber = 3, translationCode = "KJV", visitedAt = now - 5 * dayMs)
        )
        val sessions = listOf(
            ReadingSessionEntity(bookId = "KJV_OBA", usfmCode = "OBA", bookName = "Obadiah", chapterNumber = 1, translationCode = "KJV", startedAt = now, durationSeconds = 180),
            ReadingSessionEntity(bookId = "KJV_PSA", usfmCode = "PSA", bookName = "Psalms", chapterNumber = 23, translationCode = "KJV", startedAt = now - dayMs, durationSeconds = 300)
        )
        val highlights = listOf(
            HighlightEntity(verseId = "v1", translationCode = "KJV", bookId = "KJV_PSA", usfmCode = "PSA", bookName = "Psalms", chapterNumber = 23, verseNumber = 1, verseText = "The LORD is my shepherd", colorKey = "amber"),
            HighlightEntity(verseId = "v2", translationCode = "KJV", bookId = "KJV_PSA", usfmCode = "PSA", bookName = "Psalms", chapterNumber = 23, verseNumber = 2, verseText = "He leadeth me beside the still waters", colorKey = "sage")
        )

        val stats = ReadingInsightsCalculator.calculate(history, sessions, highlights, now)
        assertEquals(3, stats.currentStreakDays)
        assertEquals(3, stats.longestStreakDays)
        assertEquals(4, stats.uniqueChaptersRead)
        assertEquals(1, stats.booksCompleted) // Obadiah has 1 chapter
        assertEquals(8, stats.totalReadingMinutes) // (180 + 300) / 60
        assertEquals("Psalms", stats.mostHighlightedBooks.first().first)
        assertEquals(2, stats.mostHighlightedBooks.first().second)
        assertEquals(7, stats.weeklyActivity.size)
        assertEquals(30, stats.monthlyActivity.size)
    }

    @Test
    fun referenceToolsDatasets_arePopulatedWithValidCanonicalUsfmCodes() {
        val allCitations = buildList {
            BibleReferenceDataA.dictionary.forEach { addAll(it.citations) }
            BibleReferenceDataA.glossary.forEach { addAll(it.citations) }
            BibleReferenceDataA.characters.forEach { addAll(it.citations) }
            BibleReferenceDataA.places.forEach { addAll(it.citations) }
            BibleReferenceDataB.timeline.forEach { addAll(it.citations) }
            BibleReferenceDataB.miracles.forEach { addAll(it.citations) }
            BibleReferenceDataB.parables.forEach { addAll(it.citations) }
            BibleReferenceDataC.prophecies.forEach { addAll(it.citations) }
            BibleReferenceDataC.genealogies.forEach { addAll(it.citations) }
            BibleReferenceDataC.gospelHarmony.forEach {
                listOfNotNull(it.matthew, it.mark, it.luke, it.john).let(::addAll)
            }
        }
        assertTrue(allCitations.size > 100)
        assertTrue(BibleReferenceDataA.dictionary.isNotEmpty())
        assertTrue(BibleReferenceDataA.glossary.isNotEmpty())
        assertTrue(BibleReferenceDataA.characters.isNotEmpty())
        assertTrue(BibleReferenceDataA.places.isNotEmpty())
        assertTrue(BibleReferenceDataB.timeline.isNotEmpty())
        assertTrue(BibleReferenceDataB.miracles.isNotEmpty())
        assertTrue(BibleReferenceDataB.parables.isNotEmpty())
        assertTrue(BibleReferenceDataC.prophecies.isNotEmpty())
        assertTrue(BibleReferenceDataC.genealogies.isNotEmpty())
        assertTrue(BibleReferenceDataC.gospelHarmony.isNotEmpty())

        allCitations.forEach { c ->
            val spec = CanonicalBibleCatalog.byUsfmCode[c.usfmCode]
            assertNotNull("Unknown USFM code ${c.usfmCode} on ${c.label}", spec)
            assertTrue("Chapter ${c.chapter} out of range for ${c.usfmCode}", c.chapter in 1..spec!!.expectedChapters)
        }
    }

    @Test
    fun roomPersistenceAndFts4Search_surviveDatabaseCloseAndReopen() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbFile = File(context.cacheDir, "oria_study_persist_test.db")
        if (dbFile.exists()) dbFile.delete()

        fun openDb(): OriaDatabase = Room.databaseBuilder(context, OriaDatabase::class.java, dbFile.absolutePath)
            .allowMainThreadQueries()
            .build()

        // Session 1: Populate Bible rows, rebuild FTS4, create study data
        val db1 = openDb()
        try {
            db1.bibleDao().insertTranslations(
                listOf(
                    TranslationEntity(code = "KJV", name = "King James Version", language = "English", description = "Public Domain", isInstalled = true, bookCount = 2)
                )
            )
            val sqlDb = db1.openHelper.writableDatabase
            sqlDb.execSQL(
                "INSERT INTO books (id, translationCode, usfmCode, bookOrder, name, abbreviation, testament, category, chapterCount) VALUES " +
                    "('KJV_PSA', 'KJV', 'PSA', 19, 'Psalms', 'Ps', 'OT', 'Wisdom', 150), " +
                    "('KJV_JHN', 'KJV', 'JHN', 43, 'John', 'Jn', 'NT', 'Gospels', 21)"
            )
            sqlDb.execSQL(
                "INSERT INTO chapters (id, bookId, chapterNumber, summary, verseCount) VALUES " +
                    "('KJV_PSA_23', 'KJV_PSA', 23, '', 2), " +
                    "('KJV_JHN_3', 'KJV_JHN', 3, '', 1)"
            )
            sqlDb.execSQL(
                "INSERT INTO verses (id, translationCode, bookId, usfmCode, bookName, chapterNumber, verseNumber, text, heading, isParagraphStart, isPoetry, isOmittedInEdition) VALUES " +
                    "('KJV_PSA_23_1', 'KJV', 'KJV_PSA', 'PSA', 'Psalms', 23, 1, 'The LORD is my shepherd; I shall not want.', NULL, 1, 1, 0), " +
                    "('KJV_PSA_23_2', 'KJV', 'KJV_PSA', 'PSA', 'Psalms', 23, 2, 'He maketh me to lie down in green pastures: he leadeth me beside the still waters.', NULL, 0, 1, 0), " +
                    "('KJV_JHN_3_16', 'KJV', 'KJV_JHN', 'JHN', 'John', 3, 16, 'For God so loved the world, that he gave his only begotten Son.', NULL, 0, 0, 0)"
            )
            db1.bibleDao().rebuildFtsIndex()

            // Verify FTS4 single word, exact phrase, and OT/NT scoping
            val single = BibleSearchEngine.search(db1.bibleDao(), SearchRequest("shepherd", listOf("KJV")))
            assertTrue(single.usedFts)
            assertEquals(1, single.results.size)

            val phrase = BibleSearchEngine.search(db1.bibleDao(), SearchRequest("still waters", listOf("KJV"), matchMode = SearchMatchMode.EXACT_PHRASE))
            assertEquals(1, phrase.results.size)
            assertEquals(2, phrase.results.first().verseNumber)

            val ntOnly = BibleSearchEngine.search(db1.bibleDao(), SearchRequest("shepherd", listOf("KJV"), scope = SearchScope.NT))
            assertTrue(ntOnly.results.isEmpty())

            val otBook = BibleSearchEngine.search(db1.bibleDao(), SearchRequest("loved", listOf("KJV"), scope = SearchScope.BOOK, bookUsfmCode = "JHN"))
            assertEquals(1, otBook.results.size)

            // Save Folder + Bookmark + Custom Highlight + Rich Note + Custom Plan + Progress + Session
            val folderId = db1.studyDao().insertBookmarkFolder(BookmarkFolderEntity(name = "Comfort", description = "Peace passages"))
            db1.studyDao().upsertBookmark(
                BookmarkEntity(
                    verseId = "KJV_PSA_23_1",
                    translationCode = "KJV",
                    bookId = "KJV_PSA",
                    usfmCode = "PSA",
                    bookName = "Psalms",
                    chapterNumber = 23,
                    verseNumber = 1,
                    bookmarkType = "VERSE",
                    verseText = "The LORD is my shepherd",
                    label = "Shepherd",
                    description = "Evening comfort",
                    folderId = folderId
                )
            )
            db1.studyDao().upsertHighlight(
                HighlightEntity(
                    verseId = "KJV_JHN_3_16",
                    translationCode = "KJV",
                    bookId = "KJV_JHN",
                    usfmCode = "JHN",
                    bookName = "John",
                    chapterNumber = 3,
                    verseNumber = 16,
                    verseText = "For God so loved the world",
                    colorKey = "custom_f4c563",
                    customColorHex = 0xFFF4C563L
                )
            )
            db1.studyDao().insertNote(
                NoteEntity(
                    verseId = "KJV_PSA_23_1",
                    translationCode = "KJV",
                    bookId = "KJV_PSA",
                    usfmCode = "PSA",
                    bookName = "Psalms",
                    chapterNumber = 23,
                    verseNumber = 1,
                    noteType = "VERSE",
                    title = "Shepherd Study",
                    body = "# Heading\n- **Trust**\n> Peace",
                    tags = "trust,peace",
                    attachedReferences = "John 10:11"
                )
            )
            val (customPlan, customDays) = ScripturePlanGenerator.buildCustomPlan("John Study", "21 day plan", "JHN", 21, true, 7, 0)
            db1.historyAndPlanDao().insertPlans(listOf(customPlan))
            db1.historyAndPlanDao().insertPlanDays(customDays)
            db1.historyAndPlanDao().setPlanPaused(customPlan.id, true)
            db1.historyAndPlanDao().upsertProgress(ReadingProgressEntity("${customPlan.id}_1", customPlan.id, 1, true))
            db1.historyAndPlanDao().insertReadingSession(ReadingSessionEntity(bookId = "KJV_PSA", usfmCode = "PSA", bookName = "Psalms", chapterNumber = 23, translationCode = "KJV", startedAt = System.currentTimeMillis(), durationSeconds = 120))
        } finally {
            db1.close()
        }

        // Session 2: Reopen DB from disk and verify every record persisted intact
        val db2 = openDb()
        try {
            val folders = db2.studyDao().observeBookmarkFolders().first()
            assertEquals(1, folders.size)
            assertEquals("Comfort", folders.first().name)

            val bookmarks = db2.studyDao().observeBookmarks().first()
            assertEquals(1, bookmarks.size)
            assertEquals(folders.first().id, bookmarks.first().folderId)
            assertEquals("Evening comfort", bookmarks.first().description)

            val highlights = db2.studyDao().observeHighlights().first()
            assertEquals(1, highlights.size)
            assertEquals(0xFFF4C563L, highlights.first().customColorHex)

            val notes = db2.studyDao().observeNotes().first()
            assertEquals(1, notes.size)
            assertEquals("John 10:11", notes.first().attachedReferences)
            assertTrue(notes.first().body.contains("# Heading"))

            val plans = db2.historyAndPlanDao().observePlans().first()
            assertEquals(1, plans.size)
            assertTrue(plans.first().isPaused)
            assertTrue(plans.first().reminderEnabled)

            val progress = db2.historyAndPlanDao().observeAllProgress().first()
            assertEquals(1, progress.size)

            val sessions = db2.historyAndPlanDao().observeAllSessions().first()
            assertEquals(1, sessions.size)
            assertEquals(120, sessions.first().durationSeconds)
        } finally {
            db2.close()
            dbFile.delete()
        }
    }
}

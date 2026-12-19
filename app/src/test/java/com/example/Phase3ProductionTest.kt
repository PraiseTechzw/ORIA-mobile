package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BookmarkEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.MemoryVerseEntity
import com.example.data.local.NoteEntity
import com.example.data.local.OriaDatabase
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.TranslationEntity
import com.example.domain.backup.BackupParseResult
import com.example.domain.backup.OriaBackupManager
import com.example.domain.backup.OriaBackupPayload
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.navigation.OriaDeepLink
import com.example.domain.navigation.OriaDeepLinkParser
import com.example.ui.study.StudyTab
import com.example.widget.OriaVerseWidgetProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Phase3ProductionTest {

    @Test
    fun backupManager_roundTripsValidJsonAndRejectsInvalidPayloads() {
        val original = OriaBackupPayload(
            schemaVersion = OriaBackupManager.CURRENT_SCHEMA_VERSION,
            exportedAt = 1_700_000_000_000L,
            bookmarks = listOf(
                BookmarkEntity(
                    verseId = "KJV_JHN_3_16",
                    translationCode = "KJV",
                    bookId = "KJV_JHN",
                    usfmCode = "JHN",
                    bookName = "John",
                    chapterNumber = 3,
                    verseNumber = 16,
                    verseText = "For God so loved the world."
                )
            ),
            highlights = listOf(
                HighlightEntity(
                    verseId = "KJV_PSA_23_1",
                    translationCode = "KJV",
                    bookId = "KJV_PSA",
                    usfmCode = "PSA",
                    bookName = "Psalms",
                    chapterNumber = 23,
                    verseNumber = 1,
                    verseText = "The LORD is my shepherd.",
                    colorKey = "GOLD"
                )
            ),
            notes = listOf(
                NoteEntity(
                    title = "Grace Reflection",
                    body = "Unmerited favor.",
                    createdAt = 100L,
                    updatedAt = 200L
                )
            ),
            memoryVerses = listOf(
                MemoryVerseEntity(
                    verseKey = "KJV_ROM_8_28",
                    translationCode = "KJV",
                    usfmCode = "ROM",
                    bookName = "Romans",
                    chapterNumber = 8,
                    startVerse = 28,
                    verseText = "And we know that all things work together for good.",
                    masteryLevel = "LEARNING",
                    createdAt = 100L,
                    updatedAt = 300L
                )
            ),
            readingProgress = listOf(
                ReadingProgressEntity(
                    id = "plan1_1",
                    planId = "plan1",
                    dayNumber = 1,
                    isCompleted = true,
                    completedAt = 500L
                )
            )
        )

        val json = OriaBackupManager.serialize(original)
        val parsed = OriaBackupManager.parse(json)
        assertTrue(parsed is BackupParseResult.Valid)
        val restored = (parsed as BackupParseResult.Valid).payload
        assertEquals(1, restored.bookmarks.size)
        assertEquals(1, restored.highlights.size)
        assertEquals(1, restored.notes.size)
        assertEquals(1, restored.memoryVerses.size)
        assertEquals(1, restored.readingProgress.size)
        assertEquals("plan1_1", restored.readingProgress.first().id)

        assertTrue(OriaBackupManager.parse("") is BackupParseResult.Invalid)
        assertTrue(OriaBackupManager.parse("{not json") is BackupParseResult.Invalid)
        assertTrue(OriaBackupManager.parse("""{"app":"OTHER","schemaVersion":1}""") is BackupParseResult.Invalid)
        assertTrue(OriaBackupManager.parse("""{"app":"ORIA","schemaVersion":99}""") is BackupParseResult.Invalid)
    }

    @Test
    fun backupManager_resolvesConflictsKeepingNewestTimestamp() {
        val existingNotes = listOf(
            NoteEntity(id = 1L, title = "Sermon Note", body = "Old body", createdAt = 100L, updatedAt = 200L)
        )
        val incomingNotes = listOf(
            NoteEntity(title = "Sermon Note", body = "New body", createdAt = 100L, updatedAt = 500L),
            NoteEntity(title = "Brand New", body = "Fresh entry", createdAt = 300L, updatedAt = 300L)
        )
        val (toInsert, toUpdate) = OriaBackupManager.mergeNotes(existingNotes, incomingNotes)
        assertEquals(1, toInsert.size)
        assertEquals("Brand New", toInsert.first().title)
        assertEquals(1, toUpdate.size)
        assertEquals(1L, toUpdate.first().id)
        assertEquals("New body", toUpdate.first().body)

        val existingOlder = listOf(
            NoteEntity(id = 2L, title = "Sermon Note", body = "Current newer", createdAt = 100L, updatedAt = 900L)
        )
        val (_, staleUpdate) = OriaBackupManager.mergeNotes(existingOlder, incomingNotes.take(1))
        assertTrue("Stale incoming note must not overwrite newer local copy", staleUpdate.isEmpty())
    }

    @Test
    fun deepLinkParser_validatesSchemeBooksAndBounds() {
        val bible = OriaDeepLinkParser.parse("oria://bible/JHN/3/16")
        assertTrue(bible is OriaDeepLink.BiblePassage)
        bible as OriaDeepLink.BiblePassage
        assertEquals("JHN", bible.usfmCode)
        assertEquals(3, bible.chapter)
        assertEquals(16, bible.verse)

        val mem = OriaDeepLinkParser.parse("oria://study/memory")
        assertEquals(OriaDeepLink.OpenStudy(StudyTab.MEMORY), mem)

        val world = OriaDeepLinkParser.parse("oria://study/world")
        assertEquals(OriaDeepLink.OpenStudy(StudyTab.WORLD), world)

        assertNull(OriaDeepLinkParser.parse("javascript:alert(1)"))
        assertNull(OriaDeepLinkParser.parse("https://evil.example/bible/JHN/3/16"))
        assertNull(OriaDeepLinkParser.parse("oria://bible/XYZ/1/1"))
        assertNull(OriaDeepLinkParser.parse("oria://bible/JHN/0/1"))
        assertNull(OriaDeepLinkParser.parse("oria://bible/JHN/999/1"))
        assertNull(OriaDeepLinkParser.parse("oria://study/unknown"))
    }

    @Test
    fun widgetDailyVerse_returnsVerifiedCanonicalVerseForEveryDayOfYear() {
        for (day in 1..366) {
            val v = OriaVerseWidgetProvider.verseForDayOfYear(day)
            assertTrue(v.text.isNotBlank())
            assertTrue(v.reference.isNotBlank())
            val meta = CanonicalBibleCatalog.byUsfmCode[v.usfmCode]
            assertNotNull("Unknown USFM code in widget: ${v.usfmCode}", meta)
            assertTrue(v.chapter in 1..meta!!.expectedChapters)
        }
    }

    @Test
    fun clearPersonalStudyData_preservesInstalledBibleCatalog() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, OriaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val kjv = CanonicalBibleCatalog.translations.first { it.code == "KJV" }
            db.bibleDao().insertTranslations(
                listOf(
                    TranslationEntity(
                        code = kjv.code,
                        name = kjv.name,
                        shortName = kjv.shortName,
                        language = kjv.language,
                        languageCode = kjv.languageCode,
                        description = kjv.description,
                        publisher = kjv.publisher,
                        licenseName = kjv.licenseName,
                        licenseUrl = kjv.licenseUrl,
                        attributionText = kjv.attributionText,
                        versionLabel = kjv.versionLabel,
                        sourceUrl = kjv.sourceUrl,
                        sourceFormat = kjv.sourceFormat,
                        downloadSizeBytes = kjv.downloadSizeBytes,
                        isDefault = true,
                        isOfflineAvailable = true,
                        isInstalled = true,
                        bookCount = 66,
                        chapterCount = 1189,
                        verseCount = 31102
                    )
                )
            )
            db.studyDao().insertNote(NoteEntity(title = "Private Note", body = "Keep safe"))
            db.studyDao().upsertBookmark(
                BookmarkEntity(
                    verseId = "KJV_PSA_23_1",
                    translationCode = "KJV",
                    bookId = "KJV_PSA",
                    usfmCode = "PSA",
                    bookName = "Psalms",
                    chapterNumber = 23,
                    verseNumber = 1,
                    verseText = "The LORD is my shepherd."
                )
            )
            db.memoryDao().upsertMemoryVerse(
                MemoryVerseEntity(
                    verseKey = "KJV_PSA_23_1",
                    translationCode = "KJV",
                    usfmCode = "PSA",
                    bookName = "Psalms",
                    chapterNumber = 23,
                    startVerse = 1,
                    verseText = "The LORD is my shepherd."
                )
            )

            // Execute personal data wipe
            db.studyDao().clearNotes()
            db.studyDao().clearBookmarks()
            db.memoryDao().clearAllMemoryVerses()

            assertTrue(db.studyDao().observeNotes().first().isEmpty())
            assertTrue(db.studyDao().observeBookmarks().first().isEmpty())
            assertEquals(0, db.memoryDao().countAll())
            assertEquals(1, db.bibleDao().countInstalledTranslations())
        } finally {
            db.close()
        }
    }
}

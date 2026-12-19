package com.example

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OriaDatabase
import com.example.data.sync.SyncWinner
import com.example.data.sync.resolveLastWriteWins
import com.example.data.sync.sanitizeFirestoreDocId
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.bible.UsfmBibleImporter
import com.example.domain.reference.WorldExplorerData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WorldExplorerAndSyncTest {

    @Test
    fun ensureCatalog_doesNotCascadeWipeInstalledTranslations_andHealsCorruptedRows() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, OriaDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(object : androidx.room.RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    db.setForeignKeyConstraintsEnabled(true)
                }
            })
            .build()
        try {
            OriaDatabase.ensureCatalogAndDefaultBible(context, db)
            val importer = UsfmBibleImporter(context, db)
            val sna = CanonicalBibleCatalog.translations.first { it.code == "SNA" }
            val snaReport = importer.installFromAsset(sna)
            assertEquals("SNA initial install should have 66 books", 66, snaReport.bookCount)

            // Re-run catalog sync (simulating app restart with foreign keys enabled)
            OriaDatabase.ensureCatalogAndDefaultBible(context, db)

            assertEquals("KJV must keep all 66 books across restarts", 66, db.bibleDao().countBooksForTranslation("KJV"))
            assertEquals("SNA must keep all 66 books across restarts", 66, db.bibleDao().countBooksForTranslation("SNA"))
            assertEquals("SNA integrity check must verify 66 books", 66, importer.verifyInstalledTranslation("SNA").bookCount)
            assertTrue("SNA must remain marked installed", db.bibleDao().getTranslation("SNA")?.isInstalled == true)
        } finally {
            db.close()
        }
    }

    @Test
    fun ensureCatalog_reconcilesAndAutoHealsZeroBookStaleTranslation() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, OriaDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(object : androidx.room.RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    db.setForeignKeyConstraintsEnabled(true)
                }
            })
            .build()
        try {
            OriaDatabase.ensureCatalogAndDefaultBible(context, db)
            // Simulate legacy bug state: ASV marked isInstalled = 1, bookCount = 66, yet 0 books exist
            db.bibleDao().updateTranslationStats(
                code = "ASV",
                isInstalled = true,
                bookCount = 66,
                chapterCount = 1189,
                verseCount = 31102,
                installedAt = System.currentTimeMillis()
            )
            assertEquals(0, db.bibleDao().countBooksForTranslation("ASV"))

            OriaDatabase.ensureCatalogAndDefaultBible(context, db)

            assertEquals("ASV must self-heal to 66 real books", 66, db.bibleDao().countBooksForTranslation("ASV"))
            assertTrue("ASV must remain installed after self-heal", db.bibleDao().getTranslation("ASV")?.isInstalled == true)
        } finally {
            db.close()
        }
    }

    @Test
    fun worldExplorerDataset_allRequiredPlacesRoutesErasTreesAndLinksResolve() {
        val requiredPlaceIds = listOf(
            "jerusalem", "bethlehem", "nazareth", "galilee", "samaria", "judea",
            "egypt", "babylon", "antioch", "damascus", "corinth", "ephesus", "rome"
        )
        for (id in requiredPlaceIds) {
            val p = WorldExplorerData.placeById[id]
            assertNotNull("Missing required place: $id", p)
            assertTrue("Place $id lon out of map bounds", p!!.lon in 10.5..48.0)
            assertTrue("Place $id lat out of map bounds", p.lat in 26.5..43.8)
            assertTrue("Place $id missing citations", p.citations.isNotEmpty())
        }

        assertEquals("Expected all 13 chronological timeline eras", 13, WorldExplorerData.timelineEras.size)
        assertTrue("Expected at least 6 biblical routes", WorldExplorerData.routes.size >= 6)
        for (route in WorldExplorerData.routes) {
            for (stop in route.waypoints) {
                assertNotNull("Route ${route.id} references unknown place ${stop.placeId}", WorldExplorerData.placeById[stop.placeId])
            }
        }

        assertEquals("Expected 6 interactive family trees", 6, WorldExplorerData.familyTrees.size)
        for (tree in WorldExplorerData.familyTrees) {
            assertTrue("Tree ${tree.id} must have members", tree.members.isNotEmpty())
            tree.members.forEach { assertTrue("Member ${it.id} missing citation", it.citations.isNotEmpty()) }
        }

        assertTrue("Expected OT kings timeline", WorldExplorerData.otKings.size >= 15)
        assertTrue("Expected prophecy fulfilment entries", WorldExplorerData.prophecies.size >= 10)
        for (ev in WorldExplorerData.events) {
            assertNotNull("Event ${ev.id} missing place ${ev.placeId}", WorldExplorerData.placeById[ev.placeId])
            for (rel in ev.relatedEventIds) {
                assertNotNull("Event ${ev.id} has dangling relatedEventId $rel", WorldExplorerData.eventById[rel])
            }
        }
    }

    @Test
    fun cloudSyncHelpers_resolveLastWriteWinsAndSanitizeIds() {
        assertEquals(SyncWinner.REMOTE, resolveLastWriteWins(localUpdatedAtMs = 100L, remoteUpdatedAtMs = 200L))
        assertEquals(SyncWinner.LOCAL, resolveLastWriteWins(localUpdatedAtMs = 300L, remoteUpdatedAtMs = 200L))
        assertEquals(SyncWinner.EQUAL, resolveLastWriteWins(localUpdatedAtMs = 200L, remoteUpdatedAtMs = 200L))

        val id = sanitizeFirestoreDocId("KJV/John 3:16 (saved)")
        assertTrue("Sanitized doc ID must match Firestore rule regex: $id", id.matches(Regex("^[a-zA-Z0-9_-]{1,128}$")))
    }
}

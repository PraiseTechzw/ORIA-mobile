package com.example

import com.example.domain.bible.BibleIntegrityVerifier
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.bible.ParsedBook
import com.example.domain.bible.ParsedChapter
import com.example.domain.bible.ParsedTranslation
import com.example.domain.bible.ParsedVerse
import com.example.domain.bible.UsfmBibleParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.GZIPInputStream

class UsfmImporterAndIntegrityTest {

    private fun assetFile(relativePath: String): File {
        val direct = File("src/main/assets/$relativePath")
        if (direct.exists()) return direct
        val fromRoot = File("app/src/main/assets/$relativePath")
        if (fromRoot.exists()) return fromRoot
        throw AssertionError("Could not locate asset file: $relativePath (cwd=${File(".").absolutePath})")
    }

    private fun verifyBundledTranslation(
        code: String,
        expectedMinVerses: Int,
        expectedOmittedCount: Int
    ) {
        val zip = assetFile("bibles/$code.zip")
        assertTrue("$code.zip must exist", zip.exists())

        val parsed = zip.inputStream().use { stream ->
            UsfmBibleParser.parseZipStream(code, stream)
        }
        val report = BibleIntegrityVerifier.verify(parsed)

        assertEquals("$code book count", CanonicalBibleCatalog.EXPECTED_BOOK_COUNT, report.bookCount)
        assertEquals("$code OT book count", CanonicalBibleCatalog.EXPECTED_OT_BOOKS, report.otBookCount)
        assertEquals("$code NT book count", CanonicalBibleCatalog.EXPECTED_NT_BOOKS, report.ntBookCount)
        assertEquals("$code chapter count", CanonicalBibleCatalog.EXPECTED_TOTAL_CHAPTERS, report.chapterCount)
        assertTrue("$code verse count (${report.verseCount}) < $expectedMinVerses", report.verseCount >= expectedMinVerses)
        assertEquals("$code missing books: ${report.missingBooks}", emptyList<String>(), report.missingBooks)
        assertEquals("$code chapter mismatches: ${report.chapterMismatches}", emptyList<String>(), report.chapterMismatches)
        assertEquals("$code duplicate count", 0, report.duplicateCount)
        assertEquals("$code malformed refs: ${report.malformedReferences}", emptyList<String>(), report.malformedReferences)
        assertEquals("$code numbering gaps: ${report.numberingGaps.take(10)}", emptyList<String>(), report.numberingGaps)
        assertEquals("$code omitted-in-edition count", expectedOmittedCount, report.omittedInEditionCount)
        assertTrue("$code must pass isValidCompleteCanon: ${report.summaryLine()}", report.isValidCompleteCanon)

        // Ensure canonical cross-translation alignment keys exist (PSA 23:1, JHN 3:16, REV 22:21)
        val byUsfm = parsed.books.associateBy { it.usfmCode }
        val psa23v1 = byUsfm["PSA"]?.chapters?.firstOrNull { it.chapterNumber == 23 }?.verses?.firstOrNull { it.verseNumber == 1 }
        val jhn3v16 = byUsfm["JHN"]?.chapters?.firstOrNull { it.chapterNumber == 3 }?.verses?.firstOrNull { it.verseNumber == 16 }
        val rev22v21 = byUsfm["REV"]?.chapters?.firstOrNull { it.chapterNumber == 22 }?.verses?.firstOrNull { it.verseNumber == 21 }
        assertTrue("$code must contain non-blank Psalm 23:1", !psa23v1?.text.isNullOrBlank())
        assertTrue("$code must contain non-blank John 3:16", !jhn3v16?.text.isNullOrBlank())
        assertTrue("$code must contain non-blank Revelation 22:21", !rev22v21?.text.isNullOrBlank())

        // Verify zero stray USFM backslash markers, pilcrow symbols, or Strong's leakage in parsed text
        val badSamples = mutableListOf<String>()
        for (book in parsed.books) {
            for (ch in book.chapters) {
                for (v in ch.verses) {
                    if (v.text.contains('\\') || v.text.contains("strong=") || v.text.contains('|') || v.text.contains('¶')) {
                        badSamples.add("${book.usfmCode} ${ch.chapterNumber}:${v.verseNumber} -> ${v.text.take(60)}")
                        if (badSamples.size >= 5) break
                    }
                }
            }
        }
        assertTrue("$code has stray USFM markup or pilcrow marks: $badSamples", badSamples.isEmpty())
    }

    @Test
    fun kjv_isCompleteVerified66BookCanon() {
        verifyBundledTranslation(code = "KJV", expectedMinVerses = 31_100, expectedOmittedCount = 0)
    }

    @Test
    fun asv_isCompleteVerified66BookCanonWithHonestOmissions() {
        verifyBundledTranslation(code = "ASV", expectedMinVerses = 31_100, expectedOmittedCount = 16)
    }

    @Test
    fun web_isCompleteVerified66BookCanonWithHonestOmissions() {
        verifyBundledTranslation(code = "WEB", expectedMinVerses = 31_100, expectedOmittedCount = 5)
    }

    @Test
    fun shona_biblicaOpenBible_isCompleteVerified66BookCanon() {
        verifyBundledTranslation(code = "SNA", expectedMinVerses = 31_100, expectedOmittedCount = 0)
    }

    @Test
    fun ndebele_biblicaOpenBible_isCompleteVerified66BookCanon() {
        verifyBundledTranslation(code = "NDE", expectedMinVerses = 31_100, expectedOmittedCount = 0)
    }

    @Test
    fun catalog_preservesCcBySa40AttributionForShonaAndNdebele() {
        val sna = CanonicalBibleCatalog.translations.first { it.code == "SNA" }
        val nde = CanonicalBibleCatalog.translations.first { it.code == "NDE" }

        assertEquals("CC BY-SA 4.0", sna.licenseName)
        assertTrue(sna.attributionText.contains("Biblica", ignoreCase = true))
        assertTrue(sna.attributionText.contains("CC BY-SA 4.0", ignoreCase = true))
        assertTrue(sna.licenseUrl.contains("creativecommons.org/licenses/by-sa/4.0"))

        assertEquals("CC BY-SA 4.0", nde.licenseName)
        assertTrue(nde.attributionText.contains("Biblica", ignoreCase = true))
        assertTrue(nde.attributionText.contains("CC BY-SA 4.0", ignoreCase = true))
        assertTrue(nde.licenseUrl.contains("creativecommons.org/licenses/by-sa/4.0"))
    }

    @Test
    fun integrityVerifier_detectsMissingBooksDuplicatesGapsAndMalformedRefs() {
        val corrupted = ParsedTranslation(
            code = "CORRUPT",
            books = listOf(
                ParsedBook(
                    usfmCode = "GEN",
                    localizedName = "Genesis",
                    order = 1,
                    testament = "OT",
                    category = "Pentateuch",
                    chapters = listOf(
                        ParsedChapter(
                            chapterNumber = 1,
                            verses = listOf(
                                ParsedVerse(1, "1", "In the beginning"),
                                ParsedVerse(1, "1", "Duplicate verse"),
                                ParsedVerse(3, "3", "Skipped verse 2"),
                                ParsedVerse(0, "0", "Malformed zero verse")
                            )
                        )
                    )
                )
            ),
            duplicateCount = 0,
            malformedLines = listOf("Bad marker line")
        )

        val report = BibleIntegrityVerifier.verify(corrupted)
        assertFalse("Corrupted translation must fail verification", report.isValidCompleteCanon)
        assertEquals(65, report.missingBooks.size)
        assertTrue(report.chapterMismatches.isNotEmpty())
        assertTrue(report.duplicateCount >= 1)
        assertTrue(report.numberingGaps.isNotEmpty())
        assertTrue(report.malformedReferences.size >= 2)
    }

    @Test
    fun crossReferencesAsset_loadsAndContainsCoreRefs() {
        val file = assetFile("bibles/cross_references.tsv.gz")
        val map = HashMap<String, String>(30_000)
        file.inputStream().use { raw ->
            GZIPInputStream(raw.buffered()).bufferedReader(Charsets.UTF_8).useLines { lines ->
                for (line in lines) {
                    val tab = line.indexOf('\t')
                    if (tab > 0) map[line.substring(0, tab)] = line.substring(tab + 1)
                }
            }
        }
        assertTrue("Expected > 25,000 cross-ref entries, found ${map.size}", map.size > 25_000)
        assertTrue("JHN.3.16 must have cross-references", !map["JHN.3.16"].isNullOrBlank())
        assertTrue("PSA.23.1 must have cross-references", !map["PSA.23.1"].isNullOrBlank())
    }

    @Test
    fun kjv_stripsPilcrowAndPreservesParagraphStartOnJohn3v16() {
        val zip = assetFile("bibles/KJV.zip")
        val parsed = zip.inputStream().use { UsfmBibleParser.parseZipStream("KJV", it) }
        val jhn3v16 = parsed.books.first { it.usfmCode == "JHN" }
            .chapters.first { it.chapterNumber == 3 }
            .verses.first { it.verseNumber == 16 }

        assertFalse("John 3:16 must not contain literal pilcrow", jhn3v16.text.contains('¶'))
        assertTrue("John 3:16 should start cleanly with 'For God so loved'", jhn3v16.text.startsWith("For God so loved"))
        assertTrue("John 3:16 should preserve paragraph start flag from USFM pilcrow", jhn3v16.isParagraphStart)
    }
}

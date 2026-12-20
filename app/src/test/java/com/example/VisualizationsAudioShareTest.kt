package com.example

import com.example.domain.audio.ScriptureAudioService
import com.example.domain.reference.BibleDiagramsData
import com.example.domain.share.ScriptureShareHelper
import com.example.domain.share.ShareCardAspectRatio
import com.example.domain.share.ShareCardStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualizationsAudioShareTest {

    @Test
    fun canonicalDivisions_totalExactly66Books() {
        val otCount = BibleDiagramsData.canonDivisions.filter { it.testament == "OT" }.sumOf { it.bookCount }
        val ntCount = BibleDiagramsData.canonDivisions.filter { it.testament == "NT" }.sumOf { it.bookCount }
        assertEquals("Old Testament must total 39 books", 39, otCount)
        assertEquals("New Testament must total 27 books", 27, ntCount)
        assertEquals("Complete Protestant canon must total 66 books", 66, otCount + ntCount)
    }

    @Test
    fun crossRefArcs_haveValidIndicesAndChronologicalCitations() {
        assertTrue("Expected at least 12 iconic cross-reference arcs", BibleDiagramsData.crossRefArcs.size >= 12)
        BibleDiagramsData.crossRefArcs.forEach { arc ->
            assertTrue("Source book index out of bounds for ${arc.id}", arc.fromBookIndex in 0..65)
            assertTrue("Target book index out of bounds for ${arc.id}", arc.toBookIndex in 0..65)
            assertTrue("Source must precede target for ${arc.id}", arc.fromBookIndex <= arc.toBookIndex)
            assertTrue("Explanation required for ${arc.id}", arc.explanation.isNotBlank())
        }
    }

    @Test
    fun kingdomsAndCovenantsAndTabernacle_areWellFormed() {
        assertEquals("Six redemptive covenants expected", 6, BibleDiagramsData.covenants.size)
        assertTrue("Tabernacle must include Outer Court, Holy Place, and Most Holy Place",
            BibleDiagramsData.sanctuaryStations.map { it.zone }.toSet().size == 3
        )
        BibleDiagramsData.kingdomSpans.forEach { span ->
            assertTrue("Start year BCE must be >= end year BCE for ${span.id}", span.startYearBce >= span.endYearBce)
        }
        BibleDiagramsData.ntWritings.forEach { pt ->
            assertTrue("NT date range invalid for ${pt.id}", pt.yearCeStart in 40..100 && pt.yearCeEnd >= pt.yearCeStart)
        }
    }

    @Test
    fun audioEbookHelpers_clampAndFormatNaturally() {
        assertEquals(0.6f, ScriptureAudioService.clampSpeechRate(0.2f), 0.001f)
        assertEquals(1.8f, ScriptureAudioService.clampSpeechRate(3.0f), 0.001f)
        assertEquals(0.7f, ScriptureAudioService.clampPitch(0.1f), 0.001f)
        assertEquals(1.35f, ScriptureAudioService.clampPitch(2.0f), 0.001f)

        val introText = ScriptureAudioService.formatEbookPassageText(
            bookName = "Psalms",
            chapterNumber = 23,
            text = "The Lord  is my shepherd ; I shall not want .",
            includeChapterIntro = true
        )
        assertEquals("Psalms, chapter 23. The Lord is my shepherd; I shall not want.", introText)

        val contText = ScriptureAudioService.formatEbookPassageText(
            bookName = "Psalms",
            chapterNumber = 23,
            text = "He maketh me to lie down in green pastures .",
            includeChapterIntro = false
        )
        assertEquals("He maketh me to lie down in green pastures.", contText)
        assertTrue("Speed presets should include Normal 1.0x", ScriptureAudioService.SPEED_PRESETS.any { it.rate == 1.0f })
    }

    @Test
    fun shareCardOptions_exposeMultipleStylesAndAspectRatios() {
        assertTrue("Expected at least 6 refined card styles", ShareCardStyle.entries.size >= 6)
        assertEquals("Expected Post 4:5, Square 1:1, and Story 9:16", 3, ShareCardAspectRatio.entries.size)
        ShareCardAspectRatio.entries.forEach { ratio ->
            assertTrue(ratio.widthPx >= 1080)
            assertTrue(ratio.heightPx >= 1080)
        }
        val clean = ScriptureShareHelper.formatCleanQuote("“Be still, and know.”", "Psalm 46:10", "KJV")
        assertTrue(clean.contains("Psalm 46:10 (KJV)"))
        val summary = ScriptureShareHelper.formatStudySummary("Be still, and know.", "Psalm 46:10", "kjv")
        assertTrue(summary.contains("SCRIPTURE REFLECTION"))
        assertTrue(summary.contains("ORIA Bible"))
    }
}

package com.example

import com.example.data.local.BibleLessonEntity
import com.example.data.local.SermonEntity
import com.example.domain.audio.VoiceNavCommand
import com.example.domain.audio.VoiceNavigationParser
import com.example.domain.intelligence.KnowledgeNodeKind
import com.example.domain.intelligence.ScriptureIntelligenceEngine
import com.example.domain.memory.MemoryPracticeMode
import com.example.domain.memory.ScriptureMemoryEngine
import com.example.domain.reference.BookIntroductionsData
import com.example.domain.reference.WordStudiesAndJourneysData
import com.example.ui.ai.lessonToSlides
import com.example.ui.ai.sermonToSlides
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2IntelligenceTest {

    @Test
    fun bookIntroductions_coversComplete66BookCanonWithCitations() {
        val all = BookIntroductionsData.all
        assertEquals(66, all.size)
        assertEquals(39, all.count { it.testament == "OT" })
        assertEquals(27, all.count { it.testament == "NT" })
        assertEquals(66, all.map { it.usfmCode }.distinct().size)
        assertTrue(all.all { it.coreTheme.isNotBlank() && it.authorshipTradition.isNotBlank() && it.keyCitations.isNotEmpty() })
        assertTrue("Expected disputed/approx dates to be honestly flagged", all.any { it.isDateDisputed })
    }

    @Test
    fun wordStudiesAndJourneys_preserveUncertaintyNotesAndCitations() {
        val words = WordStudiesAndJourneysData.wordStudies
        assertTrue(words.size >= 10)
        assertTrue(words.all { it.citations.isNotEmpty() && it.summary.isNotBlank() })

        val journeys = WordStudiesAndJourneysData.journeys
        assertTrue(journeys.size >= 4)
        assertTrue(journeys.all { it.uncertaintyNote.isNotBlank() && it.stops.isNotEmpty() })
        assertTrue(journeys.flatMap { it.stops }.all { it.approxLocationNote.isNotBlank() })
    }

    @Test
    fun scriptureIntelligenceEngine_linksBooksPeopleAndThemesOffline() {
        val totalNodes = ScriptureIntelligenceEngine.allNodes
        assertTrue(totalNodes.size > 100)

        val davidHits = ScriptureIntelligenceEngine.search("David")
        assertTrue(davidHits.isNotEmpty())
        val davidNode = davidHits.first().node
        val relatedToDavid = ScriptureIntelligenceEngine.findRelated(davidNode, limit = 10)
        assertTrue("Expected related nodes linked to David via shared books/citations", relatedToDavid.isNotEmpty())

        val johnLinks = ScriptureIntelligenceEngine.findForBook("JHN", limit = 20)
        assertTrue(johnLinks.any { it.kind == KnowledgeNodeKind.WORD || it.kind == KnowledgeNodeKind.MIRACLE || it.kind == KnowledgeNodeKind.THEME })
    }

    @Test
    fun voiceNavigationParser_parsesSpokenCommandsAccurately() {
        val john = VoiceNavigationParser.parse("Go to John 3 verse 16")
        assertTrue(john is VoiceNavCommand.OpenPassage)
        john as VoiceNavCommand.OpenPassage
        assertEquals("JHN", john.usfmCode)
        assertEquals(3, john.chapter)
        assertEquals(16, john.verse)

        val psalm = VoiceNavigationParser.parse("Open Psalm 23")
        assertTrue(psalm is VoiceNavCommand.OpenPassage)
        psalm as VoiceNavCommand.OpenPassage
        assertEquals("PSA", psalm.usfmCode)
        assertEquals(23, psalm.chapter)

        val search = VoiceNavigationParser.parse("Search grace")
        assertTrue(search is VoiceNavCommand.SearchScripture)
        assertEquals("grace", (search as VoiceNavCommand.SearchScripture).query)

        assertEquals(VoiceNavCommand.ReadAloud, VoiceNavigationParser.parse("Read aloud"))
        assertEquals(VoiceNavCommand.StopAudio, VoiceNavigationParser.parse("Stop reading"))
        assertEquals(VoiceNavCommand.OpenMemory, VoiceNavigationParser.parse("Open memorize flashcards"))
        assertEquals(VoiceNavCommand.OpenWorldExplorer, VoiceNavigationParser.parse("Show journeys timeline"))
        assertTrue(VoiceNavigationParser.parse("banana pancake") is VoiceNavCommand.Unrecognized)
    }

    @Test
    fun memoryScramble_preservesExactWordsAndScoresPerfectRecall() {
        assertTrue(MemoryPracticeMode.entries.contains(MemoryPracticeMode.WORD_SCRAMBLE))
        val verse = "For God so loved the world that he gave his only begotten Son."
        val expectedTokens = verse.split(Regex("\\s+"))
        val scrambled = ScriptureMemoryEngine.buildScrambledTokens(verse, seed = 7L)

        assertEquals(expectedTokens.size, scrambled.size)
        assertEquals(expectedTokens.sorted(), scrambled.sorted())
        assertNotEquals(expectedTokens, scrambled)
        assertEquals(1f, ScriptureMemoryEngine.calculateRecallAccuracy(verse, verse), 0.001f)
    }

    @Test
    fun presentationSlides_buildOrderedDeckForSermonAndLesson() {
        val sermon = SermonEntity(
            id = 1L,
            title = "Hope in Trial",
            mainReference = "Romans 8:28",
            mainScriptureText = "And we know that all things work together for good.",
            mainTranslationCode = "KJV",
            audience = "Congregation",
            languageCode = "en",
            introduction = "Life brings unexpected storms.",
            historicalContext = "Written to believers in Rome.",
            mainPointsText = "1. Trust God's providence",
            supportingScripturesText = "Genesis 50:20",
            illustrationsText = "Tapestry metaphor.",
            practicalApplicationsText = "Pray daily for peace.",
            conclusion = "Hold fast to hope.",
            discussionQuestionsText = "Where have you seen grace?",
            prayerPointsText = "Pray for perseverance."
        )
        val sermonSlides = sermonToSlides(sermon)
        assertTrue(sermonSlides.size >= 10)
        assertTrue(sermonSlides.any { it.isScriptureQuote && it.body.contains("all things work together") })

        val lesson = BibleLessonEntity(
            id = 1L,
            lessonType = "SMALL_GROUP",
            title = "Walking in Wisdom",
            audienceAge = "Adults",
            passageReference = "Proverbs 3:5-6",
            scriptureText = "Trust in the Lord with all thine heart.",
            translationCode = "KJV",
            languageCode = "en",
            objective = "Learn to surrender daily plans.",
            introduction = "Opening icebreaker.",
            teachingPointsText = "Trust precedes clarity.",
            activitiesText = "Pair reflection.",
            discussionQuestionsText = "What competes for your trust?",
            application = "Pause before major choices.",
            closingPrayer = "Lord, direct our paths."
        )
        val lessonSlides = lessonToSlides(lesson)
        assertTrue(lessonSlides.size >= 8)
        assertEquals("Walking in Wisdom", lessonSlides.first().heading)
    }
}

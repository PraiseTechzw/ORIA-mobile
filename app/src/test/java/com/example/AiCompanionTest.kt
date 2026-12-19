package com.example

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AiConversationEntity
import com.example.data.local.AiMessageEntity
import com.example.data.local.BibleLessonEntity
import com.example.data.local.OriaDatabase
import com.example.data.local.PrayerEntryEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SermonEntity
import com.example.domain.ai.AiChatTurn
import com.example.domain.ai.AiContextPassage
import com.example.domain.ai.AiJsonParsers
import com.example.domain.ai.AiLanguage
import com.example.domain.ai.AiRateLimiter
import com.example.domain.ai.AiStudyMode
import com.example.domain.ai.BibleLessonDraft
import com.example.domain.ai.BibleQuizDraft
import com.example.domain.ai.ContextualVerseAnalysis
import com.example.domain.ai.LessonType
import com.example.domain.ai.OriaAiService
import com.example.domain.ai.PrayerDraft
import com.example.domain.ai.QuizDifficulty
import com.example.domain.ai.QuizQuestionItem
import com.example.domain.ai.QuizQuestionType
import com.example.domain.ai.QuizScope
import com.example.domain.ai.SermonDraft
import com.example.domain.ai.StudyLens
import com.example.ui.ai.AiCompanionViewModel
import com.example.ui.ai.AiResponseState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AiCompanionTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun rateLimiter_enforcesMinuteWindowAndHydrates() {
        var now = 1_000_000L
        val limiter = AiRateLimiter(maxPerMinute = 2, maxPerHour = 10, clock = { now })

        val first = limiter.checkAndRecord()
        assertTrue(first is AiRateLimiter.Decision.Allowed)
        assertEquals(1, (first as AiRateLimiter.Decision.Allowed).remainingThisMinute)

        now += 5_000L
        assertTrue(limiter.checkAndRecord() is AiRateLimiter.Decision.Allowed)

        now += 5_000L
        val blocked = limiter.checkAndRecord()
        assertTrue(blocked is AiRateLimiter.Decision.RateLimited)
        assertTrue((blocked as AiRateLimiter.Decision.RateLimited).retryAfterSeconds >= 45)

        // Persist and rehydrate into fresh limiter
        val serialized = limiter.serialize()
        val rehydrated = AiRateLimiter(maxPerMinute = 2, maxPerHour = 10, clock = { now })
        rehydrated.hydrate(serialized)
        assertTrue(rehydrated.checkAndRecord() is AiRateLimiter.Decision.RateLimited)

        // Advance past 1-minute window
        now += 61_000L
        assertTrue(rehydrated.checkAndRecord() is AiRateLimiter.Decision.Allowed)
    }

    @Test
    fun jsonParsers_preserveVerifiedShonaQuoteAndNeverSubstitute() {
        val raw = """
            {
              "simpleExplanation": "Mwari anoda nyika.",
              "historicalBackground": "Conversation with Nicodemus.",
              "culturalBackground": "First-century Judea.",
              "literaryContext": "Gospel discourse.",
              "biblicalContext": "Heart of John's Gospel.",
              "importantThemes": ["Love", "Grace", "Salvation"],
              "keyLessons": ["God initiates salvation"],
              "practicalApplication": "Receive mercy humbly.",
              "relatedScriptures": ["Romans 5:8", "1 John 4:9"],
              "reflectionQuestions": ["How does this shape my trust?"],
              "interpretiveNotes": "Christians reflect on its scope with humility."
            }
        """.trimIndent()

        val withShona = AiContextPassage(
            usfmCode = "JHN",
            bookName = "John",
            chapterNumber = 3,
            startVerse = 16,
            translationCode = "KJV",
            directText = "For God so loved the world...",
            shonaDirectText = "Nokuti Mwari akada nyika..."
        )
        val parsedSn = AiJsonParsers.parseContextualVerseAnalysis(raw, withShona, useShonaQuote = true)
        assertEquals("SNA", parsedSn.translationCode)
        assertEquals("Nokuti Mwari akada nyika...", parsedSn.scriptureQuote)
        assertEquals(3, parsedSn.importantThemes.size)
        assertEquals(2, parsedSn.relatedScriptures.size)

        // When Shona SNA is absent, MUST NOT fabricate Shona quote — keeps verified KJV text
        val withoutShona = withShona.copy(shonaDirectText = null)
        val parsedFallback = AiJsonParsers.parseContextualVerseAnalysis(raw, withoutShona, useShonaQuote = true)
        assertEquals("KJV", parsedFallback.translationCode)
        assertEquals("For God so loved the world...", parsedFallback.scriptureQuote)
    }

    @Test
    fun jsonParsers_quizParsingAndAnswerValidation() {
        val rawQuiz = """
            {
              "title": "Psalm 23 Quiz",
              "scopeLabel": "Psalm 23",
              "difficulty": "Beginner",
              "questions": [
                {
                  "type": "MULTIPLE_CHOICE",
                  "prompt": "Who is the shepherd?",
                  "options": ["The LORD", "Saul", "Cyrus", "Pilate"],
                  "correctAnswer": "The LORD",
                  "explanation": "Psalm 23:1 opens with 'The LORD is my shepherd.'",
                  "scriptureReference": "Psalm 23:1"
                },
                {
                  "type": "TRUE_FALSE",
                  "prompt": "He leads beside still waters.",
                  "options": [],
                  "correctAnswer": "True",
                  "explanation": "Stated in Psalm 23:2.",
                  "scriptureReference": "Psalm 23:2"
                },
                {
                  "type": "FILL_BLANK",
                  "prompt": "The LORD is my ____.",
                  "options": [],
                  "correctAnswer": "shepherd",
                  "explanation": "Psalm 23:1.",
                  "scriptureReference": "Psalm 23:1"
                }
              ]
            }
        """.trimIndent()
        val quiz = AiJsonParsers.parseQuizDraft(rawQuiz, "Psalm 23", "Beginner")
        assertEquals(3, quiz.questions.size)
        assertEquals(listOf("True", "False"), quiz.questions[1].options)
        assertTrue(AiJsonParsers.isQuizAnswerCorrect(quiz.questions[2], "  Shepherd! "))
        assertFalse(AiJsonParsers.isQuizAnswerCorrect(quiz.questions[2], "king"))
    }

    @Test
    fun roomPersistence_aiWorkspacesPersistAcrossReopenAndCascadeDelete() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbFile = File(context.cacheDir, "oria_ai_test.db")
        if (dbFile.exists()) dbFile.delete()

        val db1 = Room.databaseBuilder(context, OriaDatabase::class.java, dbFile.absolutePath)
            .allowMainThreadQueries()
            .build()

        val convId = db1.aiStudioDao().insertConversation(
            AiConversationEntity(title = "John 3:16 Study", mode = "VERSE_STUDY", languageCode = "en")
        )
        db1.aiStudioDao().insertMessage(
            AiMessageEntity(
                conversationId = convId,
                isUser = true,
                text = "What does this mean?",
                lens = "BALANCED",
                languageCode = "en"
            )
        )
        db1.aiStudioDao().upsertSermon(
            SermonEntity(title = "Grace Alone", mainReference = "Eph 2:8-9", introduction = "Opening")
        )
        db1.aiStudioDao().upsertLesson(
            BibleLessonEntity(
                title = "Good Shepherd",
                lessonType = LessonType.CHILDREN.name,
                audienceAge = "Ages 6-10",
                passageReference = "Psalm 23"
            )
        )
        val prayerId = db1.aiStudioDao().upsertPrayer(
            PrayerEntryEntity(
                title = "Peace Prayer",
                topic = "Forgiveness & Peace",
                prayerBody = "Lord, help me forgive.",
                isAiDrafted = true,
                isFavorite = true
            )
        )
        db1.aiStudioDao().insertQuizAttempt(
            QuizAttemptEntity(
                title = "Psalm 23",
                scopeType = "CHAPTER",
                scopeLabel = "Psalm 23",
                difficulty = "BEGINNER",
                questionType = "MIXED",
                score = 4,
                totalQuestions = 5
            )
        )
        db1.close()

        val db2 = Room.databaseBuilder(context, OriaDatabase::class.java, dbFile.absolutePath)
            .allowMainThreadQueries()
            .build()

        assertEquals(1, db2.aiStudioDao().observeConversations().first().size)
        assertEquals(1, db2.aiStudioDao().getMessages(convId).size)
        assertEquals(1, db2.aiStudioDao().observeSermons().first().size)
        assertEquals(1, db2.aiStudioDao().observeLessons().first().size)
        val prayers = db2.aiStudioDao().observePrayers().first()
        assertEquals(1, prayers.size)
        assertTrue(prayers.first().isFavorite)
        assertEquals(prayerId, prayers.first().id)
        assertEquals(4, db2.aiStudioDao().observeQuizAttempts().first().first().score)

        // Verify CASCADE delete of AI conversation removes its messages
        db2.aiStudioDao().deleteAllConversations()
        assertEquals(0, db2.aiStudioDao().observeConversations().first().size)
        assertEquals(0, db2.aiStudioDao().countMessages())

        db2.close()
        dbFile.delete()
    }

    @Test
    fun viewModel_surfacesErrorsAndAllowsDeletingHistory() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, OriaDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()

        var shouldFail = false
        val fakeService = object : OriaAiService {
            override suspend fun streamStudyResponse(
                history: List<AiChatTurn>,
                userPrompt: String,
                lens: StudyLens,
                language: AiLanguage,
                contextPassage: AiContextPassage?,
                onChunk: (String) -> Unit
            ): String {
                if (shouldFail) throw IllegalStateException("Network offline")
                onChunk("Grounded answer")
                return "Grounded answer"
            }

            override suspend fun generateContextualVerseAnalysis(
                passage: AiContextPassage,
                language: AiLanguage
            ): ContextualVerseAnalysis = error("unused")

            override suspend fun streamStudyMode(
                mode: AiStudyMode,
                targetLabel: String,
                primaryScriptureText: String,
                primaryTranslationCode: String,
                comparisonScriptureText: String?,
                comparisonTranslationCode: String?,
                language: AiLanguage,
                onChunk: (String) -> Unit
            ): String = error("unused")

            override suspend fun generateSermon(
                topicOrRef: String,
                scriptureText: String,
                translationCode: String,
                audience: String,
                language: AiLanguage
            ): SermonDraft = error("unused")

            override suspend fun generateLesson(
                lessonType: LessonType,
                audienceAge: String,
                topicOrRef: String,
                scriptureText: String,
                translationCode: String,
                language: AiLanguage
            ): BibleLessonDraft = error("unused")

            override suspend fun generatePrayer(
                topic: String,
                scriptureRef: String,
                scriptureText: String,
                translationCode: String,
                personalNote: String,
                language: AiLanguage
            ): PrayerDraft = error("unused")

            override suspend fun generateQuiz(
                scope: QuizScope,
                scopeLabel: String,
                difficulty: QuizDifficulty,
                questionType: QuizQuestionType,
                questionCount: Int,
                groundedScriptureText: String,
                translationCode: String,
                language: AiLanguage
            ): BibleQuizDraft = BibleQuizDraft("T", scopeLabel, difficulty.label, emptyList())
        }

        val vm = AiCompanionViewModel(
            aiStudioDao = db.aiStudioDao(),
            bibleDao = db.bibleDao(),
            studyDao = db.studyDao(),
            historyAndPlanDao = db.historyAndPlanDao(),
            aiService = fakeService
        )
        advanceUntilIdle()

        vm.sendPrompt("What does the Bible say about forgiveness?")
        repeat(40) {
            advanceUntilIdle()
            if (vm.uiState.value.messages.size >= 2) return@repeat
            Thread.sleep(25)
        }
        assertNotNull(vm.uiState.value.activeConversationId)
        assertEquals(2, vm.uiState.value.messages.size)
        assertEquals("Grounded answer", vm.uiState.value.messages.last().text)

        shouldFail = true
        vm.sendPrompt("Follow up while offline")
        repeat(40) {
            advanceUntilIdle()
            if (vm.uiState.value.responseState is AiResponseState.Error) return@repeat
            Thread.sleep(25)
        }
        assertTrue(vm.uiState.value.responseState is AiResponseState.Error)
        assertEquals("Network offline", (vm.uiState.value.responseState as AiResponseState.Error).message)

        vm.deleteAllConversations()
        repeat(40) {
            advanceUntilIdle()
            if (vm.uiState.value.conversations.isEmpty() && vm.uiState.value.messages.isEmpty()) return@repeat
            Thread.sleep(25)
        }
        assertEquals(0, vm.uiState.value.conversations.size)
        assertEquals(0, vm.uiState.value.messages.size)

        db.close()
    }
}

package com.example.domain.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "OriaAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class StudyLens(val label: String, val instruction: String) {
    BALANCED(
        label = "Balanced",
        instruction = "Offer a clear, balanced overview combining Scripture context, core meaning, and thoughtful reflection."
    ),
    EXEGESIS(
        label = "Exegesis",
        instruction = "Focus on close textual analysis, literary structure, key original-language terms (Hebrew/Greek transliterated), and faithful cross-references."
    ),
    HISTORICAL(
        label = "Historical",
        instruction = "Illuminate the ancient Near Eastern or Greco-Roman cultural, geographic, and historical background of the passage."
    ),
    DEVOTIONAL(
        label = "Devotional",
        instruction = "Speak with serene warmth, guiding the reader toward meditation, honest self-reflection, and a brief closing prayer."
    ),
    APPLICATION(
        label = "Application",
        instruction = "Connect the passage thoughtfully to everyday faithfulness, leadership, relationships, and practical spiritual growth."
    )
}

data class AiChatTurn(
    val isUser: Boolean,
    val text: String
)

interface OriaAiService {
    suspend fun streamStudyResponse(
        history: List<AiChatTurn>,
        userPrompt: String,
        lens: StudyLens,
        language: AiLanguage = AiLanguage.ENGLISH,
        contextPassage: AiContextPassage? = null,
        onChunk: (String) -> Unit
    ): String

    suspend fun generateContextualVerseAnalysis(
        passage: AiContextPassage,
        language: AiLanguage
    ): ContextualVerseAnalysis

    suspend fun streamStudyMode(
        mode: AiStudyMode,
        targetLabel: String,
        primaryScriptureText: String,
        primaryTranslationCode: String,
        comparisonScriptureText: String?,
        comparisonTranslationCode: String?,
        language: AiLanguage,
        onChunk: (String) -> Unit
    ): String

    suspend fun generateSermon(
        topicOrRef: String,
        scriptureText: String,
        translationCode: String,
        audience: String,
        language: AiLanguage
    ): SermonDraft

    suspend fun generateLesson(
        lessonType: LessonType,
        audienceAge: String,
        topicOrRef: String,
        scriptureText: String,
        translationCode: String,
        language: AiLanguage
    ): BibleLessonDraft

    suspend fun generatePrayer(
        topic: String,
        scriptureRef: String,
        scriptureText: String,
        translationCode: String,
        personalNote: String,
        language: AiLanguage
    ): PrayerDraft

    suspend fun generateQuiz(
        scope: QuizScope,
        scopeLabel: String,
        difficulty: QuizDifficulty,
        questionType: QuizQuestionType,
        questionCount: Int,
        groundedScriptureText: String,
        translationCode: String,
        language: AiLanguage
    ): BibleQuizDraft
}

/**
 * Production Firebase AI Logic service powered by Gemini through App Check attestation.
 * Never requires or embeds API keys in the Android client.
 * Primary: gemini-4-hydrogen (ThinkingLevel.LOW, 25s timeout)
 * Fallback: gemini-3.5-flash-lite (ThinkingLevel.MINIMAL, 35s timeout) on transient failures only.
 */
class FirebaseOriaAiService : OriaAiService {

    private fun reliabilitySystemInstruction() = content {
        text(
            """
            You are the ORIA AI Bible Study Companion, a calm, scholarly, and reverent assistant for beginners, pastors, Bible teachers, students, and scholars.

            THEOLOGICAL RELIABILITY & GROUNDING RULES (STRICT):
            1. Ground every biblical claim in Scripture and cite exact book, chapter, and verse references (e.g., John 3:16, Psalm 23:1-3).
            2. NEVER invent, fabricate, or paraphrase a quote while presenting it as a direct Scripture quotation.
            3. STRICT SHONA RULE: Never fabricate Shona Bible quotations. Only quote Shona Scripture verbatim if the verified licensed Shona translation text (SNA) is supplied in the prompt. If SNA text is NOT supplied, explain faithfully in natural ChiShona and cite the reference without inventing a verbatim Shona quote.
            4. Clearly distinguish direct biblical quotations from AI-generated explanations, commentary, and interpretation.
            5. Acknowledge denominational or interpretive differences respectfully whenever faithful Christians hold varying views.
            6. Do not present uncertain historical or authorship theories as settled fact; use measured language ("historically associated with", "scholars debate").
            7. Never claim that AI-generated explanations or prayers are divinely inspired or authoritative revelation.
            8. Encourage readers to read the surrounding passage directly in their Bible.
            9. Avoid emojis and excessive markdown clutter; keep headings and paragraphs clean and restful for mobile reading.
            """.trimIndent()
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = reliabilitySystemInstruction()
        )

    private fun createJsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = reliabilitySystemInstruction()
        )

    // Lazy chat/text models
    private val primaryChatModel by lazy { createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChatModel by lazy { createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // Structured JSON Schemas (Schema.obj per Kotlin Firebase AI SDK)
    private val verseAnalysisSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "simpleExplanation" to Schema.string("Plain, clear explanation of the verse grounded in its wording"),
                "historicalBackground" to Schema.string("Historical setting; distinguish established context from scholarly debate"),
                "culturalBackground" to Schema.string("Ancient Near Eastern or Greco-Roman customs relevant to the passage"),
                "literaryContext" to Schema.string("Genre, structure, and flow of the immediate paragraph/chapter"),
                "biblicalContext" to Schema.string("How this verse connects to the book and wider Old/New Testament story"),
                "importantThemes" to Schema.array(Schema.string(), "3 to 5 concise biblical themes"),
                "keyLessons" to Schema.array(Schema.string(), "3 to 4 faithful takeaways"),
                "practicalApplication" to Schema.string("Thoughtful everyday application without moralizing"),
                "relatedScriptures" to Schema.array(Schema.string(), "4 to 6 real Bible references like 'Romans 8:28'"),
                "reflectionQuestions" to Schema.array(Schema.string(), "3 to 4 thoughtful reflection questions"),
                "interpretiveNotes" to Schema.string("Brief note acknowledging interpretive differences or scholarly nuance")
            )
        )
    }

    private val sermonSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Compelling sermon title"),
                "mainReference" to Schema.string("Primary Bible reference"),
                "introduction" to Schema.string("Opening hook and bridge into the passage"),
                "mainPoints" to Schema.array(Schema.string(), "3 to 4 clear sermon points with brief exposition"),
                "supportingScriptures" to Schema.array(Schema.string(), "4 to 6 supporting Scripture references with brief link"),
                "historicalContext" to Schema.string("Measured historical/cultural background for the sermon"),
                "illustrations" to Schema.array(Schema.string(), "2 to 3 relatable sermon illustrations"),
                "practicalApplications" to Schema.array(Schema.string(), "3 concrete applications for listeners"),
                "conclusion" to Schema.string("Memorable summary and call to examine the text"),
                "discussionQuestions" to Schema.array(Schema.string(), "3 to 5 small-group follow-up questions"),
                "prayerPoints" to Schema.array(Schema.string(), "3 to 4 closing prayer points")
            )
        )
    }

    private val lessonSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Lesson title suited to audience"),
                "objective" to Schema.string("Clear single-sentence learning objective"),
                "introduction" to Schema.string("Engaging opening activity or question"),
                "teachingPoints" to Schema.array(Schema.string(), "3 to 5 age-appropriate teaching points"),
                "activities" to Schema.array(Schema.string(), "2 to 3 interactive activities or object lessons"),
                "discussionQuestions" to Schema.array(Schema.string(), "3 to 5 age-appropriate discussion questions"),
                "application" to Schema.string("Practical weekly challenge or habit"),
                "closingPrayer" to Schema.string("Short humble closing prayer prompt (not claimed as inspired)"),
                "supportingReferences" to Schema.array(Schema.string(), "3 to 5 verified Bible references")
            )
        )
    }

    private val prayerSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Short humble title for the prayer"),
                "scriptureReference" to Schema.string("Primary guiding Bible reference"),
                "prayerBody" to Schema.string("Warm, reverent drafted prayer rooted in the Scripture theme"),
                "reflectionNote" to Schema.string("Brief note encouraging personal prayer and honesty before God")
            )
        )
    }

    private val quizSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Quiz title"),
                "scopeLabel" to Schema.string("Passage, book, character, or topic covered"),
                "difficulty" to Schema.string("Difficulty level label"),
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "type" to Schema.enumeration(
                                listOf("MULTIPLE_CHOICE", "TRUE_FALSE", "FILL_BLANK"),
                                "Question format"
                            ),
                            "prompt" to Schema.string("Clear question grounded in the actual biblical text"),
                            "options" to Schema.array(
                                Schema.string(),
                                "4 options for MULTIPLE_CHOICE, ['True','False'] for TRUE_FALSE, or empty list for FILL_BLANK"
                            ),
                            "correctAnswer" to Schema.string("Exact correct option text or short fill-in word/phrase"),
                            "explanation" to Schema.string("Brief explanation citing the exact biblical basis"),
                            "scriptureReference" to Schema.string("Exact reference e.g. 'John 3:16'")
                        )
                    ),
                    description = "Quiz questions grounded in the supplied Bible text"
                )
            )
        )
    }

    private val primaryAnalysisModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, verseAnalysisSchema, 6144) }
    private val fallbackAnalysisModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, verseAnalysisSchema, 6144) }

    private val primarySermonModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, sermonSchema, 6144) }
    private val fallbackSermonModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sermonSchema, 6144) }

    private val primaryLessonModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, lessonSchema, 6144) }
    private val fallbackLessonModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, lessonSchema, 6144) }

    private val primaryPrayerModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, prayerSchema, 4096) }
    private val fallbackPrayerModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, prayerSchema, 4096) }

    private val primaryQuizModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, quizSchema, 8192) }
    private val fallbackQuizModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, quizSchema, 8192) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryChatModel,
        fallback: GenerativeModel = fallbackChatModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): String {
        val json = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
        if (json.isBlank()) {
            throw IllegalStateException("The study companion returned an empty response. Please try again.")
        }
        return json
    }

    override suspend fun streamStudyResponse(
        history: List<AiChatTurn>,
        userPrompt: String,
        lens: StudyLens,
        language: AiLanguage,
        contextPassage: AiContextPassage?,
        onChunk: (String) -> Unit
    ): String {
        val firebaseHistory: List<Content> = history.map { turn ->
            content(role = if (turn.isUser) "user" else "model") {
                text(turn.text)
            }
        }
        val promptBuilder = StringBuilder()
        promptBuilder.appendLine("Response Language: ${language.promptName}")
        promptBuilder.appendLine("Study Lens: ${lens.label} — ${lens.instruction}")
        if (contextPassage != null) {
            promptBuilder.appendLine()
            promptBuilder.appendLine("VERIFIED PASSAGE FROM INSTALLED BIBLE (${contextPassage.translationCode}):")
            promptBuilder.appendLine("${contextPassage.referenceLabel}: \"${contextPassage.directText}\"")
            if (!contextPassage.shonaDirectText.isNullOrBlank()) {
                promptBuilder.appendLine("VERIFIED SHONA TRANSLATION (SNA, CC BY-SA 4.0): \"${contextPassage.shonaDirectText}\"")
            } else if (language == AiLanguage.SHONA) {
                promptBuilder.appendLine("NOTE: The licensed Shona translation (SNA) is NOT supplied here. Explain naturally in ChiShona, cite references, and DO NOT fabricate verbatim Shona Scripture quotes.")
            }
        } else if (language == AiLanguage.SHONA) {
            promptBuilder.appendLine("NOTE: Do not fabricate verbatim Shona Bible quotes. Explain naturally in ChiShona and cite Scripture references.")
        }
        promptBuilder.appendLine()
        promptBuilder.appendLine("Reader Question: $userPrompt")
        promptBuilder.appendLine("Remember: clearly label any direct Scripture quote separately from your AI explanation.")

        return runWithFallback { model ->
            val chat = model.startChat(history = firebaseHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(promptBuilder.toString()).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    override suspend fun generateContextualVerseAnalysis(
        passage: AiContextPassage,
        language: AiLanguage
    ): ContextualVerseAnalysis {
        val hasShona = !passage.shonaDirectText.isNullOrBlank()
        val prompt = buildString {
            appendLine("Provide a thorough 10-part contextual analysis of ${passage.referenceLabel}.")
            appendLine("Respond in ${language.promptName}.")
            appendLine("Verified Scripture Text (${passage.translationCode}): \"${passage.directText}\"")
            if (hasShona) {
                appendLine("Verified Licensed Shona Text (SNA): \"${passage.shonaDirectText}\"")
            } else if (language == AiLanguage.SHONA) {
                appendLine("Do NOT fabricate a verbatim Shona quote; write explanations in natural ChiShona and cite references.")
            }
            appendLine("Keep every field grounded, measured, and clear about interpretive differences.")
        }
        val rawJson = streamJson(primaryAnalysisModel, fallbackAnalysisModel, prompt)
        return AiJsonParsers.parseContextualVerseAnalysis(
            rawJson = rawJson,
            passage = passage,
            useShonaQuote = language == AiLanguage.SHONA && hasShona
        )
    }

    override suspend fun streamStudyMode(
        mode: AiStudyMode,
        targetLabel: String,
        primaryScriptureText: String,
        primaryTranslationCode: String,
        comparisonScriptureText: String?,
        comparisonTranslationCode: String?,
        language: AiLanguage,
        onChunk: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine("Conduct a dedicated ${mode.label} on: $targetLabel.")
            appendLine("Response Language: ${language.promptName}.")
            when (mode) {
                AiStudyMode.VERSE_STUDY -> appendLine("Include Simple Explanation, Historical & Cultural Background, Literary & Biblical Context, Themes, Lessons, Application, Related Scriptures, and Reflection Questions.")
                AiStudyMode.CHAPTER_STUDY -> appendLine("Include Chapter Overview, Structural Outline, Historical Setting, Key Themes, Key Verses, Practical Application, and Questions for Reflection.")
                AiStudyMode.BOOK_STUDY -> appendLine("Include Purpose & Themes, Outline/Structure, Authorship Traditions (note scholarly uncertainty honestly), Historical Setting, Key Passages, and Christological/Canonical Connections.")
                AiStudyMode.CHARACTER_STUDY -> appendLine("Include Biblical Overview, Key Events & References, Strengths & Failures, Key Relationships, and Lasting Spiritual Lessons.")
                AiStudyMode.TOPIC_STUDY -> appendLine("Include Core Biblical Definition, Old Testament Foundations, New Testament Fulfillment & Teaching, Key References, Denominational Nuances where relevant, and Everyday Practice.")
                AiStudyMode.COMPARATIVE_STUDY -> appendLine("Compare the wording, emphasis, historical/literary angles, and translation choices objectively. Highlight both shared truths and notable nuances.")
            }
            if (primaryScriptureText.isNotBlank()) {
                appendLine()
                appendLine("VERIFIED PASSAGE ($primaryTranslationCode):")
                appendLine(primaryScriptureText.take(4500))
            }
            if (!comparisonScriptureText.isNullOrBlank() && !comparisonTranslationCode.isNullOrBlank()) {
                appendLine()
                appendLine("COMPARISON PASSAGE ($comparisonTranslationCode):")
                appendLine(comparisonScriptureText.take(4500))
            }
            if (language == AiLanguage.SHONA && !primaryTranslationCode.equals("SNA", ignoreCase = true) && !comparisonTranslationCode.equals("SNA", ignoreCase = true)) {
                appendLine("Do not invent verbatim Shona Scripture quotes; explain in natural ChiShona and cite references.")
            }
            appendLine("Structure with clean ## headings and short readable paragraphs. Distinguish direct quotes from AI commentary.")
        }

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    override suspend fun generateSermon(
        topicOrRef: String,
        scriptureText: String,
        translationCode: String,
        audience: String,
        language: AiLanguage
    ): SermonDraft {
        val prompt = buildString {
            appendLine("Create a well-structured, pastor-ready sermon preparation outline for: $topicOrRef")
            appendLine("Target audience: $audience")
            appendLine("Response Language: ${language.promptName}.")
            if (scriptureText.isNotBlank()) {
                appendLine("VERIFIED SCRIPTURE ($translationCode):")
                appendLine(scriptureText.take(3500))
            }
            appendLine("Ensure supporting Scriptures cite accurate book/chapter/verse references and clearly note any interpretive nuances.")
        }
        val rawJson = streamJson(primarySermonModel, fallbackSermonModel, prompt)
        return AiJsonParsers.parseSermonDraft(rawJson, topicOrRef)
    }

    override suspend fun generateLesson(
        lessonType: LessonType,
        audienceAge: String,
        topicOrRef: String,
        scriptureText: String,
        translationCode: String,
        language: AiLanguage
    ): BibleLessonDraft {
        val prompt = buildString {
            appendLine("Create a ${lessonType.label} tailored for audience/age: $audienceAge.")
            appendLine("Topic or Scripture passage: $topicOrRef")
            appendLine("Response Language: ${language.promptName}.")
            if (scriptureText.isNotBlank()) {
                appendLine("VERIFIED SCRIPTURE ($translationCode):")
                appendLine(scriptureText.take(3500))
            }
            appendLine("Make activities practical, respectful, and directly tied to the passage.")
        }
        val rawJson = streamJson(primaryLessonModel, fallbackLessonModel, prompt)
        return AiJsonParsers.parseLessonDraft(rawJson, "${lessonType.label}: $topicOrRef")
    }

    override suspend fun generatePrayer(
        topic: String,
        scriptureRef: String,
        scriptureText: String,
        translationCode: String,
        personalNote: String,
        language: AiLanguage
    ): PrayerDraft {
        val prompt = buildString {
            appendLine("Draft a humble, Scripture-guided personal prayer.")
            appendLine("Topic: $topic")
            appendLine("Response Language: ${language.promptName}.")
            if (scriptureRef.isNotBlank()) appendLine("Guiding Scripture Reference: $scriptureRef")
            if (scriptureText.isNotBlank()) appendLine("VERIFIED SCRIPTURE ($translationCode): \"$scriptureText\"")
            if (personalNote.isNotBlank()) appendLine("Personal prayer concern from the reader: $personalNote")
            appendLine("Do NOT claim the drafted prayer is divinely inspired or prophetic. Keep it reverent and adaptable for personal journaling.")
        }
        val rawJson = streamJson(primaryPrayerModel, fallbackPrayerModel, prompt)
        return AiJsonParsers.parsePrayerDraft(rawJson, topic, scriptureRef)
    }

    override suspend fun generateQuiz(
        scope: QuizScope,
        scopeLabel: String,
        difficulty: QuizDifficulty,
        questionType: QuizQuestionType,
        questionCount: Int,
        groundedScriptureText: String,
        translationCode: String,
        language: AiLanguage
    ): BibleQuizDraft {
        val count = questionCount.coerceIn(3, 10)
        val prompt = buildString {
            appendLine("Generate a Scripture-grounded Bible quiz with exactly $count questions.")
            appendLine("Scope: ${scope.label} — $scopeLabel")
            appendLine("Difficulty: ${difficulty.label}")
            appendLine("Question Type constraint: ${questionType.name} (${questionType.label})")
            appendLine("Response Language: ${language.promptName}.")
            if (groundedScriptureText.isNotBlank()) {
                appendLine()
                appendLine("VERIFIED BIBLE TEXT ($translationCode) — BASE QUESTIONS ON THIS ACTUAL TEXT:")
                appendLine(groundedScriptureText.take(6000))
            } else {
                appendLine("Ground every question strictly in canonical Protestant Bible text and cite exact book/chapter/verse references.")
            }
            appendLine("For MULTIPLE_CHOICE provide exactly 4 distinct options and set correctAnswer equal to one option verbatim.")
            appendLine("For TRUE_FALSE provide options ['True', 'False'] (or translated equivalents) and set correctAnswer matching one verbatim.")
            appendLine("For FILL_BLANK leave options empty and keep correctAnswer a concise 1–3 word answer drawn directly from the verse.")
        }
        val rawJson = streamJson(primaryQuizModel, fallbackQuizModel, prompt)
        return AiJsonParsers.parseQuizDraft(rawJson, scopeLabel, difficulty.label)
    }
}

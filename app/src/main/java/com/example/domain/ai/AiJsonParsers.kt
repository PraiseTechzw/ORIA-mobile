package com.example.domain.ai

import org.json.JSONArray
import org.json.JSONObject

/**
 * Direct raw JSON parsers for Gemini responseSchema outputs (no regex or markdown stripping).
 * Also verifies and preserves direct Scripture quotes sourced from the local SQLite database.
 */
object AiJsonParsers {

    private fun JSONObject.stringList(key: String): List<String> {
        val arr: JSONArray = optJSONArray(key) ?: return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }

    fun parseContextualVerseAnalysis(
        rawJson: String,
        passage: AiContextPassage,
        useShonaQuote: Boolean
    ): ContextualVerseAnalysis {
        val obj = JSONObject(rawJson)
        val verifiedText = if (useShonaQuote && !passage.shonaDirectText.isNullOrBlank()) {
            passage.shonaDirectText
        } else {
            passage.directText
        }
        val verifiedCode = if (useShonaQuote && !passage.shonaDirectText.isNullOrBlank()) {
            "SNA"
        } else {
            passage.translationCode
        }
        return ContextualVerseAnalysis(
            reference = passage.referenceLabel,
            scriptureQuote = verifiedText,
            translationCode = verifiedCode,
            simpleExplanation = obj.optString("simpleExplanation").trim(),
            historicalBackground = obj.optString("historicalBackground").trim(),
            culturalBackground = obj.optString("culturalBackground").trim(),
            literaryContext = obj.optString("literaryContext").trim(),
            biblicalContext = obj.optString("biblicalContext").trim(),
            importantThemes = obj.stringList("importantThemes"),
            keyLessons = obj.stringList("keyLessons"),
            practicalApplication = obj.optString("practicalApplication").trim(),
            relatedScriptures = obj.stringList("relatedScriptures"),
            reflectionQuestions = obj.stringList("reflectionQuestions"),
            interpretiveNotes = obj.optString("interpretiveNotes").trim()
        )
    }

    fun parseSermonDraft(rawJson: String, fallbackReference: String): SermonDraft {
        val obj = JSONObject(rawJson)
        return SermonDraft(
            title = obj.optString("title").trim().ifBlank { "Study on $fallbackReference" },
            mainReference = obj.optString("mainReference").trim().ifBlank { fallbackReference },
            introduction = obj.optString("introduction").trim(),
            mainPoints = obj.stringList("mainPoints"),
            supportingScriptures = obj.stringList("supportingScriptures"),
            historicalContext = obj.optString("historicalContext").trim(),
            illustrations = obj.stringList("illustrations"),
            practicalApplications = obj.stringList("practicalApplications"),
            conclusion = obj.optString("conclusion").trim(),
            discussionQuestions = obj.stringList("discussionQuestions"),
            prayerPoints = obj.stringList("prayerPoints")
        )
    }

    fun parseLessonDraft(rawJson: String, fallbackTitle: String): BibleLessonDraft {
        val obj = JSONObject(rawJson)
        return BibleLessonDraft(
            title = obj.optString("title").trim().ifBlank { fallbackTitle },
            objective = obj.optString("objective").trim(),
            introduction = obj.optString("introduction").trim(),
            teachingPoints = obj.stringList("teachingPoints"),
            activities = obj.stringList("activities"),
            discussionQuestions = obj.stringList("discussionQuestions"),
            application = obj.optString("application").trim(),
            closingPrayer = obj.optString("closingPrayer").trim(),
            supportingReferences = obj.stringList("supportingReferences")
        )
    }

    fun parsePrayerDraft(rawJson: String, fallbackTopic: String, fallbackRef: String): PrayerDraft {
        val obj = JSONObject(rawJson)
        return PrayerDraft(
            title = obj.optString("title").trim().ifBlank { "Prayer: $fallbackTopic" },
            scriptureReference = obj.optString("scriptureReference").trim().ifBlank { fallbackRef },
            prayerBody = obj.optString("prayerBody").trim(),
            reflectionNote = obj.optString("reflectionNote").trim()
        )
    }

    fun parseQuizDraft(
        rawJson: String,
        fallbackScope: String,
        fallbackDifficulty: String
    ): BibleQuizDraft {
        val obj = JSONObject(rawJson)
        val qArr = obj.optJSONArray("questions") ?: JSONArray()
        val items = buildList(qArr.length()) {
            for (i in 0 until qArr.length()) {
                val q = qArr.optJSONObject(i) ?: continue
                val prompt = q.optString("prompt").trim()
                val correct = q.optString("correctAnswer").trim()
                if (prompt.isEmpty() || correct.isEmpty()) continue
                val rawType = q.optString("type").trim().uppercase()
                val options = q.stringList("options")
                val normalizedOptions = when {
                    rawType == "TRUE_FALSE" && options.isEmpty() -> listOf("True", "False")
                    else -> options
                }
                add(
                    QuizQuestionItem(
                        type = rawType.ifBlank { "MULTIPLE_CHOICE" },
                        prompt = prompt,
                        options = normalizedOptions,
                        correctAnswer = correct,
                        explanation = q.optString("explanation").trim(),
                        scriptureReference = q.optString("scriptureReference").trim()
                    )
                )
            }
        }
        return BibleQuizDraft(
            title = obj.optString("title").trim().ifBlank { "$fallbackScope Bible Quiz" },
            scopeLabel = obj.optString("scopeLabel").trim().ifBlank { fallbackScope },
            difficulty = obj.optString("difficulty").trim().ifBlank { fallbackDifficulty },
            questions = items
        )
    }

    fun serializeContextualAnalysis(analysis: ContextualVerseAnalysis): String {
        return JSONObject().apply {
            put("reference", analysis.reference)
            put("scriptureQuote", analysis.scriptureQuote)
            put("translationCode", analysis.translationCode)
            put("simpleExplanation", analysis.simpleExplanation)
            put("historicalBackground", analysis.historicalBackground)
            put("culturalBackground", analysis.culturalBackground)
            put("literaryContext", analysis.literaryContext)
            put("biblicalContext", analysis.biblicalContext)
            put("importantThemes", JSONArray(analysis.importantThemes))
            put("keyLessons", JSONArray(analysis.keyLessons))
            put("practicalApplication", analysis.practicalApplication)
            put("relatedScriptures", JSONArray(analysis.relatedScriptures))
            put("reflectionQuestions", JSONArray(analysis.reflectionQuestions))
            put("interpretiveNotes", analysis.interpretiveNotes)
        }.toString()
    }

    fun formatContextualAnalysisAsMarkdown(a: ContextualVerseAnalysis): String = buildString {
        appendLine("## ${a.reference} (${a.translationCode})")
        if (a.scriptureQuote.isNotBlank()) {
            appendLine("> \"${a.scriptureQuote}\"")
            appendLine()
        }
        if (a.simpleExplanation.isNotBlank()) {
            appendLine("### Simple Explanation")
            appendLine(a.simpleExplanation)
            appendLine()
        }
        if (a.historicalBackground.isNotBlank()) {
            appendLine("### Historical Background")
            appendLine(a.historicalBackground)
            appendLine()
        }
        if (a.culturalBackground.isNotBlank()) {
            appendLine("### Cultural Background")
            appendLine(a.culturalBackground)
            appendLine()
        }
        if (a.literaryContext.isNotBlank()) {
            appendLine("### Literary Context")
            appendLine(a.literaryContext)
            appendLine()
        }
        if (a.biblicalContext.isNotBlank()) {
            appendLine("### Biblical Context")
            appendLine(a.biblicalContext)
            appendLine()
        }
        if (a.importantThemes.isNotEmpty()) {
            appendLine("### Important Themes")
            a.importantThemes.forEach { appendLine("- $it") }
            appendLine()
        }
        if (a.keyLessons.isNotEmpty()) {
            appendLine("### Key Lessons")
            a.keyLessons.forEach { appendLine("- $it") }
            appendLine()
        }
        if (a.practicalApplication.isNotBlank()) {
            appendLine("### Practical Application")
            appendLine(a.practicalApplication)
            appendLine()
        }
        if (a.relatedScriptures.isNotEmpty()) {
            appendLine("### Related Scriptures")
            a.relatedScriptures.forEach { appendLine("- $it") }
            appendLine()
        }
        if (a.reflectionQuestions.isNotEmpty()) {
            appendLine("### Questions for Reflection")
            a.reflectionQuestions.forEachIndexed { idx, q -> appendLine("${idx + 1}. $q") }
            appendLine()
        }
        if (a.interpretiveNotes.isNotBlank()) {
            appendLine("_Note: ${a.interpretiveNotes}_")
        }
        appendLine()
        append("_AI-generated study notes are not Scripture. Please examine the biblical text directly._")
    }

    /**
     * Checks whether a candidate answer matches the quiz question's correct answer.
     * Supports case-insensitive trimmed matching and minor punctuation tolerance for Fill-in-the-Blanks.
     */
    fun isQuizAnswerCorrect(question: QuizQuestionItem, userAnswer: String): Boolean {
        val normUser = userAnswer.trim().lowercase().replace(Regex("[^a-z0-9\\s]"), "").replace(Regex("\\s+"), " ")
        val normCorrect = question.correctAnswer.trim().lowercase().replace(Regex("[^a-z0-9\\s]"), "").replace(Regex("\\s+"), " ")
        if (normUser.isEmpty() || normCorrect.isEmpty()) return false
        return normUser == normCorrect
    }
}

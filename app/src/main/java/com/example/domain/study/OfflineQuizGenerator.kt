package com.example.domain.study

import com.example.data.local.BibleDao
import com.example.data.local.VerseEntity
import com.example.domain.ai.BibleQuizDraft
import com.example.domain.ai.QuizDifficulty
import com.example.domain.ai.QuizQuestionItem
import com.example.domain.bible.BibleSearchEngine
import kotlin.random.Random

/**
 * 100% offline Bible quiz generator backed directly by canonical verses in the local SQLite database.
 * Guarantees accurate Scripture text and zero internet dependency when practicing offline.
 */
object OfflineQuizGenerator {

    private val stopWords = setOf(
        "the", "and", "that", "this", "with", "from", "have", "were", "they", "them",
        "their", "there", "shall", "unto", "upon", "into", "when", "then", "will",
        "your", "what", "which", "said", "also", "been", "more", "some", "such",
        "for", "but", "not", "all", "are", "his", "her", "him", "who", "you", "our"
    )

    suspend fun generateFromPassage(
        bibleDao: BibleDao,
        rawPassageRef: String,
        translationCode: String,
        difficulty: QuizDifficulty,
        questionCount: Int = 5,
        seed: Long = System.currentTimeMillis()
    ): BibleQuizDraft? {
        val parsed = BibleSearchEngine.parseReference(rawPassageRef.trim()) ?: return null
        val activeCode = if (bibleDao.getTranslation(translationCode)?.isInstalled == true) {
            translationCode
        } else {
            bibleDao.getTranslations().firstOrNull { it.isInstalled }?.code ?: return null
        }

        val chapterVerses = bibleDao.getChapterVersesByUsfm(activeCode, parsed.usfmCode, parsed.chapterNumber)
            .filter { !it.isOmittedInEdition && it.text.length >= 25 }
        if (chapterVerses.size < 2) return null

        val rng = Random(seed)
        val poolWords = extractDistinctKeywords(chapterVerses, minLen = if (difficulty == QuizDifficulty.SCHOLAR) 5 else 4)
        if (poolWords.size < 4) return null

        val selectedVerses = chapterVerses.shuffled(rng).take(questionCount.coerceIn(3, chapterVerses.size.coerceAtMost(8)))
        val questions = selectedVerses.mapIndexedNotNull { idx, verse ->
            val ref = "${verse.bookName} ${verse.chapterNumber}:${verse.verseNumber}"
            val candidates = extractDistinctKeywords(listOf(verse), minLen = 4)
            val answerWord = candidates.maxByOrNull { it.length } ?: return@mapIndexedNotNull null
            val blanked = replaceWholeWord(verse.text, answerWord, "________")

            when (idx % 3) {
                0 -> {
                    val distractors = poolWords
                        .filter { !it.equals(answerWord, ignoreCase = true) }
                        .shuffled(rng)
                        .take(3)
                    if (distractors.size < 3) return@mapIndexedNotNull null
                    val options = (distractors + answerWord).shuffled(rng)
                    QuizQuestionItem(
                        type = "MULTIPLE_CHOICE",
                        prompt = "Complete $ref ($activeCode): \"$blanked\"",
                        options = options,
                        correctAnswer = answerWord,
                        explanation = "Verified from $ref ($activeCode): \"${verse.text}\"",
                        scriptureReference = ref
                    )
                }
                1 -> {
                    val isTruth = rng.nextBoolean()
                    val statementText = if (isTruth) {
                        verse.text
                    } else {
                        val swapWord = poolWords.firstOrNull { !it.equals(answerWord, ignoreCase = true) } ?: "silence"
                        replaceWholeWord(verse.text, answerWord, swapWord)
                    }
                    QuizQuestionItem(
                        type = "TRUE_FALSE",
                        prompt = "True or False — $ref ($activeCode) reads: \"$statementText\"",
                        options = listOf("True", "False"),
                        correctAnswer = if (isTruth) "True" else "False",
                        explanation = "Actual text at $ref ($activeCode): \"${verse.text}\"",
                        scriptureReference = ref
                    )
                }
                else -> {
                    QuizQuestionItem(
                        type = "FILL_BLANK",
                        prompt = "Fill in the missing word from $ref ($activeCode): \"$blanked\"",
                        options = emptyList(),
                        correctAnswer = answerWord,
                        explanation = "Exact wording in $ref ($activeCode): \"${verse.text}\"",
                        scriptureReference = ref
                    )
                }
            }
        }

        if (questions.isEmpty()) return null
        val scopeTitle = "${chapterVerses.first().bookName} ${parsed.chapterNumber}"
        return BibleQuizDraft(
            title = "Offline Quiz: $scopeTitle",
            scopeLabel = "$scopeTitle ($activeCode)",
            difficulty = difficulty.label,
            questions = questions
        )
    }

    private fun extractDistinctKeywords(verses: List<VerseEntity>, minLen: Int): List<String> {
        val seen = LinkedHashSet<String>()
        verses.forEach { v ->
            v.text.split(Regex("\\s+")).forEach { raw ->
                val clean = raw.trim { !it.isLetter() }
                if (clean.length >= minLen && clean.lowercase() !in stopWords) {
                    if (seen.none { it.equals(clean, ignoreCase = true) }) {
                        seen.add(clean)
                    }
                }
            }
        }
        return seen.toList()
    }

    private fun replaceWholeWord(text: String, word: String, replacement: String): String {
        val regex = Regex("\\b${Regex.escape(word)}\\b", RegexOption.IGNORE_CASE)
        return regex.replaceFirst(text, replacement)
    }
}

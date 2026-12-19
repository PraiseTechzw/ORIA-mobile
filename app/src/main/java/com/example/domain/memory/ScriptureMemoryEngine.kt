package com.example.domain.memory

import com.example.data.local.MemoryVerseEntity
import kotlin.math.roundToInt

enum class MemoryPracticeMode(val label: String) {
    FLASHCARD("Flashcard"),
    FIRST_LETTER("First Letters"),
    FILL_BLANK("Fill Blanks"),
    WORD_SCRAMBLE("Reconstruct"),
    TYPED_RECALL("Type Recall")
}

enum class ReviewRating(val label: String, val quality: Int) {
    AGAIN("Again", 1),
    HARD("Hard", 3),
    GOOD("Good", 4),
    EASY("Easy", 5)
}

data class CuratedMemoryRef(
    val usfmCode: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val collectionLabel: String
)

/**
 * Pure Kotlin SM-2 spaced repetition engine, clue generators, and recall accuracy scorer
 * for ORIA Scripture Memorisation. Completely offline and deterministic.
 */
object ScriptureMemoryEngine {

    private const val ONE_DAY_MS = 86_400_000L

    val starterCatalog: List<CuratedMemoryRef> = listOf(
        CuratedMemoryRef("JHN", 3, 16, "Gospel Foundations"),
        CuratedMemoryRef("PSA", 23, 1, "Comfort & Trust"),
        CuratedMemoryRef("PRO", 3, 5, "Wisdom & Guidance"),
        CuratedMemoryRef("PRO", 3, 6, "Wisdom & Guidance"),
        CuratedMemoryRef("ROM", 8, 28, "Hope & Promise"),
        CuratedMemoryRef("PHP", 4, 6, "Peace in Prayer"),
        CuratedMemoryRef("PHP", 4, 13, "Strength & Courage"),
        CuratedMemoryRef("JOS", 1, 9, "Strength & Courage"),
        CuratedMemoryRef("ISA", 40, 31, "Comfort & Trust"),
        CuratedMemoryRef("MAT", 11, 28, "Gospel Foundations"),
        CuratedMemoryRef("EPH", 2, 8, "Grace & Faith"),
        CuratedMemoryRef("1CO", 13, 4, "Love & Character"),
        CuratedMemoryRef("GAL", 5, 22, "Love & Character"),
        CuratedMemoryRef("PSA", 119, 105, "Wisdom & Guidance")
    )

    fun buildKey(translationCode: String, usfmCode: String, chapter: Int, startVerse: Int, endVerse: Int? = null): String {
        val range = if (endVerse != null && endVerse > startVerse) "$startVerse-$endVerse" else "$startVerse"
        return "${translationCode.uppercase()}_${usfmCode.uppercase()}_${chapter}_$range"
    }

    /**
     * Applies SM-2 spaced repetition algorithm to produce the updated [MemoryVerseEntity].
     */
    fun scheduleReview(
        card: MemoryVerseEntity,
        rating: ReviewRating,
        accuracy: Float = if (rating.quality >= 3) 1f else 0.3f,
        nowMs: Long = System.currentTimeMillis()
    ): MemoryVerseEntity {
        val q = rating.quality.coerceIn(0, 5)
        var newEase = card.easeFactor + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f))
        if (newEase < 1.3f) newEase = 1.3f

        val (newReps, newIntervalDays) = if (q < 3) {
            0 to 1
        } else {
            val reps = card.repetitions + 1
            val interval = when (reps) {
                1 -> 1
                2 -> 6
                else -> (card.intervalDays * newEase).roundToInt().coerceAtLeast(1)
            }
            val adjusted = when (rating) {
                ReviewRating.HARD -> (interval * 0.8f).roundToInt().coerceAtLeast(1)
                ReviewRating.EASY -> (interval * 1.3f).roundToInt().coerceAtLeast(2)
                else -> interval
            }
            reps to adjusted
        }

        val mastery = when {
            newReps == 0 -> "LEARNING"
            newIntervalDays >= 21 && newReps >= 3 -> "MASTERED"
            newReps >= 2 -> "REVIEWING"
            else -> "LEARNING"
        }

        return card.copy(
            easeFactor = newEase,
            intervalDays = newIntervalDays,
            repetitions = newReps,
            nextReviewAt = nowMs + newIntervalDays * ONE_DAY_MS,
            lastReviewedAt = nowMs,
            lastAccuracy = accuracy.coerceIn(0f, 1f),
            masteryLevel = mastery,
            totalReviews = card.totalReviews + 1,
            updatedAt = nowMs
        )
    }

    /**
     * Converts a verse into first-letter clues preserving punctuation for active recall training.
     * Example: "For God so loved the world." -> "F__ G__ s_ l____ t__ w____."
     */
    fun generateFirstLetterClue(text: String): String {
        val words = text.trim().split(Regex("\\s+"))
        return words.joinToString(" ") { token ->
            val firstLetterIdx = token.indexOfFirst { it.isLetterOrDigit() }
            if (firstLetterIdx < 0) {
                token
            } else {
                buildString {
                    for (i in token.indices) {
                        val c = token[i]
                        if (i == firstLetterIdx || !c.isLetterOrDigit()) {
                            append(c)
                        } else {
                            append('_')
                        }
                    }
                }
            }
        }
    }

    /**
     * Masks roughly every Nth content word (>= 4 letters) for fill-in-the-blank recitation practice.
     */
    fun generateBlankClue(text: String, hideEvery: Int = 3): Pair<String, List<String>> {
        val step = hideEvery.coerceAtLeast(2)
        val tokens = text.trim().split(Regex("\\s+"))
        val hiddenWords = mutableListOf<String>()
        var contentCounter = 0
        val masked = tokens.joinToString(" ") { token ->
            val core = token.trim { !it.isLetterOrDigit() }
            if (core.length >= 4) {
                contentCounter++
                if (contentCounter % step == 0) {
                    hiddenWords.add(core)
                    token.replace(core, "_____")
                } else {
                    token
                }
            } else {
                token
            }
        }
        return masked to hiddenWords
    }

    /**
     * Computes word-level recall accuracy (0.0f..1.0f) between target verse and typed attempt.
     */
    fun calculateRecallAccuracy(target: String, attempt: String): Float {
        val targetWords = normalizeWords(target)
        val attemptWords = normalizeWords(attempt)
        if (targetWords.isEmpty()) return 0f
        if (attemptWords.isEmpty()) return 0f

        var matched = 0
        val remaining = attemptWords.toMutableList()
        for (word in targetWords) {
            val idx = remaining.indexOf(word)
            if (idx >= 0) {
                matched++
                remaining.removeAt(idx)
            }
        }
        // Penalize large length mismatches softly while valuing every recalled word
        val recall = matched.toFloat() / targetWords.size.toFloat()
        val precision = matched.toFloat() / attemptWords.size.toFloat()
        return ((2f * recall * precision) / (recall + precision).coerceAtLeast(0.0001f)).coerceIn(0f, 1f)
    }

    /**
     * Splits a verse into word tokens shuffled deterministically using [seed] for
     * Verse Reconstruction practice without altering any word content.
     */
    fun buildScrambledTokens(text: String, seed: Long = 42L): List<String> {
        val tokens = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.size <= 1) return tokens
        val shuffled = tokens.shuffled(kotlin.random.Random(seed))
        // Avoid accidental identical ordering when tokens can be rearranged
        return if (shuffled == tokens && tokens.size >= 2) {
            listOf(tokens.last()) + tokens.dropLast(1)
        } else {
            shuffled
        }
    }

    fun normalizeWords(text: String): List<String> =
        text.lowercase()
            .replace(Regex("[^a-z0-9\\s']"), " ")
            .split(Regex("\\s+"))
            .map { it.trim('\'') }
            .filter { it.isNotEmpty() }
}

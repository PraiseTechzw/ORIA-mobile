package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Scripture Memorisation card backed by canonical text loaded from the local Bible database.
 * Uses SM-2 spaced repetition scheduling for durable recall.
 */
@Entity(
    tableName = "memory_verses",
    indices = [
        Index(value = ["verseKey"], unique = true),
        Index(value = ["nextReviewAt"]),
        Index(value = ["masteryLevel"])
    ]
)
data class MemoryVerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val verseKey: String, // e.g., "KJV_JHN_3_16" or "KJV_PSA_23_1-2"
    val translationCode: String,
    val usfmCode: String,
    val bookName: String,
    val chapterNumber: Int,
    val startVerse: Int,
    val endVerse: Int? = null,
    val verseText: String,
    val collectionLabel: String = "Core Scripture",
    // SM-2 Spaced Repetition state
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val nextReviewAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long? = null,
    val lastAccuracy: Float = 0f,
    val masteryLevel: String = "NEW", // NEW, LEARNING, REVIEWING, MASTERED
    val totalReviews: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val referenceLabel: String
        get() = if (endVerse != null && endVerse > startVerse) {
            "$bookName $chapterNumber:$startVerse-$endVerse"
        } else {
            "$bookName $chapterNumber:$startVerse"
        }
}

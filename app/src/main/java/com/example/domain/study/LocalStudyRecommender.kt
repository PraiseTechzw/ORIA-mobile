package com.example.domain.study

import com.example.data.local.MemoryVerseEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.ReadingPlanDayEntity

data class LocalRecommendation(
    val id: String,
    val category: String, // MEMORY, PLAN, STUDY, REFLECTION
    val title: String,
    val subtitle: String,
    val targetUsfm: String = "",
    val targetChapter: Int = 1,
    val targetVerse: Int = 1
)

/**
 * Pure offline recommendation engine deriving actionable daily study suggestions
 * directly from local Room state (due memory verses, active plan day, and reading history).
 */
object LocalStudyRecommender {

    val offlineTopics: List<Pair<String, String>> = listOf(
        "Peace & Anxiety" to "PHP 4:6-7",
        "Wisdom & Decisions" to "PRO 3:5-6",
        "Forgiveness" to "COL 3:13",
        "God's Love" to "JHN 3:16",
        "Strength in Weakness" to "2CO 12:9",
        "Trust & Guidance" to "PSA 23:1-3"
    )

    fun buildRecommendations(
        dueMemoryCards: List<MemoryVerseEntity>,
        nextPlanDay: ReadingPlanDayEntity?,
        lastRead: ReadingHistoryEntity?,
        nowMs: Long = System.currentTimeMillis()
    ): List<LocalRecommendation> {
        val recs = mutableListOf<LocalRecommendation>()

        val dueNow = dueMemoryCards.count { it.nextReviewAt <= nowMs }
        if (dueNow > 0) {
            val first = dueMemoryCards.first()
            recs.add(
                LocalRecommendation(
                    id = "rec_memory_due",
                    category = "MEMORY",
                    title = "Review $dueNow due memory ${if (dueNow == 1) "verse" else "verses"}",
                    subtitle = "Start with ${first.referenceLabel} (${first.translationCode})",
                    targetUsfm = first.usfmCode,
                    targetChapter = first.chapterNumber,
                    targetVerse = first.startVerse
                )
            )
        }

        if (nextPlanDay != null && nextPlanDay.usfmCode.isNotBlank()) {
            recs.add(
                LocalRecommendation(
                    id = "rec_plan_next",
                    category = "PLAN",
                    title = "Day ${nextPlanDay.dayNumber}: ${nextPlanDay.passageLabel.ifBlank { nextPlanDay.bookName }}",
                    subtitle = nextPlanDay.title,
                    targetUsfm = nextPlanDay.usfmCode,
                    targetChapter = nextPlanDay.chapterNumber,
                    targetVerse = 1
                )
            )
        }

        if (lastRead != null) {
            val nextChapter = lastRead.chapterNumber + 1
            recs.add(
                LocalRecommendation(
                    id = "rec_continue",
                    category = "STUDY",
                    title = "Continue ${lastRead.bookName}",
                    subtitle = "Last opened chapter ${lastRead.chapterNumber} · explore chapter $nextChapter next"
                )
            )
        }

        return recs
    }
}

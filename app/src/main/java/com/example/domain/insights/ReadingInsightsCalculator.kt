package com.example.domain.insights

import com.example.data.local.HighlightEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.ReadingSessionEntity
import com.example.domain.bible.CanonicalBibleCatalog
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class BookActivityStat(
    val bookName: String,
    val chaptersRead: Int,
    val expectedChapters: Int,
    val visits: Int
)

data class DayActivityPoint(
    val label: String,
    val chaptersCount: Int,
    val minutesRead: Int
)

data class ReadingInsightsData(
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val uniqueChaptersRead: Int = 0,
    val booksCompleted: Int = 0,
    val totalReadingMinutes: Int = 0,
    val totalHighlights: Int = 0,
    val mostReadBooks: List<BookActivityStat> = emptyList(),
    val mostHighlightedBooks: List<Pair<String, Int>> = emptyList(),
    val weeklyActivity: List<DayActivityPoint> = emptyList(),
    val monthlyActivity: List<DayActivityPoint> = emptyList()
)

/**
 * Pure Kotlin calculator computing genuine reading insights strictly from recorded
 * SQLite reading history, reading sessions, and highlights.
 */
object ReadingInsightsCalculator {

    private fun epochDay(millis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return TimeUnit.MILLISECONDS.toDays(cal.timeInMillis)
    }

    fun calculate(
        history: List<ReadingHistoryEntity>,
        sessions: List<ReadingSessionEntity>,
        highlights: List<HighlightEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): ReadingInsightsData {
        val activeDays = (history.map { epochDay(it.visitedAt) } + sessions.map { epochDay(it.startedAt) })
            .toSortedSet()
        val today = epochDay(nowMillis)

        // Current streak (counts today or yesterday backward)
        var currentStreak = 0
        var probe = if (today in activeDays) today else today - 1
        while (probe in activeDays) {
            currentStreak++
            probe--
        }

        // Longest streak
        var longest = 0
        var run = 0
        var prevDay: Long? = null
        for (d in activeDays) {
            if (prevDay != null && d == prevDay + 1) {
                run++
            } else {
                run = 1
            }
            if (run > longest) longest = run
            prevDay = d
        }

        // Unique chapters & books completed (matched via canonical English name/usfmCode)
        val chaptersByUsfm = mutableMapOf<String, MutableSet<Int>>()
        val visitsByBook = mutableMapOf<String, Int>()
        val nameByUsfm = mutableMapOf<String, String>()
        val uniqueChapterKeys = mutableSetOf<String>()

        for (h in history) {
            val usfm = CanonicalBibleCatalog.byEnglishName[h.bookName.lowercase()]?.usfmCode
                ?: h.bookId.substringAfter("_", h.bookName)
            uniqueChapterKeys.add("${usfm}_${h.chapterNumber}")
            chaptersByUsfm.getOrPut(usfm) { mutableSetOf() }.add(h.chapterNumber)
            visitsByBook[usfm] = (visitsByBook[usfm] ?: 0) + 1
            nameByUsfm.putIfAbsent(usfm, CanonicalBibleCatalog.byUsfmCode[usfm]?.englishName ?: h.bookName)
        }

        var completedBooks = 0
        val bookStats = chaptersByUsfm.entries.map { (usfm, set) ->
            val spec = CanonicalBibleCatalog.byUsfmCode[usfm]
            val expected = spec?.expectedChapters ?: set.size
            if (spec != null && set.size >= spec.expectedChapters) {
                completedBooks++
            }
            BookActivityStat(
                bookName = spec?.englishName ?: nameByUsfm[usfm] ?: usfm,
                chaptersRead = set.size,
                expectedChapters = expected,
                visits = visitsByBook[usfm] ?: set.size
            )
        }.sortedByDescending { it.visits }.take(5)

        val totalSeconds = sessions.sumOf { it.durationSeconds.toLong() }
        val totalMinutes = (totalSeconds / 60L).toInt()

        val highlightedBooks = highlights.groupBy { h ->
            CanonicalBibleCatalog.byUsfmCode[h.usfmCode]?.englishName ?: h.bookName
        }.mapValues { it.value.size }
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }

        // Weekly (last 7 days) & Monthly (last 30 days)
        val historyByDay = history.groupBy { epochDay(it.visitedAt) }
        val sessionsByDay = sessions.groupBy { epochDay(it.startedAt) }

        val dayNames = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val cal = Calendar.getInstance()
        val weekly = (6 downTo 0).map { offset ->
            val d = today - offset
            cal.timeInMillis = nowMillis - TimeUnit.DAYS.toMillis(offset.toLong())
            val lbl = dayNames[cal.get(Calendar.DAY_OF_WEEK) - 1]
            val ch = historyByDay[d]?.distinctBy { "${it.bookId}_${it.chapterNumber}" }?.size ?: 0
            val mins = ((sessionsByDay[d]?.sumOf { it.durationSeconds } ?: 0) / 60)
            DayActivityPoint(lbl, ch, mins)
        }

        val monthly = (29 downTo 0).map { offset ->
            val d = today - offset
            val ch = historyByDay[d]?.distinctBy { "${it.bookId}_${it.chapterNumber}" }?.size ?: 0
            val mins = ((sessionsByDay[d]?.sumOf { it.durationSeconds } ?: 0) / 60)
            DayActivityPoint("${30 - offset}", ch, mins)
        }

        return ReadingInsightsData(
            currentStreakDays = currentStreak,
            longestStreakDays = longest,
            uniqueChaptersRead = uniqueChapterKeys.size,
            booksCompleted = completedBooks,
            totalReadingMinutes = totalMinutes,
            totalHighlights = highlights.size,
            mostReadBooks = bookStats,
            mostHighlightedBooks = highlightedBooks,
            weeklyActivity = weekly,
            monthlyActivity = monthly
        )
    }
}

package com.example.domain.bible

import com.example.data.local.DevotionalEntry
import com.example.data.local.ScriptureSeedPlans
import java.util.Calendar

data class VerseOfTheDay(
    val reference: String,
    val usfmCode: String,
    val bookName: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val text: String,
    val translationCode: String
)

/**
 * Core Bible Engine handling canonical Verse of the Day selection,
 * daily devotional rotation, greetings, and Scripture formatting.
 */
class BibleEngine {
    val curatedDayRefs: List<Triple<String, Int, Int>> = listOf(
        Triple("PSA", 23, 1),
        Triple("PSA", 46, 10),
        Triple("PRO", 3, 5),
        Triple("ISA", 40, 31),
        Triple("JHN", 1, 5),
        Triple("JHN", 14, 27),
        Triple("PHP", 4, 7),
        Triple("ROM", 8, 28),
        Triple("1CO", 13, 13),
        Triple("PSA", 121, 1),
        Triple("MAT", 5, 16),
        Triple("PSA", 1, 3),
        Triple("JHN", 3, 16),
        Triple("PHP", 4, 13),
        Triple("ROM", 12, 2),
        Triple("HEB", 11, 1)
    )

    fun todaysCuratedRef(): Triple<String, Int, Int> {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return curatedDayRefs[dayOfYear % curatedDayRefs.size]
    }

    fun selectDailyDevotional(): DevotionalEntry {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val list = ScriptureSeedPlans.devotionals
        return list[dayOfYear % list.size]
    }

    fun formatReference(bookName: String, chapterNumber: Int, verseNumber: Int? = null): String {
        val displayBook = if (bookName == "Psalms" && verseNumber != null) "Psalm" else bookName
        return if (verseNumber != null) {
            "$displayBook $chapterNumber:$verseNumber"
        } else {
            "$bookName $chapterNumber"
        }
    }

    fun greetingForHour(hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String =
        when (hourOfDay) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            else -> "Peaceful evening"
        }
}

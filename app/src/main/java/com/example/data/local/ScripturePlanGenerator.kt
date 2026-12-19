package com.example.data.local

import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.bible.CanonicalBookSpec

/**
 * Generates real, complete canonical reading plans covering the exact 66-book Protestant canon
 * (1,189 chapters) with zero invented text or placeholder passages.
 */
object ScripturePlanGenerator {

    private val chronologicalBookOrder: List<String> = listOf(
        "GEN", "JOB", "EXO", "LEV", "NUM", "DEU", "JOS", "JDG", "RUT",
        "1SA", "2SA", "1KI", "1CH", "PSA", "PRO", "ECC", "SNG", "2CH", "2KI",
        "JOL", "AMO", "HOS", "MIC", "ISA", "NAH", "ZEP", "HAB", "JER", "LAM",
        "OBA", "EZK", "DAN", "EZR", "EST", "HAG", "ZEC", "NEH", "MAL",
        "MAT", "MRK", "LUK", "JHN", "ACT", "JAS", "GAL", "1TH", "2TH",
        "1CO", "2CO", "ROM", "EPH", "PHP", "COL", "PHM", "1TI", "TIT", "1PE",
        "2TI", "2PE", "HEB", "JUD", "1JN", "2JN", "3JN", "REV"
    )

    private data class ChapterRef(val spec: CanonicalBookSpec, val chapter: Int)

    private fun expandChapters(specs: List<CanonicalBookSpec>): List<ChapterRef> =
        specs.flatMap { spec -> (1..spec.expectedChapters).map { ch -> ChapterRef(spec, ch) } }

    private fun distributeAcrossDays(
        planId: String,
        chapters: List<ChapterRef>,
        targetDays: Int,
        reflectionPrefix: String
    ): List<ReadingPlanDayEntity> {
        val total = chapters.size
        val days = targetDays.coerceIn(1, total)
        val result = ArrayList<ReadingPlanDayEntity>(days)
        var cursor = 0
        for (day in 1..days) {
            val remainingDays = days - day + 1
            val remainingChapters = total - cursor
            val takeCount = kotlin.math.ceil(remainingChapters.toDouble() / remainingDays.toDouble()).toInt()
            val slice = chapters.subList(cursor, (cursor + takeCount).coerceAtMost(total))
            cursor += takeCount

            val first = slice.first()
            val last = slice.last()
            val label = if (first.spec.usfmCode == last.spec.usfmCode) {
                if (first.chapter == last.chapter) {
                    "${first.spec.englishName} ${first.chapter}"
                } else {
                    "${first.spec.englishName} ${first.chapter}–${last.chapter}"
                }
            } else {
                "${first.spec.englishName} ${first.chapter} – ${last.spec.englishName} ${last.chapter}"
            }

            result.add(
                ReadingPlanDayEntity(
                    id = "${planId}_$day",
                    planId = planId,
                    dayNumber = day,
                    title = label,
                    bookName = first.spec.englishName,
                    usfmCode = first.spec.usfmCode,
                    chapterNumber = first.chapter,
                    endChapterNumber = if (first.spec.usfmCode == last.spec.usfmCode) last.chapter else null,
                    passageLabel = label,
                    reflection = "$reflectionPrefix ($label)"
                )
            )
        }
        return result
    }

    fun buildAllPresetPlans(): Pair<List<ReadingPlanEntity>, List<ReadingPlanDayEntity>> {
        val allBooks = CanonicalBibleCatalog.books
        val ntBooks = allBooks.filter { it.testament == "NT" }
        val gospelBooks = allBooks.filter { it.usfmCode in setOf("MAT", "MRK", "LUK", "JHN") }
        val chronoBooks = chronologicalBookOrder.mapNotNull { CanonicalBibleCatalog.byUsfmCode[it] }
        val psalms = CanonicalBibleCatalog.byUsfmCode["PSA"]!!
        val proverbs = CanonicalBibleCatalog.byUsfmCode["PRO"]!!

        val plans = listOf(
            ReadingPlanEntity(
                id = "plan_one_year",
                title = "One-Year Bible",
                subtitle = "All 66 books · 1,189 chapters",
                category = "Full Bible",
                totalDays = 365,
                description = "Steady daily rhythm through the entire Old and New Testament canon in 365 days.",
                isActive = true
            ),
            ReadingPlanEntity(
                id = "plan_90_day",
                title = "90-Day Bible",
                subtitle = "Intensive whole-Bible immersion",
                category = "Full Bible",
                totalDays = 90,
                description = "Read the grand story of Scripture from Genesis to Revelation in three focused months.",
                isActive = false
            ),
            ReadingPlanEntity(
                id = "plan_chronological",
                title = "Chronological Bible",
                subtitle = "365 days by historical sequence",
                category = "Chronological",
                totalDays = 365,
                description = "Walk through the 66 books ordered roughly by historical setting, pairing Job with Patriarchs and Prophets with Kings.",
                isActive = false
            ),
            ReadingPlanEntity(
                id = "plan_nt_30",
                title = "New Testament in 30 Days",
                subtitle = "All 27 NT books · 260 chapters",
                category = "New Testament",
                totalDays = 30,
                description = "Complete the Gospels, Acts, Epistles, and Revelation in a single month.",
                isActive = false
            ),
            ReadingPlanEntity(
                id = "plan_psalms_proverbs",
                title = "Psalms & Proverbs",
                subtitle = "31 days of worship and wisdom",
                category = "Wisdom & Poetry",
                totalDays = 31,
                description = "Pair daily Psalms of prayer and trust with one chapter of Proverbs each day of the month.",
                isActive = false
            ),
            ReadingPlanEntity(
                id = "plan_gospels_30",
                title = "Gospels Reading Plan",
                subtitle = "Matthew, Mark, Luke & John · 89 ch",
                category = "Gospels",
                totalDays = 30,
                description = "Encounter the life, teaching, death, and resurrection of Jesus across all four Gospels.",
                isActive = false
            )
        )

        val days = buildList {
            addAll(distributeAcrossDays("plan_one_year", expandChapters(allBooks), 365, "Today's canonical reading"))
            addAll(distributeAcrossDays("plan_90_day", expandChapters(allBooks), 90, "90-day intensive reading"))
            addAll(distributeAcrossDays("plan_chronological", expandChapters(chronoBooks), 365, "Historical sequence reading"))
            addAll(distributeAcrossDays("plan_nt_30", expandChapters(ntBooks), 30, "New Testament month reading"))
            addAll(distributeAcrossDays("plan_gospels_30", expandChapters(gospelBooks), 30, "Gospel meditation"))

            // Psalms & Proverbs (31 days: ~5 Psalms + 1 Proverb per day)
            for (day in 1..31) {
                val pStart = ((day - 1) * 5) + 1
                val pEnd = (day * 5).coerceAtMost(psalms.expectedChapters)
                val provCh = day.coerceAtMost(proverbs.expectedChapters)
                val label = "Psalms $pStart–$pEnd & Proverbs $provCh"
                add(
                    ReadingPlanDayEntity(
                        id = "plan_psalms_proverbs_$day",
                        planId = "plan_psalms_proverbs",
                        dayNumber = day,
                        title = label,
                        bookName = psalms.englishName,
                        usfmCode = psalms.usfmCode,
                        chapterNumber = pStart,
                        endChapterNumber = pEnd,
                        passageLabel = label,
                        reflection = "Pray through $label."
                    )
                )
            }
        }

        return plans to days
    }

    fun buildCustomPlan(
        title: String,
        description: String,
        scope: String, // "FULL", "OT", "NT", "GOSPELS", or specific USFM code
        totalDays: Int,
        reminderEnabled: Boolean = false,
        reminderHour: Int = 7,
        reminderMinute: Int = 30
    ): Pair<ReadingPlanEntity, List<ReadingPlanDayEntity>> {
        val books = when (scope) {
            "FULL" -> CanonicalBibleCatalog.books
            "OT" -> CanonicalBibleCatalog.books.filter { it.testament == "OT" }
            "NT" -> CanonicalBibleCatalog.books.filter { it.testament == "NT" }
            "GOSPELS" -> CanonicalBibleCatalog.books.filter { it.usfmCode in setOf("MAT", "MRK", "LUK", "JHN") }
            "WISDOM" -> CanonicalBibleCatalog.books.filter { it.category == "Wisdom & Poetry" }
            else -> listOfNotNull(CanonicalBibleCatalog.byUsfmCode[scope]).ifEmpty { CanonicalBibleCatalog.books }
        }
        val chapters = expandChapters(books)
        val actualDays = totalDays.coerceIn(1, chapters.size)
        val id = "custom_${System.currentTimeMillis()}"
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L

        val plan = ReadingPlanEntity(
            id = id,
            title = title.trim().ifBlank { "Custom Study Plan" },
            subtitle = "$actualDays days · ${chapters.size} chapters",
            category = "Custom",
            totalDays = actualDays,
            description = description.trim().ifBlank { "Personal reading schedule across ${books.size} ${if (books.size == 1) "book" else "books"}." },
            isActive = true,
            isPaused = false,
            isCustom = true,
            startDateEpochDay = todayEpochDay,
            reminderEnabled = reminderEnabled,
            reminderHour = reminderHour,
            reminderMinute = reminderMinute
        )
        val days = distributeAcrossDays(id, chapters, actualDays, "Personal reading schedule")
        return plan to days
    }
}

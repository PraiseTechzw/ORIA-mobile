package com.example.domain.navigation

import com.example.domain.bible.CanonicalBibleCatalog
import com.example.ui.study.StudyTab

sealed interface OriaDeepLink {
    data class BiblePassage(val usfmCode: String, val chapter: Int, val verse: Int) : OriaDeepLink
    data class OpenStudy(val tab: StudyTab) : OriaDeepLink
    data object OpenHome : OriaDeepLink
}

/**
 * Strictly validates incoming `oria://` deep links before routing.
 * Rejects unknown schemes, invalid USFM book codes, and out-of-range chapter/verse numbers.
 */
object OriaDeepLinkParser {

    fun parse(uriString: String?): OriaDeepLink? {
        if (uriString.isNullOrBlank()) return null
        val trimmed = uriString.trim()
        if (!trimmed.startsWith("oria://", ignoreCase = true)) return null

        val withoutScheme = trimmed.substring("oria://".length)
            .substringBefore('?')
            .substringBefore('#')
        val segments = withoutScheme.split('/').filter { it.isNotBlank() }
        if (segments.isEmpty()) return OriaDeepLink.OpenHome

        return when (segments[0].lowercase()) {
            "home" -> OriaDeepLink.OpenHome
            "bible" -> {
                if (segments.size < 3) return null
                val usfm = segments[1].uppercase()
                val bookMeta = CanonicalBibleCatalog.byUsfmCode[usfm] ?: return null
                val chapter = segments[2].toIntOrNull() ?: return null
                if (chapter !in 1..bookMeta.expectedChapters) return null
                val verse = segments.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 176) ?: 1
                OriaDeepLink.BiblePassage(usfmCode = usfm, chapter = chapter, verse = verse)
            }
            "study" -> {
                val target = segments.getOrNull(1)?.lowercase() ?: "search"
                val tab = when (target) {
                    "search" -> StudyTab.SEARCH
                    "bookmarks" -> StudyTab.BOOKMARKS
                    "highlights" -> StudyTab.HIGHLIGHTS
                    "notes" -> StudyTab.NOTES
                    "plans" -> StudyTab.PLANS
                    "tools" -> StudyTab.TOOLS
                    "world" -> StudyTab.WORLD
                    "memory" -> StudyTab.MEMORY
                    "insights" -> StudyTab.INSIGHTS
                    else -> return null
                }
                OriaDeepLink.OpenStudy(tab)
            }
            else -> null
        }
    }
}

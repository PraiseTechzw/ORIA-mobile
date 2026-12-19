package com.example.domain.bible

import androidx.sqlite.db.SimpleSQLiteQuery
import com.example.data.local.BibleDao
import com.example.data.local.VerseEntity

enum class SearchScope(val label: String) {
    ALL("All Bible"),
    OT("Old Testament"),
    NT("New Testament"),
    BOOK("Single Book")
}

enum class SearchMatchMode(val label: String) {
    ALL_WORDS("All Words"),
    EXACT_PHRASE("Exact Phrase"),
    SINGLE_OR_ANY("Any Word")
}

data class SearchRequest(
    val rawQuery: String,
    val translationCodes: List<String>,
    val scope: SearchScope = SearchScope.ALL,
    val bookUsfmCode: String? = null,
    val matchMode: SearchMatchMode = SearchMatchMode.ALL_WORDS,
    val limit: Int = 120
)

data class ParsedReference(
    val usfmCode: String,
    val bookName: String,
    val chapterNumber: Int,
    val startVerse: Int? = null,
    val endVerse: Int? = null
)

data class SearchResponse(
    val referenceHit: ParsedReference? = null,
    val results: List<VerseEntity> = emptyList(),
    val matchedTerms: List<String> = emptyList(),
    val usedFts: Boolean = false
)

/**
 * High-speed offline Bible search engine using SQLite FTS4 virtual tables with
 * reference parsing, multi-translation support, OT/NT/Book scoping, exact phrase matching,
 * and safe query sanitization.
 */
object BibleSearchEngine {

    private val refRegex = Regex(
        """^\s*((?:[1-3]\s*)?[A-Za-z]+(?:\s+[A-Za-z]+)*)\s+(\d+)(?:\s*:\s*(\d+)(?:\s*-\s*(\d+))?)?\s*$"""
    )

    private val bookAliases: Map<String, String> = buildMap {
        CanonicalBibleCatalog.books.forEach { spec ->
            put(spec.usfmCode.lowercase(), spec.usfmCode)
            put(spec.englishName.lowercase(), spec.usfmCode)
            put(spec.abbreviation.lowercase().replace(".", ""), spec.usfmCode)
            put(spec.englishName.lowercase().replace(" ", ""), spec.usfmCode)
        }
        // Common shorthand aliases
        put("ps", "PSA"); put("psalm", "PSA"); put("psa", "PSA")
        put("gen", "GEN"); put("ex", "EXO"); put("exo", "EXO"); put("exod", "EXO")
        put("lev", "LEV"); put("num", "NUM"); put("deut", "DEU"); put("dt", "DEU")
        put("josh", "JOS"); put("judg", "JDG"); put("jg", "JDG")
        put("1sam", "1SA"); put("2sam", "2SA"); put("1kgs", "1KI"); put("2kgs", "2KI")
        put("1chr", "1CH"); put("2chr", "2CH"); put("prov", "PRO"); put("prv", "PRO")
        put("eccl", "ECC"); put("ecc", "ECC"); put("song", "SNG"); put("sos", "SNG")
        put("isa", "ISA"); put("jer", "JER"); put("lam", "LAM"); put("ezek", "EZK"); put("dan", "DAN")
        put("matt", "MAT"); put("mt", "MAT"); put("mk", "MRK"); put("lk", "LUK"); put("jn", "JHN"); put("john", "JHN")
        put("rom", "ROM"); put("1cor", "1CO"); put("2cor", "2CO"); put("gal", "GAL"); put("eph", "EPH")
        put("phil", "PHP"); put("php", "PHP"); put("col", "COL")
        put("1thess", "1TH"); put("2thess", "2TH"); put("1tim", "1TI"); put("2tim", "2TI")
        put("phlm", "PHM"); put("heb", "HEB"); put("jas", "JAS")
        put("1pet", "1PE"); put("2pet", "2PE"); put("1jn", "1JN"); put("2jn", "2JN"); put("3jn", "3JN")
        put("rev", "REV"); put("apoc", "REV")
    }

    private val otUsfmCodes: Set<String> = CanonicalBibleCatalog.books
        .filter { it.testament == "OT" }.map { it.usfmCode }.toSet()
    private val ntUsfmCodes: Set<String> = CanonicalBibleCatalog.books
        .filter { it.testament == "NT" }.map { it.usfmCode }.toSet()

    val curatedSuggestions: List<String> = listOf(
        "John 3:16",
        "Psalm 23",
        "Romans 8:28",
        "shepherd",
        "\"still waters\"",
        "faith hope love",
        "grace peace",
        "light darkness",
        "Proverbs 3:5-6",
        "1 Corinthians 13",
        "wisdom",
        "forgiveness",
        "resurrection",
        "covenant"
    )

    fun parseReference(rawInput: String): ParsedReference? {
        val m = refRegex.matchEntire(rawInput) ?: return null
        val rawBook = m.groupValues[1].trim().lowercase()
        val usfm = bookAliases[rawBook] ?: bookAliases[rawBook.replace(" ", "")] ?: return null
        val spec = CanonicalBibleCatalog.byUsfmCode[usfm] ?: return null
        val chapter = m.groupValues[2].toIntOrNull() ?: return null
        if (chapter !in 1..spec.expectedChapters) return null
        val startV = m.groupValues[3].toIntOrNull()
        val endV = m.groupValues[4].toIntOrNull()
        return ParsedReference(
            usfmCode = usfm,
            bookName = spec.englishName,
            chapterNumber = chapter,
            startVerse = startV,
            endVerse = endV
        )
    }

    fun extractHighlightTerms(rawQuery: String): List<String> {
        val cleaned = rawQuery.replace("\"", " ").trim()
        if (cleaned.isEmpty()) return emptyList()
        return cleaned.split(Regex("""\s+"""))
            .map { it.replace(Regex("""[^A-Za-z0-9'-]"""), "").lowercase() }
            .filter { it.length >= 2 }
            .distinct()
    }

    fun buildFtsMatchExpression(rawQuery: String, mode: SearchMatchMode): String {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return ""
        // Honor explicit quotes as exact phrase regardless of chip mode
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length >= 3) {
            val inner = sanitizeTokenString(trimmed.substring(1, trimmed.length - 1))
            return if (inner.isBlank()) "" else "\"$inner\""
        }
        return when (mode) {
            SearchMatchMode.EXACT_PHRASE -> {
                val inner = sanitizeTokenString(trimmed)
                if (inner.isBlank()) "" else "\"$inner\""
            }
            SearchMatchMode.ALL_WORDS -> {
                val words = sanitizeTokenString(trimmed).split(" ").filter { it.isNotBlank() }
                if (words.isEmpty()) "" else words.joinToString(" ") { "$it*" }
            }
            SearchMatchMode.SINGLE_OR_ANY -> {
                val words = sanitizeTokenString(trimmed).split(" ").filter { it.isNotBlank() }
                if (words.isEmpty()) "" else words.joinToString(" OR ") { "$it*" }
            }
        }
    }

    private fun sanitizeTokenString(input: String): String =
        input.replace(Regex("""[^\p{L}\p{N}\s']"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()

    suspend fun search(bibleDao: BibleDao, request: SearchRequest): SearchResponse {
        val raw = request.rawQuery.trim()
        if (raw.isEmpty() || request.translationCodes.isEmpty()) {
            return SearchResponse()
        }

        // 1. Check direct Scripture reference first
        val refHit = parseReference(raw)
        if (refHit != null) {
            val refResults = mutableListOf<VerseEntity>()
            for (code in request.translationCodes) {
                val rows = when {
                    refHit.startVerse != null -> bibleDao.getVerseRange(
                        translationCode = code,
                        usfmCode = refHit.usfmCode,
                        chapterNumber = refHit.chapterNumber,
                        startVerse = refHit.startVerse,
                        endVerse = refHit.endVerse ?: refHit.startVerse
                    )
                    else -> bibleDao.getChapterVersesByUsfm(
                        translationCode = code,
                        usfmCode = refHit.usfmCode,
                        chapterNumber = refHit.chapterNumber
                    ).take(12)
                }
                refResults.addAll(rows)
            }
            return SearchResponse(
                referenceHit = refHit,
                results = refResults,
                matchedTerms = emptyList(),
                usedFts = false
            )
        }

        // 2. Full-text SQLite FTS4 search with scope + translation filtering
        val ftsExpr = buildFtsMatchExpression(raw, request.matchMode)
        val terms = extractHighlightTerms(raw)
        if (ftsExpr.isBlank()) return SearchResponse()

        val placeholders = request.translationCodes.joinToString(",") { "?" }
        val args = mutableListOf<Any>()
        args.add(ftsExpr)
        args.addAll(request.translationCodes)

        val scopeClause = when (request.scope) {
            SearchScope.ALL -> ""
            SearchScope.OT -> {
                val p = otUsfmCodes.joinToString(",") { "?" }
                args.addAll(otUsfmCodes)
                " AND v.usfmCode IN ($p)"
            }
            SearchScope.NT -> {
                val p = ntUsfmCodes.joinToString(",") { "?" }
                args.addAll(ntUsfmCodes)
                " AND v.usfmCode IN ($p)"
            }
            SearchScope.BOOK -> {
                val code = request.bookUsfmCode
                if (!code.isNullOrBlank()) {
                    args.add(code)
                    " AND v.usfmCode = ?"
                } else ""
            }
        }
        args.add(request.limit)

        val sql = """
            SELECT v.* FROM verses v
            JOIN verses_fts f ON v.rowid = f.docid
            WHERE verses_fts MATCH ?
              AND v.translationCode IN ($placeholders)
              AND v.isOmittedInEdition = 0
              $scopeClause
            ORDER BY v.translationCode ASC, v.id ASC
            LIMIT ?
        """.trimIndent()

        return try {
            val hits = bibleDao.rawSearchVerses(SimpleSQLiteQuery(sql, args.toTypedArray()))
            SearchResponse(
                referenceHit = null,
                results = hits,
                matchedTerms = terms,
                usedFts = true
            )
        } catch (_: Exception) {
            // Safe fallback to LIKE query if a user enters malformed FTS punctuation
            val fallback = request.translationCodes.flatMap { code ->
                bibleDao.searchVerses(code, raw.replace("\"", ""))
            }.filter { v ->
                when (request.scope) {
                    SearchScope.ALL -> true
                    SearchScope.OT -> v.usfmCode in otUsfmCodes
                    SearchScope.NT -> v.usfmCode in ntUsfmCodes
                    SearchScope.BOOK -> request.bookUsfmCode.isNullOrBlank() || v.usfmCode == request.bookUsfmCode
                }
            }.take(request.limit)
            SearchResponse(
                referenceHit = null,
                results = fallback,
                matchedTerms = terms,
                usedFts = false
            )
        }
    }

    fun suggestions(prefix: String, recentQueries: List<String>): List<String> {
        val p = prefix.trim().lowercase()
        val combined = (recentQueries + curatedSuggestions).distinct()
        if (p.isEmpty()) return combined.take(8)
        return combined.filter { it.lowercase().contains(p) && !it.equals(prefix.trim(), ignoreCase = true) }
            .take(8)
    }
}

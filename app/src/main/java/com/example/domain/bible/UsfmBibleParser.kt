package com.example.domain.bible

import java.io.InputStream
import java.util.zip.ZipInputStream

data class ParsedBook(
    val usfmCode: String,
    val localizedName: String,
    val order: Int,
    val testament: String,
    val category: String,
    val chapters: List<ParsedChapter>
)

data class ParsedChapter(
    val chapterNumber: Int,
    val verses: List<ParsedVerse>
)

data class ParsedVerse(
    val verseNumber: Int,
    val verseLabel: String,
    val text: String,
    val heading: String? = null,
    val isParagraphStart: Boolean = false,
    val isPoetry: Boolean = false,
    val isOmittedInEdition: Boolean = false
)

data class ParsedTranslation(
    val code: String,
    val books: List<ParsedBook>,
    val duplicateCount: Int = 0,
    val malformedLines: List<String> = emptyList()
)

/**
 * Reusable pure-Kotlin USFM parser supporting full 66-book Bible archives (.zip)
 * as well as individual .usfm book streams.
 * Preserves section headings (\s1/\s2/\ms/\d), paragraph starts (\p/\pi1/\m),
 * poetry lines (\q1/\q2), and exact verse numbering without inventing omitted text.
 */
object UsfmBibleParser {

    private val inlineFootnotesRegex = Regex("""\\f\s.*?\\f\*""")
    private val inlineXrefRegex = Regex("""\\x\s.*?\\x\*""")
    private val inlineFeRegex = Regex("""\\fe\s.*?\\fe\*""")
    private val wordWithAttrsRegex = Regex("""\\\+?w\s+([^|\\]+)\|[^\\]*\\\+?w\*""")
    private val wordPlainRegex = Regex("""\\\+?w\s+([^\\]+?)\\\+?w\*""")
    private val vaVpRegex = Regex("""\\(?:va|vp)\s.*?\\(?:va|vp)\*""")
    private val genericInlineTagRegex = Regex("""\\\+?[a-zA-Z0-9_-]+\*?""")
    private val whitespaceRegex = Regex("""\s+""")

    private val headingMarkerRegex = Regex("""^\\(?:s|s1|s2|ms|ms1|mr|d)\b""")
    private val paraMarkerRegex = Regex("""^\\(?:p|pi|pi1|m|mi|pc|nb)\b""")
    private val poetryMarkerRegex = Regex("""^\\(?:q|q1|q2|q3|qr|qc|qm|li|li1|li2)\b""")
    private val verseMarkerRegex = Regex("""^\\v\s+([0-9]+(?:-[0-9]+)?[a-zA-Z]?)\s*(.*)$""")
    private val chapterMarkerRegex = Regex("""^\\c\s+(\d+)""")

    private val unwrapTags = listOf(
        "add", "wj", "nd", "qs", "bk", "tl", "qt", "it",
        "bd", "bdit", "sc", "no", "sup", "em", "k", "pn", "png", "ord", "rq", "xt", "fv"
    )

    fun cleanText(raw: String): String {
        var s = raw
        s = inlineFootnotesRegex.replace(s, "")
        s = inlineXrefRegex.replace(s, "")
        s = inlineFeRegex.replace(s, "")
        s = vaVpRegex.replace(s, "")
        s = wordWithAttrsRegex.replace(s, "$1")
        s = wordPlainRegex.replace(s, "$1")
        for (tag in unwrapTags) {
            s = Regex("""\\\+?$tag\s+(.*?)\\\+?$tag\*""").replace(s, "$1")
            s = Regex("""\\\+?$tag\*""").replace(s, "")
        }
        s = s.replace("¶", " ")
        s = genericInlineTagRegex.replace(s, "")
        return whitespaceRegex.replace(s, " ").trim()
    }

    fun parseZipStream(
        translationCode: String,
        zipInputStream: InputStream,
        onBookParsed: ((doneCount: Int, bookName: String) -> Unit)? = null
    ): ParsedTranslation {
        val books = mutableListOf<ParsedBook>()
        var totalDuplicates = 0
        val malformed = mutableListOf<String>()

        ZipInputStream(zipInputStream.buffered()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val entryName = entry.name
                if (!entry.isDirectory &&
                    (entryName.endsWith(".usfm", ignoreCase = true) || entryName.endsWith(".sfm", ignoreCase = true))
                ) {
                    val rawText = zis.bufferedReader(Charsets.UTF_8).readText()
                    val (book, dups, errs) = parseBookUsfm(rawText)
                    if (book != null) {
                        books.add(book)
                        totalDuplicates += dups
                        malformed.addAll(errs)
                        onBookParsed?.invoke(books.size, book.localizedName)
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sorted = books.sortedBy { it.order }
        return ParsedTranslation(
            code = translationCode,
            books = sorted,
            duplicateCount = totalDuplicates,
            malformedLines = malformed
        )
    }

    fun parseBookUsfm(raw: String): Triple<ParsedBook?, Int, List<String>> {
        val text = raw.removePrefix("\uFEFF")
        val lines = text.lineSequence()
        var usfmCode: String? = null
        var localizedName: String? = null
        val chapters = mutableListOf<ParsedChapter>()
        var currentChapterNum = 0
        var currentVerses = mutableListOf<ParsedVerse>()
        val seenKeys = mutableSetOf<String>()
        var duplicates = 0
        val malformed = mutableListOf<String>()

        var pendingHeading: String? = null
        var pendingPara = false
        var pendingPoetry = false

        var curVerseLabel: String? = null
        val curVerseBuf = StringBuilder()
        var curVerseHeading: String? = null
        var curVersePara = false
        var curVersePoetry = false

        fun flushVerse() {
            val label = curVerseLabel ?: return
            if (currentChapterNum > 0) {
                val numericPart = label.takeWhile { it.isDigit() }.toIntOrNull()
                if (numericPart == null || numericPart <= 0) {
                    malformed.add("$usfmCode $currentChapterNum:$label")
                } else {
                    val key = "${currentChapterNum}_$label"
                    if (!seenKeys.add(key)) {
                        duplicates++
                    } else {
                        val cleaned = cleanText(curVerseBuf.toString())
                        currentVerses.add(
                            ParsedVerse(
                                verseNumber = numericPart,
                                verseLabel = label,
                                text = cleaned,
                                heading = curVerseHeading,
                                isParagraphStart = curVersePara,
                                isPoetry = curVersePoetry,
                                isOmittedInEdition = cleaned.isEmpty()
                            )
                        )
                    }
                }
            }
            curVerseLabel = null
            curVerseBuf.clear()
            curVerseHeading = null
            curVersePara = false
            curVersePoetry = false
        }

        fun flushChapter() {
            flushVerse()
            if (currentChapterNum > 0 && currentVerses.isNotEmpty()) {
                chapters.add(ParsedChapter(currentChapterNum, currentVerses.toList()))
            }
            currentVerses = mutableListOf()
        }

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            when {
                line.startsWith("\\id ") -> {
                    val token = line.removePrefix("\\id ").trim().takeWhile { !it.isWhitespace() }.uppercase()
                    if (token.length == 3) usfmCode = token
                }
                line.startsWith("\\h ") -> {
                    val h = cleanText(line.removePrefix("\\h ").trim())
                    if (h.isNotEmpty()) localizedName = h
                }
                line.startsWith("\\c ") -> {
                    val match = chapterMarkerRegex.find(line)
                    if (match != null) {
                        flushChapter()
                        currentChapterNum = match.groupValues[1].toInt()
                        pendingHeading = null
                        pendingPara = false
                        pendingPoetry = false
                    } else {
                        malformed.add("$usfmCode malformed chapter line: $line")
                    }
                }
                headingMarkerRegex.containsMatchIn(line) -> {
                    flushVerse()
                    val headingText = cleanText(line.replace(Regex("""^\\[a-z0-9]+\s*"""), ""))
                    if (headingText.isNotEmpty()) {
                        pendingHeading = if (pendingHeading == null) headingText else "$pendingHeading — $headingText"
                    }
                }
                paraMarkerRegex.containsMatchIn(line) -> {
                    pendingPara = true
                    val rest = line.replace(Regex("""^\\[a-z0-9]+\s*"""), "").trim()
                    if (rest.isNotEmpty() && curVerseLabel != null) {
                        if (curVerseBuf.isNotEmpty()) curVerseBuf.append(' ')
                        curVerseBuf.append(rest)
                    }
                }
                poetryMarkerRegex.containsMatchIn(line) -> {
                    pendingPoetry = true
                    val rest = line.replace(Regex("""^\\[a-z0-9]+\s*"""), "").trim()
                    if (rest.isNotEmpty() && curVerseLabel != null) {
                        if (curVerseBuf.isNotEmpty()) curVerseBuf.append(' ')
                        curVerseBuf.append(rest)
                    }
                }
                line.startsWith("\\v ") -> {
                    flushVerse()
                    val mv = verseMarkerRegex.find(line)
                    if (mv != null) {
                        val rawVerseText = mv.groupValues[2]
                        val startsWithPilcrow = rawVerseText.contains('¶')
                        curVerseLabel = mv.groupValues[1]
                        curVerseBuf.append(rawVerseText)
                        curVerseHeading = pendingHeading
                        curVersePara = pendingPara || startsWithPilcrow
                        curVersePoetry = pendingPoetry
                        pendingHeading = null
                        pendingPara = false
                        pendingPoetry = false
                    } else {
                        malformed.add("$usfmCode malformed verse line: $line")
                    }
                }
                line.startsWith("\\") -> continue
                curVerseLabel != null -> {
                    if (curVerseBuf.isNotEmpty()) curVerseBuf.append(' ')
                    curVerseBuf.append(line)
                }
            }
        }
        flushChapter()

        val code = usfmCode ?: return Triple(null, duplicates, malformed)
        val spec = CanonicalBibleCatalog.byUsfmCode[code] ?: return Triple(null, duplicates, malformed)

        return Triple(
            ParsedBook(
                usfmCode = code,
                localizedName = localizedName ?: spec.englishName,
                order = spec.order,
                testament = spec.testament,
                category = spec.category,
                chapters = chapters.sortedBy { it.chapterNumber }
            ),
            duplicates,
            malformed
        )
    }
}

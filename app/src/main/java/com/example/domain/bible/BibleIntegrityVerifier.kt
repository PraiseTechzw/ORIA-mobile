package com.example.domain.bible

data class IntegrityReport(
    val translationCode: String,
    val bookCount: Int,
    val otBookCount: Int,
    val ntBookCount: Int,
    val chapterCount: Int,
    val verseCount: Int,
    val omittedInEditionCount: Int,
    val missingBooks: List<String>,
    val chapterMismatches: List<String>,
    val duplicateCount: Int,
    val malformedReferences: List<String>,
    val numberingGaps: List<String>
) {
    val isValidCompleteCanon: Boolean
        get() = bookCount == CanonicalBibleCatalog.EXPECTED_BOOK_COUNT &&
            otBookCount == CanonicalBibleCatalog.EXPECTED_OT_BOOKS &&
            ntBookCount == CanonicalBibleCatalog.EXPECTED_NT_BOOKS &&
            chapterCount == CanonicalBibleCatalog.EXPECTED_TOTAL_CHAPTERS &&
            missingBooks.isEmpty() &&
            chapterMismatches.isEmpty() &&
            duplicateCount == 0 &&
            malformedReferences.isEmpty() &&
            numberingGaps.isEmpty()

    fun summaryLine(): String {
        val status = if (isValidCompleteCanon) "Verified 66-book canon" else "Integrity warnings detected"
        val omittedNote = if (omittedInEditionCount > 0) " · $omittedInEditionCount edition-omitted" else ""
        return "$status · $bookCount books · $chapterCount ch · $verseCount verses$omittedNote"
    }
}

object BibleIntegrityVerifier {

    fun verify(parsed: ParsedTranslation): IntegrityReport {
        val foundCodes = parsed.books.map { it.usfmCode }.toSet()
        val missingBooks = CanonicalBibleCatalog.books
            .filter { it.usfmCode !in foundCodes }
            .map { "${it.usfmCode} (${it.englishName})" }

        val otCount = parsed.books.count { it.testament == "OT" }
        val ntCount = parsed.books.count { it.testament == "NT" }

        val chapterMismatches = mutableListOf<String>()
        val numberingGaps = mutableListOf<String>()
        val malformed = parsed.malformedLines.toMutableList()
        var totalChapters = 0
        var totalVerses = 0
        var omittedCount = 0
        var duplicateCount = parsed.duplicateCount

        for (book in parsed.books) {
            val spec = CanonicalBibleCatalog.byUsfmCode[book.usfmCode]
            if (spec != null && book.chapters.size != spec.expectedChapters) {
                chapterMismatches.add(
                    "${book.usfmCode}: expected ${spec.expectedChapters} ch, found ${book.chapters.size}"
                )
            }
            val seenChapterNums = mutableSetOf<Int>()
            var prevChap = 0
            for (chapter in book.chapters) {
                if (!seenChapterNums.add(chapter.chapterNumber)) {
                    duplicateCount++
                }
                if (chapter.chapterNumber != prevChap + 1) {
                    numberingGaps.add("${book.usfmCode} chapter gap before ch ${chapter.chapterNumber}")
                }
                prevChap = chapter.chapterNumber
                totalChapters++

                val seenVerses = mutableSetOf<Int>()
                var prevVerse = 0
                for (v in chapter.verses) {
                    if (v.verseNumber <= 0) {
                        malformed.add("${book.usfmCode} ${chapter.chapterNumber}:${v.verseLabel}")
                    }
                    if (!seenVerses.add(v.verseNumber)) {
                        duplicateCount++
                    }
                    if (v.verseNumber != prevVerse + 1) {
                        numberingGaps.add("${book.usfmCode} ${chapter.chapterNumber}: gap $prevVerse -> ${v.verseNumber}")
                    }
                    prevVerse = v.verseNumber
                    totalVerses++
                    if (v.isOmittedInEdition || v.text.isBlank()) {
                        omittedCount++
                    }
                }
            }
        }

        return IntegrityReport(
            translationCode = parsed.code,
            bookCount = parsed.books.size,
            otBookCount = otCount,
            ntBookCount = ntCount,
            chapterCount = totalChapters,
            verseCount = totalVerses,
            omittedInEditionCount = omittedCount,
            missingBooks = missingBooks,
            chapterMismatches = chapterMismatches,
            duplicateCount = duplicateCount,
            malformedReferences = malformed,
            numberingGaps = numberingGaps
        )
    }
}

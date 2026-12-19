package com.example.domain.ai

import com.example.data.local.BibleDao
import com.example.domain.bible.BibleSearchEngine
import com.example.domain.bible.CanonicalBibleCatalog

data class VerifiedReferenceItem(
    val rawLabel: String,
    val normalizedLabel: String,
    val usfmCode: String,
    val chapterNumber: Int,
    val startVerse: Int,
    val endVerse: Int?,
    val existsInLocalBible: Boolean,
    val translationCode: String,
    val previewText: String = ""
)

data class ReferenceVerificationSummary(
    val items: List<VerifiedReferenceItem> = emptyList()
) {
    val verifiedCount: Int get() = items.count { it.existsInLocalBible }
    val unverifiedCount: Int get() = items.count { !it.existsInLocalBible }
    val totalCount: Int get() = items.size
}

/**
 * Checks AI-generated Scripture references directly against the local SQLite Bible database.
 * Prevents hallucinated book names, invalid chapter numbers, or nonexistent verse numbers
 * from passing silently as verified Scripture.
 */
object ScriptureReferenceVerifier {

    private val citationRegex = Regex(
        """\b((?:[1-3]\s*)?(?:Genesis|Exodus|Leviticus|Numbers|Deuteronomy|Joshua|Judges|Ruth|Samuel|Kings|Chronicles|Ezra|Nehemiah|Esther|Job|Psalms?|Proverbs|Ecclesiastes|Song\s+of\s+Solomon|Isaiah|Jeremiah|Lamentations|Ezekiel|Daniel|Hosea|Joel|Amos|Obadiah|Jonah|Micah|Nahum|Habakkuk|Zephaniah|Haggai|Zechariah|Malachi|Matthew|Mark|Luke|John|Acts|Romans|Corinthians|Galatians|Ephesians|Philippians|Colossians|Thessalonians|Timothy|Titus|Philemon|Hebrews|James|Peter|Jude|Revelation|Gen|Exod?|Lev|Num|Deut|Josh|Judg|Sam|Kgs|Chr|Prov|Eccl|Isa|Jer|Lam|Ezek|Dan|Matt|Rom|Cor|Gal|Eph|Phil|Col|Thess|Tim|Heb|Jas|Pet|Rev)\.?)\s+(\d{1,3})(?:\s*:\s*(\d{1,3})(?:\s*[-–]\s*(\d{1,3}))?)?\b""",
        setOf(RegexOption.IGNORE_CASE)
    )

    fun extractCandidateLabels(text: String, maxCandidates: Int = 24): List<String> {
        if (text.isBlank()) return emptyList()
        val seen = LinkedHashSet<String>()
        citationRegex.findAll(text).forEach { match ->
            val clean = match.value.replace("–", "-").replace(Regex("\\s+"), " ").trim()
            if (clean.isNotEmpty()) {
                seen.add(clean)
            }
            if (seen.size >= maxCandidates) return seen.toList()
        }
        return seen.toList()
    }

    suspend fun verifyReferencesInText(
        text: String,
        bibleDao: BibleDao,
        preferredTranslation: String
    ): ReferenceVerificationSummary {
        val candidates = extractCandidateLabels(text)
        if (candidates.isEmpty()) return ReferenceVerificationSummary()
        return verifyExplicitList(candidates, bibleDao, preferredTranslation)
    }

    suspend fun verifyExplicitList(
        references: List<String>,
        bibleDao: BibleDao,
        preferredTranslation: String
    ): ReferenceVerificationSummary {
        if (references.isEmpty()) return ReferenceVerificationSummary()
        val activeCode = if (bibleDao.getTranslation(preferredTranslation)?.isInstalled == true) {
            preferredTranslation
        } else {
            bibleDao.getTranslations().firstOrNull { it.isInstalled }?.code ?: preferredTranslation
        }

        val verified = mutableListOf<VerifiedReferenceItem>()
        val dedup = HashSet<String>()

        for (raw in references) {
            val cleaned = raw.substringBefore("—").replace("–", "-").trim()
            val parsed = BibleSearchEngine.parseReference(cleaned)
            if (parsed == null) {
                val key = "invalid_${cleaned.lowercase()}"
                if (dedup.add(key)) {
                    verified.add(
                        VerifiedReferenceItem(
                            rawLabel = cleaned,
                            normalizedLabel = cleaned,
                            usfmCode = "",
                            chapterNumber = 0,
                            startVerse = 0,
                            endVerse = null,
                            existsInLocalBible = false,
                            translationCode = activeCode
                        )
                    )
                }
                continue
            }

            val startV = parsed.startVerse ?: 1
            val endV = parsed.endVerse
            val spec = CanonicalBibleCatalog.byUsfmCode[parsed.usfmCode]
            val canonicalName = spec?.englishName ?: parsed.bookName
            val normLabel = when {
                parsed.startVerse == null -> "$canonicalName ${parsed.chapterNumber}"
                endV != null && endV > startV -> "$canonicalName ${parsed.chapterNumber}:$startV-$endV"
                else -> "$canonicalName ${parsed.chapterNumber}:$startV"
            }

            if (!dedup.add("${parsed.usfmCode}_${parsed.chapterNumber}_${startV}_${endV ?: 0}")) continue

            val verses = if (parsed.startVerse != null) {
                bibleDao.getVerseRange(activeCode, parsed.usfmCode, parsed.chapterNumber, startV, endV ?: startV)
            } else {
                bibleDao.getChapterVersesByUsfm(activeCode, parsed.usfmCode, parsed.chapterNumber).take(2)
            }

            verified.add(
                VerifiedReferenceItem(
                    rawLabel = cleaned,
                    normalizedLabel = normLabel,
                    usfmCode = parsed.usfmCode,
                    chapterNumber = parsed.chapterNumber,
                    startVerse = startV,
                    endVerse = endV,
                    existsInLocalBible = verses.isNotEmpty(),
                    translationCode = activeCode,
                    previewText = verses.firstOrNull()?.text.orEmpty()
                )
            )
        }

        return ReferenceVerificationSummary(items = verified)
    }
}

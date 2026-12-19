package com.example.domain.bible

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.zip.GZIPInputStream

data class CrossReferenceTarget(
    val usfmCode: String,
    val bookName: String,
    val chapterNumber: Int,
    val startVerse: Int,
    val endVerse: Int? = null
) {
    val referenceLabel: String
        get() = if (endVerse != null && endVerse > startVerse) {
            "$bookName $chapterNumber:$startVerse-$endVerse"
        } else {
            "$bookName $chapterNumber:$startVerse"
        }
}

/**
 * Lazy offline Treasury of Scripture Knowledge / OpenBible.info (CC-BY) cross-reference engine.
 */
class CrossReferenceEngine(private val context: Context) {
    private val mutex = Mutex()
    private var cache: Map<String, String>? = null

    private suspend fun ensureLoaded(): Map<String, String> = mutex.withLock {
        cache?.let { return@withLock it }
        withContext(Dispatchers.IO) {
            val map = HashMap<String, String>(30_000)
            try {
                context.assets.open("bibles/cross_references.tsv.gz").use { raw ->
                    GZIPInputStream(raw.buffered()).bufferedReader(Charsets.UTF_8).useLines { lines ->
                        for (line in lines) {
                            val tab = line.indexOf('\t')
                            if (tab > 0) {
                                map[line.substring(0, tab)] = line.substring(tab + 1)
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Keep empty map gracefully if asset missing
            }
            cache = map
            map
        }
    }

    suspend fun getCrossReferences(
        usfmCode: String,
        chapterNumber: Int,
        verseNumber: Int
    ): List<CrossReferenceTarget> {
        val map = ensureLoaded()
        val raw = map["$usfmCode.$chapterNumber.$verseNumber"] ?: return emptyList()
        return raw.split(',').mapNotNull { token ->
            val rangeSplit = token.split('-', limit = 2)
            val mainParts = rangeSplit[0].split('.')
            if (mainParts.size != 3) return@mapNotNull null
            val targetUsfm = mainParts[0]
            val spec = CanonicalBibleCatalog.byUsfmCode[targetUsfm] ?: return@mapNotNull null
            val ch = mainParts[1].toIntOrNull() ?: return@mapNotNull null
            val sv = mainParts[2].toIntOrNull() ?: return@mapNotNull null
            val ev = rangeSplit.getOrNull(1)?.toIntOrNull()
            CrossReferenceTarget(
                usfmCode = targetUsfm,
                bookName = spec.englishName,
                chapterNumber = ch,
                startVerse = sv,
                endVerse = ev
            )
        }
    }
}

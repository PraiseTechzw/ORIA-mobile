package com.example.domain.intelligence

import com.example.domain.reference.BibleReferenceDataA
import com.example.domain.reference.BibleReferenceDataB
import com.example.domain.reference.BibleReferenceDataC
import com.example.domain.reference.BookIntroductionsData
import com.example.domain.reference.RefCitation
import com.example.domain.reference.WordStudiesAndJourneysData

enum class KnowledgeNodeKind(val label: String) {
    BOOK("Book"),
    PERSON("Person"),
    PLACE("Place"),
    TIMELINE("Era"),
    THEME("Theme"),
    WORD("Word Study"),
    PROPHECY("Prophecy"),
    PARABLE("Parable"),
    MIRACLE("Miracle"),
    GENEALOGY("Genealogy"),
    HARMONY("Parallel"),
    JOURNEY("Journey")
}

data class KnowledgeNode(
    val id: String,
    val kind: KnowledgeNodeKind,
    val title: String,
    val subtitle: String,
    val summary: String,
    val citations: List<RefCitation>,
    val isUncertainOrDisputed: Boolean = false
)

data class KnowledgeSearchHit(
    val node: KnowledgeNode,
    val score: Int
)

/**
 * Reusable offline Scripture Intelligence Engine indexing all structured reference datasets
 * (66 books, people, places, eras, journeys, word studies, dictionary, parables, miracles,
 * prophecies, genealogies, and Gospel harmony). Connects entities via shared canonical books,
 * citations, and weighted local lexical matching.
 */
object ScriptureIntelligenceEngine {

    val allNodes: List<KnowledgeNode> by lazy { buildIndex() }

    private fun buildIndex(): List<KnowledgeNode> {
        val list = mutableListOf<KnowledgeNode>()

        BookIntroductionsData.all.forEach { b ->
            list.add(
                KnowledgeNode(
                    id = "book_${b.usfmCode}",
                    kind = KnowledgeNodeKind.BOOK,
                    title = b.bookName,
                    subtitle = "${b.testament} · ${b.division} · ${b.approxDate}",
                    summary = b.coreTheme,
                    citations = b.keyCitations,
                    isUncertainOrDisputed = b.isDateDisputed
                )
            )
        }
        BibleReferenceDataA.dictionary.forEach { e ->
            list.add(KnowledgeNode(e.id, KnowledgeNodeKind.THEME, e.title, e.category, e.summary, e.citations))
        }
        WordStudiesAndJourneysData.wordStudies.forEach { e ->
            list.add(KnowledgeNode(e.id, KnowledgeNodeKind.WORD, e.title, e.category, e.summary, e.citations))
        }
        BibleReferenceDataA.characters.forEach { e ->
            list.add(KnowledgeNode(e.id, KnowledgeNodeKind.PERSON, e.title, e.category, e.summary, e.citations))
        }
        BibleReferenceDataA.places.forEach { e ->
            list.add(KnowledgeNode(e.id, KnowledgeNodeKind.PLACE, e.title, e.category, e.summary, e.citations))
        }
        BibleReferenceDataB.timeline.forEach { t ->
            val uncertain = t.approxDate.contains("approx", ignoreCase = true) ||
                t.approxDate.contains("debated", ignoreCase = true) ||
                t.approxDate.contains("Traditional", ignoreCase = true)
            list.add(KnowledgeNode(t.id, KnowledgeNodeKind.TIMELINE, t.title, "${t.era} · ${t.approxDate}", t.summary, t.citations, uncertain))
        }
        BibleReferenceDataB.miracles.forEach { e ->
            list.add(KnowledgeNode(e.id, KnowledgeNodeKind.MIRACLE, e.title, e.category, e.summary, e.citations))
        }
        BibleReferenceDataB.parables.forEach { e ->
            list.add(KnowledgeNode(e.id, KnowledgeNodeKind.PARABLE, e.title, e.category, e.summary, e.citations))
        }
        BibleReferenceDataC.prophecies.forEach { e ->
            list.add(KnowledgeNode(e.id, KnowledgeNodeKind.PROPHECY, e.title, e.category, e.summary, e.citations))
        }
        BibleReferenceDataC.genealogies.forEach { g ->
            list.add(KnowledgeNode(g.id, KnowledgeNodeKind.GENEALOGY, g.name, "${g.lineage} · ${g.relationship}", g.note, g.citations))
        }
        BibleReferenceDataC.gospelHarmony.forEach { h ->
            val cites = listOfNotNull(h.matthew, h.mark, h.luke, h.john)
            list.add(KnowledgeNode(h.id, KnowledgeNodeKind.HARMONY, h.event, "Gospel Parallel · ${h.period}", "Parallel accounts across ${cites.size} Gospel(s).", cites))
        }
        WordStudiesAndJourneysData.journeys.forEach { j ->
            list.add(
                KnowledgeNode(
                    id = j.id,
                    kind = KnowledgeNodeKind.JOURNEY,
                    title = j.title,
                    subtitle = "${j.figure} · ${j.periodLabel}",
                    summary = "${j.summary} (${j.uncertaintyNote})",
                    citations = j.stops.map { it.citation },
                    isUncertainOrDisputed = true
                )
            )
        }
        return list
    }

    /**
     * Weighted offline semantic-style search across titles, categories, summaries, and book citations.
     */
    fun search(query: String, kindFilter: KnowledgeNodeKind? = null, limit: Int = 24): List<KnowledgeSearchHit> {
        val clean = query.trim().lowercase()
        val pool = if (kindFilter != null) allNodes.filter { it.kind == kindFilter } else allNodes
        if (clean.isEmpty()) return pool.take(limit).map { KnowledgeSearchHit(it, 1) }

        val terms = clean.split(Regex("\\s+")).filter { it.length >= 2 }
        if (terms.isEmpty()) return emptyList()

        return pool.mapNotNull { node ->
            var score = 0
            val titleL = node.title.lowercase()
            val subL = node.subtitle.lowercase()
            val sumL = node.summary.lowercase()

            if (titleL == clean) score += 100
            if (titleL.contains(clean)) score += 40
            for (term in terms) {
                if (titleL.contains(term)) score += 20
                if (subL.contains(term)) score += 10
                if (sumL.contains(term)) score += 6
                if (node.citations.any { it.label.lowercase().contains(term) || it.usfmCode.lowercase() == term }) {
                    score += 12
                }
            }
            if (score > 0) KnowledgeSearchHit(node, score) else null
        }
            .sortedByDescending { it.score }
            .take(limit)
    }

    /**
     * Discovers connected knowledge entities via shared Scripture books, exact chapter hits,
     * and significant title-token links.
     */
    fun findRelated(source: KnowledgeNode, limit: Int = 8): List<KnowledgeNode> {
        val srcBooks = source.citations.map { it.usfmCode.uppercase() }.toSet()
        val srcChapters = source.citations.map { "${it.usfmCode.uppercase()}_${it.chapter}" }.toSet()
        val srcTokens = tokenizeSignificant(source.title)

        return allNodes
            .asSequence()
            .filter { it.id != source.id }
            .map { candidate ->
                var score = 0
                val candBooks = candidate.citations.map { it.usfmCode.uppercase() }.toSet()
                val candChapters = candidate.citations.map { "${it.usfmCode.uppercase()}_${it.chapter}" }.toSet()
                val sharedBooks = srcBooks.intersect(candBooks).size
                val sharedChapters = srcChapters.intersect(candChapters).size
                score += sharedChapters * 14
                score += sharedBooks * 5

                val candTextL = "${candidate.title} ${candidate.summary}".lowercase()
                for (tok in srcTokens) {
                    if (candTextL.contains(tok)) score += 10
                }
                if (candidate.kind != source.kind && score > 0) score += 3 // encourage cross-category discovery
                candidate to score
            }
            .filter { it.second >= 8 }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(limit)
            .toList()
    }

    /**
     * Returns all structured study entities connected to a given canonical Bible book USFM code.
     */
    fun findForBook(usfmCode: String, limit: Int = 12): List<KnowledgeNode> {
        val code = usfmCode.uppercase()
        return allNodes
            .filter { it.kind != KnowledgeNodeKind.BOOK && it.citations.any { c -> c.usfmCode.equals(code, ignoreCase = true) } }
            .sortedBy { it.kind.ordinal }
            .take(limit)
    }

    private fun tokenizeSignificant(text: String): List<String> {
        val stop = setOf("the", "and", "for", "with", "son", "of", "in", "to", "a", "an", "king", "prophet", "book", "journey")
        return text.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 4 && it !in stop }
    }
}

package com.example.domain.reference

data class RefCitation(
    val label: String,
    val usfmCode: String,
    val chapter: Int,
    val verse: Int = 1
)

enum class ReferenceToolType(val title: String, val subtitle: String) {
    CROSS_REFS("Cross-Refs", "Explore 29k+ offline verse links"),
    STRONGS("Strong's", "Hebrew & Greek lexicon roots"),
    BOOK_INTROS("Book Intros", "Overview of all 66 canonical books"),
    WORD_STUDIES("Word Studies", "Hebrew & Greek roots & nuance"),
    DICTIONARY("Dictionary", "Core biblical terms & meanings"),
    GLOSSARY("Glossary", "Literary & theological terminology"),
    CHARACTERS("Characters", "Key figures across OT & NT"),
    PLACES("Places", "Geography of Scripture events"),
    TIMELINE("Timeline", "Major historical eras & dates"),
    MIRACLES("Miracles", "OT & Jesus' recorded miracles"),
    PARABLES("Parables", "Teachings & Gospel parallels"),
    PROPHECIES("Prophecies", "OT promises & NT parallels"),
    GENEALOGY("Genealogy", "Biblical lineages & tribes"),
    HARMONY("Harmony", "Parallel Gospel events")
}

data class ReferenceEntry(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val meta: String = "",
    val citations: List<RefCitation> = emptyList()
)

data class TimelineEntry(
    val id: String,
    val era: String,
    val approxDate: String,
    val title: String,
    val summary: String,
    val citations: List<RefCitation>
)

data class HarmonyEntry(
    val id: String,
    val event: String,
    val period: String,
    val matthew: RefCitation? = null,
    val mark: RefCitation? = null,
    val luke: RefCitation? = null,
    val john: RefCitation? = null
)

data class GenealogyNode(
    val id: String,
    val lineage: String,
    val name: String,
    val relationship: String,
    val note: String,
    val citations: List<RefCitation>
)

data class BookIntroEntry(
    val usfmCode: String,
    val bookName: String,
    val testament: String, // "OT" or "NT"
    val division: String,
    val authorshipTradition: String,
    val approxDate: String,
    val isDateDisputed: Boolean,
    val coreTheme: String,
    val literaryStyle: String,
    val reflectionQuestion: String,
    val keyCitations: List<RefCitation>
)

data class JourneyStop(
    val placeName: String,
    val note: String,
    val approxLocationNote: String,
    val citation: RefCitation
)

data class BiblicalJourney(
    val id: String,
    val title: String,
    val figure: String,
    val periodLabel: String,
    val summary: String,
    val uncertaintyNote: String,
    val stops: List<JourneyStop>
)

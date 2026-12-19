package com.example.domain.reference

/**
 * Strongly-typed offline data models for ORIA's Biblical World Explorer.
 * Every record preserves scholarly honesty: approximate dates, debated chronologies,
 * uncertain geographical reconstructions, and identifiable historical sources.
 */

data class BiblicalPlace(
    val id: String,
    val name: String,
    val region: String,
    val lat: Double,
    val lon: Double,
    val modernName: String,
    val period: String,
    val summary: String,
    val source: String,
    val isLocationUncertain: Boolean = false,
    val uncertaintyNote: String = "",
    val citations: List<RefCitation> = emptyList()
)

data class RouteWaypoint(
    val placeId: String,
    val label: String,
    val note: String,
    val citation: RefCitation,
    val isUncertain: Boolean = false
)

data class BiblicalRoute(
    val id: String,
    val title: String,
    val figure: String,
    val category: String, // "Patriarchs", "Exodus", "Exile", "Jesus", "Paul"
    val periodLabel: String,
    val summary: String,
    val isReconstructionUncertain: Boolean,
    val uncertaintyNote: String,
    val source: String,
    val waypoints: List<RouteWaypoint>
)

data class TimelineEra(
    val id: String,
    val eraLabel: String,
    val approxDate: String,
    val title: String,
    val summary: String,
    val isDisputed: Boolean,
    val disputedNote: String,
    val source: String,
    val people: List<String>,
    val placeIds: List<String>,
    val relatedEventIds: List<String>,
    val citations: List<RefCitation>
)

data class OtKingEntry(
    val id: String,
    val name: String,
    val kingdom: String, // "United", "Israel", "Judah"
    val reignDates: String,
    val reignYears: Int,
    val startYearBce: Int,
    val endYearBce: Int,
    val evaluation: String,
    val keyEvent: String,
    val prophets: String,
    val isDateDisputed: Boolean,
    val source: String,
    val citations: List<RefCitation>
)

data class FamilyTreeMember(
    val id: String,
    val name: String,
    val generation: Int,
    val role: String,
    val relationshipToParent: String,
    val note: String,
    val citations: List<RefCitation>
)

data class FamilyTreeBranch(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val note: String,
    val source: String,
    val members: List<FamilyTreeMember>
)

data class CharacterRelation(
    val id: String,
    val personA: String,
    val personB: String,
    val relationType: String,
    val era: String,
    val summary: String,
    val citations: List<RefCitation>
)

data class ProphecyFulfilmentItem(
    val id: String,
    val title: String,
    val theme: String,
    val otPromise: String,
    val ntCitationNote: String,
    val interpretiveNote: String,
    val source: String,
    val otCitations: List<RefCitation>,
    val ntCitations: List<RefCitation>
)

data class HistoricalEventRecord(
    val id: String,
    val title: String,
    val periodId: String,
    val approxDate: String,
    val placeId: String,
    val people: List<String>,
    val summary: String,
    val isDisputed: Boolean,
    val uncertaintyNote: String,
    val source: String,
    val relatedEventIds: List<String>,
    val citations: List<RefCitation>
)

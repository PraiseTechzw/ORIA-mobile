package com.example.ui.study

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicInput
import com.example.core.components.RegisterScrollToTop
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.domain.intelligence.KnowledgeNode
import com.example.domain.intelligence.KnowledgeNodeKind
import com.example.domain.intelligence.ScriptureIntelligenceEngine
import com.example.domain.reference.BiblicalPlace
import com.example.domain.reference.BiblicalRoute
import com.example.domain.reference.BookIntroEntry
import com.example.domain.reference.BookIntroductionsData
import com.example.domain.reference.HistoricalEventRecord
import com.example.domain.reference.WorldExplorerData

private enum class WorldExplorerTab(val label: String, val icon: ImageVector) {
    MAP("Atlas & Map", Icons.Rounded.Map),
    JOURNEYS("Journeys", Icons.Rounded.Route),
    DIAGRAMS("Diagrams", Icons.Rounded.BarChart),
    TIMELINE("Timeline", Icons.Rounded.Timeline),
    KINGS("OT Kings", Icons.Rounded.MilitaryTech),
    TREES("Family Trees", Icons.Rounded.AccountTree),
    RELATIONS("Relations", Icons.Rounded.People),
    PROPHECIES("Prophecies", Icons.Rounded.AutoAwesome),
    EVENTS("Events", Icons.Rounded.EventNote),
    BOOKS("66 Books", Icons.AutoMirrored.Rounded.MenuBook),
    GRAPH("Knowledge", Icons.Rounded.Hub)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorldExplorerView(
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    var subTab by remember { mutableStateOf(WorldExplorerTab.MAP) }
    var searchQuery by remember { mutableStateOf("") }
    var kindFilter by remember { mutableStateOf<KnowledgeNodeKind?>(null) }
    var testamentFilter by remember { mutableStateOf("ALL") }
    var kingsFilter by remember { mutableStateOf("ALL") }
    var selectedTreeId by remember { mutableStateOf(WorldExplorerData.familyTrees.first().id) }
    var activeRoute by remember { mutableStateOf<BiblicalRoute?>(WorldExplorerData.routes.first { it.id == "r_jesus" }) }
    var selectedPlace by remember { mutableStateOf<BiblicalPlace?>(WorldExplorerData.placeById["jerusalem"]) }
    var placeModalTarget by remember { mutableStateOf<BiblicalPlace?>(null) }
    var eventModalTarget by remember { mutableStateOf<HistoricalEventRecord?>(null) }
    var selectedNode by remember { mutableStateOf<KnowledgeNode?>(null) }
    var selectedBook by remember { mutableStateOf<BookIntroEntry?>(null) }
    val tabRowState = rememberLazyListState()

    // Pressing Back inside a secondary World Explorer tool returns to the Atlas map first
    BackHandler(enabled = subTab != WorldExplorerTab.MAP) {
        subTab = WorldExplorerTab.MAP
    }

    LaunchedEffect(subTab) {
        tabRowState.animateScrollToItem(subTab.ordinal)
    }

    val q = searchQuery.trim().lowercase()

    val filteredPlaces = remember(q) {
        if (q.isEmpty()) WorldExplorerData.places
        else WorldExplorerData.places.filter {
            it.name.lowercase().contains(q) || it.region.lowercase().contains(q) ||
                it.summary.lowercase().contains(q) || it.modernName.lowercase().contains(q)
        }
    }
    val filteredRoutes = remember(q) {
        if (q.isEmpty()) WorldExplorerData.routes
        else WorldExplorerData.routes.filter {
            it.title.lowercase().contains(q) || it.figure.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }
    val filteredEras = remember(q) {
        if (q.isEmpty()) WorldExplorerData.timelineEras
        else WorldExplorerData.timelineEras.filter {
            it.title.lowercase().contains(q) || it.eraLabel.lowercase().contains(q) ||
                it.summary.lowercase().contains(q) || it.people.any { p -> p.lowercase().contains(q) }
        }
    }
    val filteredKings = remember(q, kingsFilter) {
        WorldExplorerData.otKings.filter { k ->
            (kingsFilter == "ALL" || k.kingdom == kingsFilter) &&
                (q.isEmpty() || k.name.lowercase().contains(q) || k.keyEvent.lowercase().contains(q) || k.prophets.lowercase().contains(q))
        }
    }
    val filteredRelations = remember(q) {
        if (q.isEmpty()) WorldExplorerData.characterRelations
        else WorldExplorerData.characterRelations.filter {
            it.personA.lowercase().contains(q) || it.personB.lowercase().contains(q) ||
                it.relationType.lowercase().contains(q) || it.summary.lowercase().contains(q)
        }
    }
    val filteredProphecies = remember(q) {
        if (q.isEmpty()) WorldExplorerData.prophecies
        else WorldExplorerData.prophecies.filter {
            it.title.lowercase().contains(q) || it.theme.lowercase().contains(q) ||
                it.otPromise.lowercase().contains(q) || it.ntCitationNote.lowercase().contains(q)
        }
    }
    val filteredEvents = remember(q) {
        if (q.isEmpty()) WorldExplorerData.events
        else WorldExplorerData.events.filter {
            it.title.lowercase().contains(q) || it.summary.lowercase().contains(q) ||
                it.people.any { p -> p.lowercase().contains(q) }
        }
    }
    val intelHits = remember(searchQuery, kindFilter) {
        ScriptureIntelligenceEngine.search(searchQuery, kindFilter, limit = 30)
    }
    val filteredBooks = remember(q, testamentFilter) {
        BookIntroductionsData.all.filter { b ->
            (testamentFilter == "ALL" || b.testament == testamentFilter) &&
                (q.isEmpty() || b.bookName.lowercase().contains(q) || b.coreTheme.lowercase().contains(q) || b.division.lowercase().contains(q))
        }
    }

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Icon-Rich Exploration Dashboard Tabs (11 Interactive Tools)
        item(key = "world_tabs") {
            LazyRow(state = tabRowState, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WorldExplorerTab.entries) { tab ->
                    val selected = subTab == tab
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(tokens.radius.pill))
                            .background(if (selected) colors.primaryAccent else colors.surfaceElevated)
                            .clickable(role = Role.Tab) {
                                subTab = tab
                                searchQuery = ""
                            }
                            .padding(horizontal = 13.dp, vertical = 8.dp)
                            .testTag("world_tab_${tab.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (selected) colors.onPrimaryAccent else colors.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                            color = if (selected) colors.onPrimaryAccent else colors.textPrimary
                        )
                    }
                }
            }
        }

        // Honest Offline & Source Transparency Notice
        item(key = "world_disclaimer") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                Text(
                    text = "Offline Biblical World Explorer · Cached locally with historical sources, approximate dates, and uncertain reconstructions explicitly labeled separate from Scripture.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }

        // Unified Search Bar
        if (subTab != WorldExplorerTab.TREES && subTab != WorldExplorerTab.DIAGRAMS) {
            item(key = "world_search") {
                NeumorphicInput(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search ${subTab.label.lowercase()}...",
                    leadingIcon = Icons.Rounded.Search,
                    singleLine = true,
                    testTag = "world_search_input"
                )
            }
        }

        when (subTab) {
            WorldExplorerTab.MAP -> {
                item(key = "atlas_map_canvas") {
                    BiblicalMapCanvas(
                        places = filteredPlaces,
                        selectedPlace = selectedPlace,
                        activeRoute = activeRoute,
                        onSelectPlace = { place ->
                            selectedPlace = place
                            placeModalTarget = place
                        }
                    )
                }
                item(key = "atlas_route_overlay_chips") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("OVERLAY JOURNEY ROUTE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.textTertiary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                StudyPillChip(label = "None", selected = activeRoute == null, onClick = { activeRoute = null })
                            }
                            items(WorldExplorerData.routes, key = { it.id }) { route ->
                                StudyPillChip(
                                    label = route.title.substringBefore(" ("),
                                    selected = activeRoute?.id == route.id,
                                    onClick = { activeRoute = route },
                                    testTag = "map_route_${route.id}"
                                )
                            }
                        }
                    }
                }
                items(filteredPlaces, key = { it.id }) { place ->
                    NeumorphicCard(
                        elevation = if (selectedPlace?.id == place.id) OriaElevation.SOFT else OriaElevation.SUBTLE,
                        accentRim = selectedPlace?.id == place.id,
                        onClick = {
                            selectedPlace = place
                            placeModalTarget = place
                        },
                        testTag = "place_card_${place.id}"
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Place, contentDescription = null, tint = if (place.isLocationUncertain) colors.secondaryAccent else colors.primaryAccent, modifier = Modifier.size(16.dp))
                                Text(place.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                            }
                            Text(place.region.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                        }
                        Text("${place.modernName} · ${place.period}", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                        Text(place.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary, maxLines = 2)
                        if (place.isLocationUncertain) {
                            Text("Approx. location: ${place.uncertaintyNote}", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = colors.secondaryAccent)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        WorldCitationRow(place.citations, onOpenPassage)
                    }
                }
            }

            WorldExplorerTab.JOURNEYS -> {
                item(key = "journeys_map_preview") {
                    BiblicalMapCanvas(
                        places = WorldExplorerData.places,
                        selectedPlace = selectedPlace,
                        activeRoute = activeRoute ?: filteredRoutes.firstOrNull(),
                        onSelectPlace = { place ->
                            selectedPlace = place
                            placeModalTarget = place
                        }
                    )
                }
                items(filteredRoutes, key = { it.id }) { route ->
                    val isSelected = activeRoute?.id == route.id
                    NeumorphicCard(
                        elevation = OriaElevation.SOFT,
                        accentRim = isSelected || route.isReconstructionUncertain,
                        onClick = { activeRoute = route },
                        testTag = "journey_card_${route.id}"
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Route, contentDescription = null, tint = if (route.isReconstructionUncertain) colors.secondaryAccent else colors.primaryAccent, modifier = Modifier.size(16.dp))
                                Text("${route.figure} · ${route.periodLabel}".uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                            }
                            if (route.isReconstructionUncertain) {
                                Text("Uncertain Route", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.secondaryAccent)
                            }
                        }
                        Text(route.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                        Text(route.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        Text("Note: ${route.uncertaintyNote} · Source: ${route.source}", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = colors.textTertiary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            route.waypoints.forEachIndexed { idx, stop ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(tokens.radius.sm))
                                        .background(colors.surfacePressed.copy(alpha = 0.65f))
                                        .clickable(role = Role.Button) {
                                            activeRoute = route
                                            selectedPlace = WorldExplorerData.placeById[stop.placeId]
                                            onOpenPassage(stop.citation.usfmCode, stop.citation.chapter, stop.citation.verse)
                                        }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${idx + 1}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(stop.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                                        Text("${stop.note} · ${stop.citation.label}", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                    }
                                    if (stop.isUncertain) {
                                        Text("Approx.", style = MaterialTheme.typography.labelSmall, color = colors.secondaryAccent)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            WorldExplorerTab.DIAGRAMS -> bibleDiagramsItems(onOpenPassage)

            WorldExplorerTab.TIMELINE -> timelineEraItems(filteredEras, { eventModalTarget = it }, onOpenPassage)

            WorldExplorerTab.KINGS -> otKingsItems(filteredKings, kingsFilter, { kingsFilter = it }, onOpenPassage)

            WorldExplorerTab.TREES -> familyTreeItems(WorldExplorerData.familyTrees, selectedTreeId, { selectedTreeId = it }, onOpenPassage)

            WorldExplorerTab.RELATIONS -> characterRelationItems(filteredRelations, onOpenPassage)

            WorldExplorerTab.PROPHECIES -> prophecyItems(filteredProphecies, onOpenPassage)

            WorldExplorerTab.EVENTS -> eventConnectionItems(
                events = filteredEvents,
                onSelectEvent = { eventModalTarget = it },
                onSelectPlace = { placeModalTarget = it },
                onOpenPassage = onOpenPassage
            )

            WorldExplorerTab.BOOKS -> {
                item(key = "books_testament_filter") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL" to "All 66", "OT" to "Old (39)", "NT" to "New (27)").forEach { (k, lbl) ->
                            StudyPillChip(label = lbl, selected = testamentFilter == k, onClick = { testamentFilter = k })
                        }
                    }
                }
                items(filteredBooks, key = { it.usfmCode }) { book ->
                    NeumorphicCard(elevation = OriaElevation.SUBTLE, onClick = { selectedBook = book }, testTag = "book_intro_${book.usfmCode.lowercase()}") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${book.testament} · ${book.division}".uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                            if (book.isDateDisputed) {
                                Text("Date/Author Debated", style = MaterialTheme.typography.labelSmall, color = colors.secondaryAccent)
                            }
                        }
                        Text(book.bookName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                        Text(book.coreTheme, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        Text("Date: ${book.approxDate}", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                    }
                }
            }

            WorldExplorerTab.GRAPH -> {
                item(key = "intel_kind_filter") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            StudyPillChip(label = "All (${ScriptureIntelligenceEngine.allNodes.size})", selected = kindFilter == null, onClick = { kindFilter = null })
                        }
                        items(
                            listOf(
                                KnowledgeNodeKind.PERSON, KnowledgeNodeKind.PLACE, KnowledgeNodeKind.THEME,
                                KnowledgeNodeKind.WORD, KnowledgeNodeKind.MIRACLE, KnowledgeNodeKind.PARABLE,
                                KnowledgeNodeKind.PROPHECY, KnowledgeNodeKind.TIMELINE
                            )
                        ) { kind ->
                            StudyPillChip(label = kind.label, selected = kindFilter == kind, onClick = { kindFilter = if (kindFilter == kind) null else kind })
                        }
                    }
                }
                items(intelHits, key = { it.node.id }) { hit ->
                    val node = hit.node
                    NeumorphicCard(elevation = OriaElevation.SUBTLE, onClick = { selectedNode = node }, testTag = "intel_node_${node.id}") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(node.kind.label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                            if (node.isUncertainOrDisputed) {
                                Text("Approx. / Debated", style = MaterialTheme.typography.labelSmall, color = colors.secondaryAccent)
                            }
                        }
                        Text(node.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                        Text(node.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary, maxLines = 3)
                        if (node.citations.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            WorldCitationRow(node.citations.take(4), onOpenPassage)
                        }
                    }
                }
            }
        }
    }

    // Place Detail Modal
    placeModalTarget?.let { place ->
        val relatedEvents = remember(place.id) { WorldExplorerData.events.filter { it.placeId == place.id } }
        NeumorphicBottomSheet(
            title = place.name,
            subtitle = "${place.region} · ${place.modernName} · ${String.format("%.2f°N, %.2f°E", place.lat, place.lon)}",
            onDismissRequest = { placeModalTarget = null }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(place.summary, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                if (place.isLocationUncertain) {
                    Text("Geographical note: ${place.uncertaintyNote}", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = colors.secondaryAccent)
                }
                Text("Period: ${place.period} · Source: ${place.source}", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                if (place.citations.isNotEmpty()) {
                    WorldCitationRow(place.citations) { usfm, ch, v ->
                        placeModalTarget = null
                        onOpenPassage(usfm, ch, v)
                    }
                }
                if (relatedEvents.isNotEmpty()) {
                    Text("HISTORICAL EVENTS HERE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        relatedEvents.forEach { ev ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(tokens.radius.pill))
                                    .background(colors.primaryAccentSoft)
                                    .clickable(role = Role.Button) {
                                        placeModalTarget = null
                                        eventModalTarget = ev
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(ev.title, style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                            }
                        }
                    }
                }
            }
        }
    }

    // Historical Event Connection Modal
    eventModalTarget?.let { ev ->
        val place = WorldExplorerData.placeById[ev.placeId]
        val linked = remember(ev.id) { ev.relatedEventIds.mapNotNull { WorldExplorerData.eventById[it] } }
        NeumorphicBottomSheet(
            title = ev.title,
            subtitle = "${ev.approxDate}${if (place != null) " · ${place.name}" else ""}",
            onDismissRequest = { eventModalTarget = null }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(ev.summary, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                Text("People: ${ev.people.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                Text("Note: ${ev.uncertaintyNote}", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = if (ev.isDisputed) colors.secondaryAccent else colors.textTertiary)
                Text("Source: ${ev.source}", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                if (ev.citations.isNotEmpty()) {
                    WorldCitationRow(ev.citations) { usfm, ch, v ->
                        eventModalTarget = null
                        onOpenPassage(usfm, ch, v)
                    }
                }
                if (linked.isNotEmpty()) {
                    Text("CONNECTED EVENTS (${linked.size})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        linked.forEach { target ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(tokens.radius.pill))
                                    .background(colors.primaryAccentSoft)
                                    .clickable(role = Role.Button) { eventModalTarget = target }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(target.title, style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                            }
                        }
                    }
                }
            }
        }
    }

    // Knowledge Node Modal
    selectedNode?.let { node ->
        val related = remember(node.id) { ScriptureIntelligenceEngine.findRelated(node, limit = 8) }
        NeumorphicBottomSheet(title = node.title, subtitle = "${node.kind.label} · ${node.subtitle}", onDismissRequest = { selectedNode = null }) {
            Text(node.summary, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
            if (node.citations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                WorldCitationRow(node.citations) { usfm, ch, v -> selectedNode = null; onOpenPassage(usfm, ch, v) }
            }
            if (related.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    related.forEach { rel ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(tokens.radius.pill))
                                .background(colors.primaryAccentSoft)
                                .clickable(role = Role.Button) { selectedNode = rel }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) { Text("${rel.kind.label}: ${rel.title}", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent) }
                    }
                }
            }
        }
    }

    // Book Introduction Modal
    selectedBook?.let { book ->
        NeumorphicBottomSheet(title = book.bookName, subtitle = "${book.testament} · ${book.division} · ${book.literaryStyle}", onDismissRequest = { selectedBook = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(book.coreTheme, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                Text("Authorship: ${book.authorshipTradition}", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                Text("Date: ${book.approxDate}", style = MaterialTheme.typography.bodySmall, color = if (book.isDateDisputed) colors.secondaryAccent else colors.textSecondary)
                Text(book.reflectionQuestion, style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic), color = colors.primaryAccent)
                if (book.keyCitations.isNotEmpty()) {
                    WorldCitationRow(book.keyCitations) { usfm, ch, v -> selectedBook = null; onOpenPassage(usfm, ch, v) }
                }
            }
        }
    }
}

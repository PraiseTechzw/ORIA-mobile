package com.example.ui.study

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicCard
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.domain.reference.BiblicalPlace
import com.example.domain.reference.CharacterRelation
import com.example.domain.reference.FamilyTreeBranch
import com.example.domain.reference.HistoricalEventRecord
import com.example.domain.reference.OtKingEntry
import com.example.domain.reference.ProphecyFulfilmentItem
import com.example.domain.reference.RefCitation
import com.example.domain.reference.TimelineEra
import com.example.domain.reference.WorldExplorerData

/**
 * Modular LazyColumn sections for ORIA's Biblical World Explorer:
 * Timelines, OT Kings, Family Trees, Character Relationships, Prophecy Fulfilment, and Event Connections.
 */

fun LazyListScope.timelineEraItems(
    eras: List<TimelineEra>,
    onSelectEraEvents: (HistoricalEventRecord) -> Unit,
    onOpenPassage: (String, Int, Int) -> Unit
) {
    items(eras, key = { it.id }) { era ->
        val tokens = OriaTheme.tokens
        val colors = tokens.colors
        NeumorphicCard(
            elevation = OriaElevation.SOFT,
            accentRim = era.isDisputed,
            onClick = {
                val firstEv = era.relatedEventIds.firstOrNull()?.let { WorldExplorerData.eventById[it] }
                if (firstEv != null) onSelectEraEvents(firstEv)
            },
            testTag = "timeline_era_${era.id}"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Timeline, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(16.dp))
                    Text(
                        text = era.eraLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(tokens.radius.pill))
                        .background(if (era.isDisputed) colors.secondaryAccent.copy(alpha = 0.16f) else colors.primaryAccentSoft)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = era.approxDate,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (era.isDisputed) colors.secondaryAccent else colors.primaryAccent
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(era.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
            Text(era.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            if (era.disputedNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${if (era.isDisputed) "Debated chronology: " else "Anchor: "}${era.disputedNote}",
                    style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                    color = if (era.isDisputed) colors.secondaryAccent else colors.textTertiary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Source: ${era.source}", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            if (era.citations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                WorldCitationRow(era.citations, onOpenPassage)
            }
        }
    }
}

fun LazyListScope.otKingsItems(
    kings: List<OtKingEntry>,
    selectedKingdom: String,
    onSelectKingdom: (String) -> Unit,
    onOpenPassage: (String, Int, Int) -> Unit
) {
    item(key = "kings_filter") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ALL" to "All (${WorldExplorerData.otKings.size})", "United" to "United", "Judah" to "Judah (S)", "Israel" to "Israel (N)").forEach { (k, label) ->
                StudyPillChip(
                    label = label,
                    selected = selectedKingdom == k,
                    onClick = { onSelectKingdom(k) },
                    testTag = "kings_filter_$k"
                )
            }
        }
    }
    items(kings, key = { it.id }) { king ->
        val tokens = OriaTheme.tokens
        val colors = tokens.colors
        val barFraction = (king.reignYears / 55f).coerceIn(0.08f, 1f)
        val badgeColor = when {
            king.evaluation.startsWith("Faithful") -> colors.success
            king.evaluation.startsWith("Mixed") -> colors.secondaryAccent
            else -> colors.error
        }
        NeumorphicCard(elevation = OriaElevation.SUBTLE, testTag = "king_card_${king.id}") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.MilitaryTech, contentDescription = null, tint = badgeColor, modifier = Modifier.size(16.dp))
                    Text("${king.kingdom} · ${king.reignDates}".uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                }
                Text(king.evaluation, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = badgeColor)
            }
            Text("${king.name} (${king.reignYears} yrs)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
            // Animated visual reign length timeline bar
            var barShown by remember(king.id) { mutableStateOf(false) }
            LaunchedEffect(king.id) { barShown = true }
            val animatedBar by animateFloatAsState(
                targetValue = if (barShown) barFraction else 0.02f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                label = "king_reign_bar"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .padding(vertical = 0.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.divider)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedBar)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(badgeColor)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(king.keyEvent, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            Text("Prophets: ${king.prophets} · Source: ${king.source}", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            if (king.citations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                WorldCitationRow(king.citations, onOpenPassage)
            }
        }
    }
}

fun LazyListScope.familyTreeItems(
    branches: List<FamilyTreeBranch>,
    selectedBranchId: String,
    onSelectBranch: (String) -> Unit,
    onOpenPassage: (String, Int, Int) -> Unit
) {
    item(key = "family_tree_selector") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(branches, key = { it.id }) { branch ->
                StudyPillChip(
                    label = branch.title,
                    selected = branch.id == selectedBranchId,
                    onClick = { onSelectBranch(branch.id) },
                    testTag = "tree_chip_${branch.id}"
                )
            }
        }
    }
    val active = branches.firstOrNull { it.id == selectedBranchId } ?: branches.firstOrNull()
    if (active != null) {
        item(key = "tree_header_${active.id}") {
            val colors = OriaTheme.colors
            NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(20.dp))
                    Text(active.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                }
                Text(active.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                Text("${active.note} · Source: ${active.source}", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = colors.secondaryAccent)
            }
        }
        items(active.members, key = { it.id }) { member ->
            val tokens = OriaTheme.tokens
            val colors = tokens.colors
            val indent = (member.generation * 18).dp
            Row(modifier = Modifier.fillMaxWidth().padding(start = indent), verticalAlignment = Alignment.Top) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 14.dp, end = 8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (member.generation == 0) colors.primaryAccent else colors.secondaryAccent)
                    )
                    Box(modifier = Modifier.width(2.dp).height(44.dp).background(colors.divider))
                }
                NeumorphicCard(elevation = OriaElevation.SUBTLE, modifier = Modifier.weight(1f), testTag = "tree_member_${member.id}") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(member.relationshipToParent.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                        Text("Gen ${member.generation + 1} · ${member.role}", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                    }
                    Text(member.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                    Text(member.note, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    WorldCitationRow(member.citations, onOpenPassage)
                }
            }
        }
    }
}

fun LazyListScope.characterRelationItems(
    relations: List<CharacterRelation>,
    onOpenPassage: (String, Int, Int) -> Unit
) {
    items(relations, key = { it.id }) { rel ->
        val colors = OriaTheme.colors
        NeumorphicCard(elevation = OriaElevation.SUBTLE, testTag = "relation_${rel.id}") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.People, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(16.dp))
                    Text("${rel.personA} ↔ ${rel.personB}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                }
                Text(rel.era, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            }
            Text(rel.relationType, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.secondaryAccent)
            Text(rel.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            WorldCitationRow(rel.citations, onOpenPassage)
        }
    }
}

fun LazyListScope.prophecyItems(
    prophecies: List<ProphecyFulfilmentItem>,
    onOpenPassage: (String, Int, Int) -> Unit
) {
    items(prophecies, key = { it.id }) { item ->
        val tokens = OriaTheme.tokens
        val colors = tokens.colors
        NeumorphicCard(elevation = OriaElevation.SOFT, testTag = "prophecy_${item.id}") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(16.dp))
                Text(item.theme.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
            }
            Text(item.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.sm, colors = colors, depth = 2.dp)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("OLD TESTAMENT PROMISE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.secondaryAccent)
                Text(item.otPromise, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                WorldCitationRow(item.otCitations, onOpenPassage)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.sm, colors = colors, depth = 2.dp)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("NEW TESTAMENT CITATION / FULFILMENT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                Text(item.ntCitationNote, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                WorldCitationRow(item.ntCitations, onOpenPassage)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Perspective: ${item.interpretiveNote} · Source: ${item.source}", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = colors.textTertiary)
        }
    }
}

fun LazyListScope.eventConnectionItems(
    events: List<HistoricalEventRecord>,
    onSelectEvent: (HistoricalEventRecord) -> Unit,
    onSelectPlace: (BiblicalPlace) -> Unit,
    onOpenPassage: (String, Int, Int) -> Unit
) {
    items(events, key = { it.id }) { ev ->
        val colors = OriaTheme.colors
        val place = WorldExplorerData.placeById[ev.placeId]
        NeumorphicCard(
            elevation = OriaElevation.SUBTLE,
            accentRim = ev.isDisputed,
            onClick = { onSelectEvent(ev) },
            testTag = "event_card_${ev.id}"
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.EventNote, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(16.dp))
                    Text(ev.approxDate, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (ev.isDisputed) colors.secondaryAccent else colors.primaryAccent)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Hub, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(13.dp))
                    Text("${ev.relatedEventIds.size} links", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                }
            }
            Text(ev.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
            Text(ev.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (place != null) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(role = Role.Button) { onSelectPlace(place) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Place, contentDescription = null, tint = colors.secondaryAccent, modifier = Modifier.size(14.dp))
                        Text(place.name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.secondaryAccent)
                    }
                }
                Text("People: ${ev.people.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            WorldCitationRow(ev.citations, onOpenPassage)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorldCitationRow(
    citations: List<RefCitation>,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        citations.forEach { cite ->
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .defaultMinSize(minHeight = 32.dp)
                    .clip(RoundedCornerShape(tokens.radius.pill))
                    .background(colors.primaryAccentSoft)
                    .border(1.dp, colors.primaryAccent.copy(alpha = 0.25f), RoundedCornerShape(tokens.radius.pill))
                    .clickable(role = Role.Button) {
                        onOpenPassage(cite.usfmCode, cite.chapter, cite.verse)
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Outlined.AutoStories, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(13.dp))
                Text(cite.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), color = colors.primaryAccent)
            }
        }
    }
}

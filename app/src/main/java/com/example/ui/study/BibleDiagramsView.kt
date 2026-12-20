package com.example.ui.study

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Place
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicCard
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.domain.reference.BibleDiagramsData
import com.example.domain.reference.CanonDivisionEntry
import com.example.domain.reference.CovenantNode
import com.example.domain.reference.CrossRefArcEntry
import com.example.domain.reference.KingdomSpan
import com.example.domain.reference.NtWritingPoint
import com.example.domain.reference.SanctuaryStation
import kotlin.math.hypot

/**
 * 6 interactive, 100% offline, animated Compose Canvas Bible visualizations under World Explorer.
 */
fun LazyListScope.bibleDiagramsItems(
    onOpenPassage: (String, Int, Int) -> Unit
) {
    item(key = "diagram_canon_structure") {
        CanonStructureDiagramCard(onOpenPassage = onOpenPassage)
    }
    item(key = "diagram_crossref_arcs") {
        CrossRefArcDiagramCard(onOpenPassage = onOpenPassage)
    }
    item(key = "diagram_dual_kingdoms") {
        DualKingdomsSwimlaneCard(onOpenPassage = onOpenPassage)
    }
    item(key = "diagram_covenants") {
        CovenantProgressionCard(onOpenPassage = onOpenPassage)
    }
    item(key = "diagram_tabernacle") {
        TabernacleFloorplanCard(onOpenPassage = onOpenPassage)
    }
    item(key = "diagram_nt_timeline") {
        NtWritingsTimelineCard(onOpenPassage = onOpenPassage)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CanonStructureDiagramCard(onOpenPassage: (String, Int, Int) -> Unit) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var selected by remember { mutableStateOf<CanonDivisionEntry>(BibleDiagramsData.canonDivisions.first()) }
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(Unit) { sweep.animateTo(1f, tween(850, easing = FastOutSlowInEasing)) }

    val palette = listOf(
        colors.primaryAccent,
        colors.secondaryAccent,
        Color(0xFF4A7C59),
        Color(0xFF7D5BA6),
        Color(0xFFC2714F),
        Color(0xFF3E6C84),
        Color(0xFF5D8AA8),
        Color(0xFF8C6D46),
        Color(0xFF6B8E6E),
        Color(0xFF9B4F5F)
    )

    NeumorphicCard(elevation = OriaElevation.SOFT, testTag = "diagram_canon_card") {
        DiagramHeader(Icons.Rounded.BarChart, "CANON STRUCTURE · 66 BOOKS", "Old (39) & New (27) Testament Divisions")
        Spacer(modifier = Modifier.height(8.dp))

        // Animated Proportional Stacked Horizontal Bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(tokens.radius.sm))
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        var xCursor = 0f
                        val total = 66f
                        for ((idx, div) in BibleDiagramsData.canonDivisions.withIndex()) {
                            val w = (div.bookCount / total) * size.width
                            if (tap.x in xCursor..(xCursor + w)) {
                                selected = div
                                break
                            }
                            xCursor += w
                        }
                    }
                }
        ) {
            var x = 0f
            val total = 66f
            val drawnWidth = size.width * sweep.value
            BibleDiagramsData.canonDivisions.forEachIndexed { idx, div ->
                val segW = (div.bookCount / total) * drawnWidth
                val isSel = selected.id == div.id
                drawRect(
                    color = if (isSel) palette[idx % palette.size] else palette[idx % palette.size].copy(alpha = 0.65f),
                    topLeft = Offset(x, if (isSel) 0f else 4f),
                    size = Size((segW - 1.5f).coerceAtLeast(1f), if (isSel) size.height else size.height - 8f)
                )
                x += segW
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BibleDiagramsData.canonDivisions.forEachIndexed { idx, div ->
                val isSel = selected.id == div.id
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(tokens.radius.pill))
                        .background(if (isSel) palette[idx % palette.size].copy(alpha = 0.22f) else colors.surfacePressed)
                        .clickable(role = Role.Button) { selected = div }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${div.name} (${div.bookCount})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium),
                        color = if (isSel) colors.textPrimary else colors.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicInset(cornerRadius = tokens.radius.sm, colors = colors, depth = 2.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("${selected.testament} · ${selected.rangeLabel}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
            Text(selected.summary, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            WorldCitationRow(listOf(selected.sampleCitation), onOpenPassage)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CrossRefArcDiagramCard(onOpenPassage: (String, Int, Int) -> Unit) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val isDark = colors.background.luminance() < 0.5f
    var selected by remember { mutableStateOf(BibleDiagramsData.crossRefArcs.first()) }
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }

    NeumorphicCard(elevation = OriaElevation.SOFT, testTag = "diagram_arcs_card") {
        DiagramHeader(Icons.Rounded.Hub, "CROSS-REFERENCE RIBBON", "Genesis → Revelation Promise Arcs (Tap to Inspect)")
        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        var best = BibleDiagramsData.crossRefArcs.first()
                        var bestDist = Float.MAX_VALUE
                        val baseY = size.height - 14f
                        BibleDiagramsData.crossRefArcs.forEach { arc ->
                            val x1 = (arc.fromBookIndex / 65f) * size.width
                            val x2 = (arc.toBookIndex / 65f) * size.width
                            val midX = (x1 + x2) / 2f
                            val arcH = ((x2 - x1) / size.width).coerceIn(0.25f, 1f) * (baseY - 12f)
                            val d = hypot(tap.x - midX, tap.y - (baseY - arcH * 0.55f))
                            if (d < bestDist) {
                                bestDist = d
                                best = arc
                            }
                        }
                        selected = best
                    }
                }
        ) {
            val baseY = size.height - 12f
            // Baseline representing all 66 books (OT 0..38, NT 39..65)
            val otEndX = (38.5f / 65f) * size.width
            drawLine(colors.secondaryAccent.copy(alpha = 0.65f), Offset(0f, baseY), Offset(otEndX, baseY), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(colors.primaryAccent.copy(alpha = 0.8f), Offset(otEndX + 3f, baseY), Offset(size.width, baseY), strokeWidth = 5f, cap = StrokeCap.Round)

            // Draw OT→NT Curved Arcs
            BibleDiagramsData.crossRefArcs.forEachIndexed { idx, arc ->
                val isSel = arc.id == selected.id
                val x1 = (arc.fromBookIndex / 65f) * size.width
                val x2 = (arc.toBookIndex / 65f) * size.width
                val span = ((x2 - x1) / size.width).coerceIn(0.2f, 1f)
                val ctrlY = baseY - (span * (baseY - 6f) * 1.45f * reveal.value)
                val path = Path().apply {
                    moveTo(x1, baseY)
                    quadraticTo((x1 + x2) / 2f, ctrlY, x2, baseY)
                }
                val arcColor = when {
                    isSel -> colors.primaryAccent
                    idx % 2 == 0 -> if (isDark) Color(0xFFD9B266).copy(alpha = 0.34f) else colors.secondaryAccent.copy(alpha = 0.32f)
                    else -> colors.primaryAccent.copy(alpha = 0.25f)
                }
                drawPath(
                    path = path,
                    color = arcColor,
                    style = Stroke(width = if (isSel) 4.2f else 1.7f, cap = StrokeCap.Round)
                )
                if (isSel) {
                    drawCircle(colors.secondaryAccent, radius = 5f, center = Offset(x1, baseY))
                    drawCircle(colors.primaryAccent, radius = 5f, center = Offset(x2, baseY))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Gen 1 (OT: 39 books)", style = MaterialTheme.typography.labelSmall, color = colors.secondaryAccent)
            Text("NT: 27 books · Rev 22", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
        }
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BibleDiagramsData.crossRefArcs.forEach { arc ->
                val isSel = arc.id == selected.id
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(tokens.radius.pill))
                        .background(if (isSel) colors.primaryAccentSoft else colors.surfacePressed)
                        .clickable(role = Role.Button) { selected = arc }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = arc.theme,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal),
                        color = if (isSel) colors.primaryAccent else colors.textSecondary
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicInset(cornerRadius = tokens.radius.sm, colors = colors, depth = 2.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("${selected.fromLabel}  ⟶  ${selected.toLabel} · ${selected.theme}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
            Text(selected.explanation, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            WorldCitationRow(listOf(selected.fromCitation, selected.toCitation), onOpenPassage)
        }
    }
}

@Composable
private fun DualKingdomsSwimlaneCard(onOpenPassage: (String, Int, Int) -> Unit) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var selected by remember { mutableStateOf(BibleDiagramsData.kingdomSpans.first()) }
    val grow = remember { Animatable(0f) }
    LaunchedEffect(Unit) { grow.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }

    NeumorphicCard(elevation = OriaElevation.SOFT, testTag = "diagram_kingdoms_card") {
        DiagramHeader(Icons.Rounded.Timeline, "DUAL-TRACK CHRONOLOGY", "United → Israel (N) & Judah (S) · 1050–586 BCE")
        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                .padding(horizontal = 10.dp, vertical = 12.dp)
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val minY = 580f
                        val maxY = 1060f
                        val year = maxY - (tap.x / size.width) * (maxY - minY)
                        val track = when {
                            tap.y < size.height * 0.34f -> "United"
                            tap.y < size.height * 0.67f -> "Israel"
                            else -> "Judah"
                        }
                        BibleDiagramsData.kingdomSpans
                            .firstOrNull { it.track == track && year in it.endYearBce.toFloat()..it.startYearBce.toFloat() }
                            ?.let { selected = it }
                    }
                }
        ) {
            val minY = 580f
            val maxY = 1060f
            fun xFor(yearBce: Int): Float = ((maxY - yearBce) / (maxY - minY)) * size.width
            val rowH = size.height / 3f

            BibleDiagramsData.kingdomSpans.forEach { span ->
                val yTop = when (span.track) {
                    "United" -> 4f
                    "Israel" -> rowH + 4f
                    else -> rowH * 2f + 4f
                }
                val x1 = xFor(span.startYearBce)
                val fullW = (xFor(span.endYearBce) - x1).coerceAtLeast(8f)
                val barColor = when (span.track) {
                    "United" -> colors.primaryAccent
                    "Israel" -> colors.secondaryAccent
                    else -> Color(0xFF4A7C59)
                }
                val isSel = selected.id == span.id
                drawRoundRect(
                    color = if (isSel) barColor else barColor.copy(alpha = 0.62f),
                    topLeft = Offset(x1, yTop),
                    size = Size(fullW * grow.value, rowH - 10f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
            // Fall of Samaria (722 BCE) & Fall of Jerusalem (586 BCE) marker lines
            val assyriaX = xFor(722)
            drawLine(colors.error.copy(alpha = 0.6f), Offset(assyriaX, rowH), Offset(assyriaX, rowH * 2f), strokeWidth = 2.5f)
            val babylonX = xFor(586)
            drawLine(colors.error.copy(alpha = 0.7f), Offset(babylonX, rowH * 2f), Offset(babylonX, size.height), strokeWidth = 2.5f)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("1050 BCE", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            Text("930 Division · 722 Assyria · 586 Babylon", style = MaterialTheme.typography.labelSmall, color = colors.error)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicInset(cornerRadius = tokens.radius.sm, colors = colors, depth = 2.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("${selected.track.uppercase()} · ${selected.label} (${selected.startYearBce}–${selected.endYearBce} BCE)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
            Text(selected.note, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            WorldCitationRow(listOf(selected.citation), onOpenPassage)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CovenantProgressionCard(onOpenPassage: (String, Int, Int) -> Unit) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var selected by remember { mutableStateOf<CovenantNode>(BibleDiagramsData.covenants.first()) }

    NeumorphicCard(elevation = OriaElevation.SOFT, testTag = "diagram_covenants_card") {
        DiagramHeader(Icons.Rounded.AccountTree, "REDEMPTIVE COVENANTS", "Six Unfolding Promises Across Scripture")
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BibleDiagramsData.covenants.forEach { cov ->
                val isSel = cov.id == selected.id
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(tokens.radius.md))
                            .background(if (isSel) colors.primaryAccent else colors.surfacePressed)
                            .clickable(role = Role.Button) { selected = cov }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "${cov.order}. ${cov.title}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSel) colors.onPrimaryAccent else colors.textPrimary
                        )
                    }
                    if (cov.order < BibleDiagramsData.covenants.size) {
                        Text("→", style = MaterialTheme.typography.labelSmall, color = colors.secondaryAccent)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicInset(cornerRadius = tokens.radius.sm, colors = colors, depth = 2.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("${selected.title} · ${selected.figure} (${selected.approxEra})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
            Text("Sign: ${selected.sign}", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = colors.secondaryAccent)
            Text(selected.promise, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            WorldCitationRow(listOf(selected.citation), onOpenPassage)
        }
    }
}

@Composable
private fun TabernacleFloorplanCard(onOpenPassage: (String, Int, Int) -> Unit) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var selected by remember { mutableStateOf<SanctuaryStation>(BibleDiagramsData.sanctuaryStations.last()) }

    NeumorphicCard(elevation = OriaElevation.SOFT, testTag = "diagram_tabernacle_card") {
        DiagramHeader(Icons.Rounded.Place, "SANCTUARY FLOORPLAN", "Tabernacle Layout (Tap Any Furnishing)")
        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                .padding(12.dp)
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        var best = selected
                        var bestDist = Float.MAX_VALUE
                        BibleDiagramsData.sanctuaryStations.forEach { st ->
                            val sx = st.xFraction * size.width
                            val sy = st.yFraction * size.height
                            val d = hypot(tap.x - sx, tap.y - sy)
                            if (d < bestDist) {
                                bestDist = d
                                best = st
                            }
                        }
                        selected = best
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            // Outer Courtyard
            drawRoundRect(
                color = colors.divider,
                topLeft = Offset(0f, 0f),
                size = Size(w * 0.94f, h),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 3f)
            )
            // Tent Structure (Holy Place + Most Holy Place)
            drawRoundRect(
                color = colors.primaryAccent.copy(alpha = 0.14f),
                topLeft = Offset(w * 0.04f, h * 0.14f),
                size = Size(w * 0.42f, h * 0.72f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = colors.primaryAccent.copy(alpha = 0.55f),
                topLeft = Offset(w * 0.04f, h * 0.14f),
                size = Size(w * 0.42f, h * 0.72f),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 2.5f)
            )
            // Veil Divider
            drawLine(
                color = colors.secondaryAccent,
                start = Offset(w * 0.20f, h * 0.14f),
                end = Offset(w * 0.20f, h * 0.86f),
                strokeWidth = 4f
            )

            // Interactive stations
            BibleDiagramsData.sanctuaryStations.forEach { st ->
                val center = Offset(st.xFraction * w, st.yFraction * h)
                val isSel = st.id == selected.id
                val col = when (st.zone) {
                    "Most Holy Place" -> colors.secondaryAccent
                    "Holy Place" -> colors.primaryAccent
                    else -> Color(0xFF8C6D46)
                }
                if (isSel) {
                    drawCircle(col.copy(alpha = 0.28f), radius = 18f, center = center)
                }
                drawCircle(Color.White, radius = if (isSel) 9.5f else 7.5f, center = center)
                drawCircle(col, radius = if (isSel) 7f else 5f, center = center)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("← West · Most Holy Place", style = MaterialTheme.typography.labelSmall, color = colors.secondaryAccent)
            Text("Outer Court · East Gate →", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicInset(cornerRadius = tokens.radius.sm, colors = colors, depth = 2.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("${selected.zone.uppercase()} · ${selected.name}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
            Text(selected.symbolism, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            WorldCitationRow(listOf(selected.citation), onOpenPassage)
        }
    }
}

@Composable
private fun NtWritingsTimelineCard(onOpenPassage: (String, Int, Int) -> Unit) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var selected by remember { mutableStateOf<NtWritingPoint>(BibleDiagramsData.ntWritings.first()) }
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(Unit) { sweep.animateTo(1f, tween(950, easing = FastOutSlowInEasing)) }

    NeumorphicCard(elevation = OriaElevation.SOFT, testTag = "diagram_nt_timeline_card") {
        DiagramHeader(Icons.AutoMirrored.Rounded.CompareArrows, "NT WRITINGS TIMELINE", "Approximate Composition Dates (c. 45–96 CE)")
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            BibleDiagramsData.ntWritings.forEach { pt ->
                val minYear = 44f
                val maxYear = 100f
                val startFrac = ((pt.yearCeStart - minYear) / (maxYear - minYear)).coerceIn(0f, 0.9f)
                val endFrac = ((pt.yearCeEnd - minYear) / (maxYear - minYear)).coerceIn(startFrac + 0.04f, 1f)
                val isSel = selected.id == pt.id
                val barCol = when (pt.group) {
                    "Pauline" -> colors.primaryAccent
                    "Gospels & Acts" -> Color(0xFF4A7C59)
                    "General" -> colors.secondaryAccent
                    else -> Color(0xFF9B4F5F)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSel) colors.primaryAccentSoft else Color.Transparent)
                        .clickable(role = Role.Button) { selected = pt }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = pt.title.removePrefix("Gospel of "),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium),
                        color = colors.textPrimary,
                        modifier = Modifier.weight(0.36f),
                        maxLines = 1
                    )
                    Canvas(modifier = Modifier.weight(0.64f).height(10.dp)) {
                        drawRoundRect(colors.divider.copy(alpha = 0.5f), cornerRadius = CornerRadius(5f, 5f))
                        val x = startFrac * size.width
                        val w = ((endFrac - startFrac) * size.width * sweep.value).coerceAtLeast(8f)
                        drawRoundRect(
                            color = barCol,
                            topLeft = Offset(x, 0f),
                            size = Size(w, size.height),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicInset(cornerRadius = tokens.radius.sm, colors = colors, depth = 2.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${selected.title} · c. ${selected.yearCeStart}–${selected.yearCeEnd} CE${if (selected.isDisputed) " (Debated)" else ""}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected.isDisputed) colors.secondaryAccent else colors.primaryAccent
            )
            Text(selected.note, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            WorldCitationRow(listOf(selected.citation), onOpenPassage)
        }
    }
}

@Composable
private fun DiagramHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, eyebrow: String, title: String) {
    val colors = OriaTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(16.dp))
            Text(eyebrow, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
        }
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
    }
}

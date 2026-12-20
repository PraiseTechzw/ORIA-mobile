package com.example.ui.study

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.domain.reference.BiblicalPlace
import com.example.domain.reference.BiblicalRoute
import com.example.domain.reference.WorldExplorerData
import kotlin.math.hypot

/**
 * Interactive, 100% offline vector cartographic map of the Ancient Near East & Eastern Mediterranean.
 * Supports pan, pinch-to-zoom, button zoom, marker tap selection, and animated route overlays.
 */
@Composable
fun BiblicalMapCanvas(
    places: List<BiblicalPlace>,
    selectedPlace: BiblicalPlace?,
    activeRoute: BiblicalRoute?,
    onSelectPlace: (BiblicalPlace) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val isDark = colors.background.luminance() < 0.5f
    val textMeasurer = rememberTextMeasurer()

    // Geographic bounding box covering Rome (12.5°E) to Ur (46.1°E), Sinai (28.5°N) to Rome (41.9°N)
    val minLon = 10.5
    val maxLon = 48.0
    val minLat = 26.5
    val maxLat = 43.8

    var scale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val pulseTransition = rememberInfiniteTransition(label = "map_marker_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse_radius"
    )
    val dashPhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 36f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "route_dash"
    )
    val travelerProgress by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6400, easing = LinearEasing), RepeatMode.Restart),
        label = "route_traveler"
    )
    val routeReveal = remember(activeRoute?.id) { Animatable(0f) }
    LaunchedEffect(activeRoute?.id) {
        if (activeRoute != null) {
            routeReveal.snapTo(0f)
            routeReveal.animateTo(1f, animationSpec = tween(950, easing = FastOutSlowInEasing))
        }
    }

    val seaTop = if (isDark) Color(0xFF1A2A38) else Color(0xFFCDE1EB)
    val seaBottom = if (isDark) Color(0xFF13202B) else Color(0xFFBDD6E4)
    val landFill = if (isDark) Color(0xFF2B2A26) else Color(0xFFEAE2D1)
    val landStroke = if (isDark) Color(0xFF474238) else Color(0xFFC4B69C)
    val riverColor = if (isDark) Color(0xFF3E6C84) else Color(0xFF7FAEC4)
    val gridColor = if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFF4A5F6B).copy(alpha = 0.12f)
    val regionLabelColor = if (isDark) Color(0xFFB5A992).copy(alpha = 0.58f) else Color(0xFF6B5D47).copy(alpha = 0.62f)
    val markerPrimary = colors.primaryAccent
    val markerUncertain = colors.secondaryAccent

    val routeStopIds = remember(activeRoute) {
        activeRoute?.waypoints?.map { it.placeId }?.toSet().orEmpty()
    }

    fun project(lat: Double, lon: Double, width: Float, height: Float): Offset {
        val nx = ((lon - minLon) / (maxLon - minLon)).toFloat()
        val ny = ((maxLat - lat) / (maxLat - minLat)).toFloat()
        val baseX = nx * width
        val baseY = ny * height
        val cx = width / 2f
        val cy = height / 2f
        return Offset(
            x = (baseX - cx) * scale + cx + panOffset.x,
            y = (baseY - cy) * scale + cy + panOffset.y
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(310.dp)
            .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 3.dp)
            .clip(RoundedCornerShape(tokens.radius.lg))
            .testTag("biblical_map_canvas")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1f, 4.2f)
                        scale = nextScale
                        val maxPanX = size.width * (nextScale - 1f) * 0.55f
                        val maxPanY = size.height * (nextScale - 1f) * 0.55f
                        panOffset = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                            y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                        )
                    }
                }
                .pointerInput(places, scale, panOffset) {
                    detectTapGestures { tap ->
                        var best: BiblicalPlace? = null
                        var bestDist = 42f
                        for (p in places) {
                            val pt = project(p.lat, p.lon, size.width.toFloat(), size.height.toFloat())
                            val d = hypot(tap.x - pt.x, tap.y - pt.y)
                            if (d < bestDist) {
                                bestDist = d
                                best = p
                            }
                        }
                        if (best != null) {
                            onSelectPlace(best)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // Sea background gradient
            drawRect(brush = Brush.verticalGradient(listOf(seaTop, seaBottom)))

            // Subtle lat/lon graticule
            for (lon in 15..45 step 5) {
                val p1 = project(maxLat, lon.toDouble(), w, h)
                val p2 = project(minLat, lon.toDouble(), w, h)
                drawLine(gridColor, p1, p2, strokeWidth = 1f)
            }
            for (lat in 28..42 step 4) {
                val p1 = project(lat.toDouble(), minLon, w, h)
                val p2 = project(lat.toDouble(), maxLon, w, h)
                drawLine(gridColor, p1, p2, strokeWidth = 1f)
            }

            fun drawLandPoly(coords: List<Pair<Double, Double>>) {
                val path = Path()
                coords.forEachIndexed { idx, (lat, lon) ->
                    val pt = project(lat, lon, w, h)
                    if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                }
                path.close()
                drawPath(path, color = landFill)
                drawPath(path, color = landStroke, style = Stroke(width = 1.6f, join = StrokeJoin.Round))
            }

            fun drawRiver(coords: List<Pair<Double, Double>>, widthPx: Float = 2.6f) {
                val path = Path()
                coords.forEachIndexed { idx, (lat, lon) ->
                    val pt = project(lat, lon, w, h)
                    if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                }
                drawPath(path, color = riverColor, style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }

            // Africa / Egypt / Sinai
            drawLandPoly(listOf(
                32.2 to 10.5, 32.8 to 12.0, 31.8 to 20.0, 31.6 to 25.0,
                31.5 to 30.0, 31.1 to 32.5, 31.3 to 34.3, 29.5 to 34.9,
                27.9 to 34.4, 29.9 to 32.5, 26.5 to 34.0, 26.5 to 10.5
            ))

            // Arabian / Levant / Mesopotamia mainland
            drawLandPoly(listOf(
                31.3 to 34.3, 33.1 to 35.1, 35.5 to 35.8, 36.8 to 36.1,
                36.5 to 41.0, 38.0 to 44.0, 37.0 to 48.0, 26.5 to 48.0,
                26.5 to 35.2, 29.5 to 34.9
            ))

            // Asia Minor (Anatolia)
            drawLandPoly(listOf(
                36.8 to 36.1, 36.2 to 32.5, 36.6 to 27.3, 38.4 to 26.3,
                40.3 to 26.5, 41.2 to 29.0, 42.0 to 35.0, 41.0 to 42.0,
                37.0 to 44.0, 36.5 to 38.0
            ))

            // Greece / Balkans
            drawLandPoly(listOf(
                43.8 to 15.0, 43.8 to 27.5, 41.2 to 27.0, 40.5 to 23.8,
                38.5 to 23.9, 37.0 to 22.8, 36.7 to 21.8, 38.2 to 20.8,
                40.6 to 19.3, 42.8 to 17.5
            ))

            // Italy
            drawLandPoly(listOf(
                43.8 to 10.5, 43.8 to 13.8, 41.8 to 16.0, 39.8 to 18.2,
                38.0 to 15.8, 39.3 to 15.9, 41.3 to 13.0, 42.8 to 10.5
            ))

            // Islands: Cyprus, Crete, Rhodes
            drawLandPoly(listOf(34.7 to 32.4, 35.3 to 32.4, 35.6 to 34.5, 35.0 to 33.9, 34.6 to 33.0))
            drawLandPoly(listOf(35.5 to 23.5, 35.6 to 26.2, 35.0 to 26.1, 34.9 to 23.6))

            // Major Rivers
            drawRiver(listOf(26.5 to 32.9, 28.5 to 30.8, 30.0 to 31.2, 31.4 to 30.4))
            drawRiver(listOf(30.0 to 31.2, 31.5 to 31.8))
            drawRiver(listOf(33.2 to 35.6, 32.7 to 35.58, 31.75 to 35.55), widthPx = 1.8f)
            drawRiver(listOf(38.5 to 39.0, 36.5 to 38.2, 34.0 to 41.5, 32.5 to 44.4, 30.8 to 46.5), widthPx = 2.4f)
            drawRiver(listOf(38.0 to 42.5, 35.5 to 43.2, 33.3 to 44.4, 30.5 to 47.2), widthPx = 2.2f)

            // Sea of Galilee & Dead Sea
            val galileePt = project(32.82, 35.58, w, h)
            drawOval(riverColor, topLeft = Offset(galileePt.x - 2.5f * scale, galileePt.y - 3.5f * scale), size = androidx.compose.ui.geometry.Size(5f * scale, 7f * scale))
            val deadPt = project(31.5, 35.5, w, h)
            drawOval(riverColor, topLeft = Offset(deadPt.x - 2.5f * scale, deadPt.y - 6f * scale), size = androidx.compose.ui.geometry.Size(5f * scale, 12f * scale))

            // Subtle Region Labels
            val regionStyle = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = regionLabelColor, letterSpacing = 1.2.sp)
            listOf(
                Triple("ITALY", 42.4, 12.8),
                Triple("GREECE", 39.6, 22.0),
                Triple("ASIA MINOR", 39.0, 32.0),
                Triple("MEDITERRANEAN SEA", 34.0, 22.0),
                Triple("EGYPT", 28.5, 29.0),
                Triple("SYRIA", 34.8, 38.2),
                Triple("MESOPOTAMIA", 33.8, 43.4),
                Triple("JUDEA", 31.1, 35.9)
            ).forEach { (label, lat, lon) ->
                val pt = project(lat, lon, w, h)
                if (pt.x in -40f..w + 40f && pt.y in -20f..h + 20f) {
                    val m = textMeasurer.measure(label, style = regionStyle)
                    drawText(m, topLeft = Offset(pt.x - m.size.width / 2f, pt.y - m.size.height / 2f))
                }
            }

            // Active Route Path Overlay with Progressive Draw + Animated Traveler Beacon
            if (activeRoute != null && activeRoute.waypoints.size >= 2) {
                val segCount = activeRoute.waypoints.lastIndex
                val revealedUnits = routeReveal.value * segCount
                val validSegments = mutableListOf<Pair<Offset, Offset>>()
                for (i in 0 until segCount) {
                    val fromStop = activeRoute.waypoints[i]
                    val toStop = activeRoute.waypoints[i + 1]
                    val pFrom = WorldExplorerData.placeById[fromStop.placeId] ?: continue
                    val pTo = WorldExplorerData.placeById[toStop.placeId] ?: continue
                    val start = project(pFrom.lat, pFrom.lon, w, h)
                    val end = project(pTo.lat, pTo.lon, w, h)
                    validSegments.add(start to end)

                    val segFrac = (revealedUnits - i).coerceIn(0f, 1f)
                    if (segFrac <= 0f) continue
                    val partialEnd = Offset(
                        x = start.x + (end.x - start.x) * segFrac,
                        y = start.y + (end.y - start.y) * segFrac
                    )
                    val uncertainSegment = activeRoute.isReconstructionUncertain || fromStop.isUncertain || toStop.isUncertain
                    // Subtle soft glow under active route
                    drawLine(
                        color = (if (uncertainSegment) markerUncertain else markerPrimary).copy(alpha = 0.22f),
                        start = start,
                        end = partialEnd,
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = if (uncertainSegment) markerUncertain else markerPrimary,
                        start = start,
                        end = partialEnd,
                        strokeWidth = 3.2f,
                        cap = StrokeCap.Round,
                        pathEffect = if (uncertainSegment) {
                            PathEffect.dashPathEffect(floatArrayOf(12f, 8f), dashPhase)
                        } else null
                    )
                }

                // Moving glowing traveler dot along completed route
                if (routeReveal.value >= 0.99f && validSegments.isNotEmpty()) {
                    val pos = travelerProgress * validSegments.size
                    val segIdx = pos.toInt().coerceIn(0, validSegments.lastIndex)
                    val localT = (pos - segIdx).coerceIn(0f, 1f)
                    val (a, b) = validSegments[segIdx]
                    val dotPos = Offset(
                        x = a.x + (b.x - a.x) * localT,
                        y = a.y + (b.y - a.y) * localT
                    )
                    val dotColor = if (activeRoute.isReconstructionUncertain) markerUncertain else markerPrimary
                    drawCircle(color = dotColor.copy(alpha = 0.28f), radius = 10f, center = dotPos)
                    drawCircle(color = Color.White, radius = 4.8f, center = dotPos)
                    drawCircle(color = dotColor, radius = 2.8f, center = dotPos)
                }
            }

            // Place Markers
            val labelStyle = TextStyle(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            places.forEach { place ->
                val pt = project(place.lat, place.lon, w, h)
                if (pt.x !in -24f..w + 24f || pt.y !in -24f..h + 24f) return@forEach
                val isSelected = selectedPlace?.id == place.id
                val inRoute = place.id in routeStopIds
                val dotColor = if (place.isLocationUncertain) markerUncertain else markerPrimary

                if (isSelected) {
                    drawCircle(
                        color = dotColor.copy(alpha = 0.25f),
                        radius = 12f * pulse,
                        center = pt
                    )
                }
                if (inRoute || isSelected) {
                    drawCircle(color = Color.White, radius = if (isSelected) 7.5f else 6f, center = pt)
                    drawCircle(color = dotColor, radius = if (isSelected) 5.5f else 4.2f, center = pt)
                } else {
                    drawCircle(color = dotColor.copy(alpha = 0.9f), radius = 4f, center = pt)
                }

                // Draw clean labels for key cities or zoomed-in view or active route stops
                val showLabel = isSelected || inRoute || scale >= 1.55f ||
                    place.id in setOf("jerusalem", "rome", "ephesus", "corinth", "antioch", "babylon", "egypt", "damascus")
                if (showLabel) {
                    val m = textMeasurer.measure(place.name.substringBefore(" /").substringBefore(" ("), style = labelStyle)
                    val lx = (pt.x - m.size.width / 2f).coerceIn(4f, w - m.size.width - 4f)
                    val ly = (pt.y - m.size.height - 8f).coerceIn(4f, h - m.size.height - 4f)
                    drawRoundRect(
                        color = colors.surface.copy(alpha = 0.88f),
                        topLeft = Offset(lx - 4f, ly - 1f),
                        size = androidx.compose.ui.geometry.Size(m.size.width + 8f, m.size.height + 2f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                    )
                    drawText(m, topLeft = Offset(lx, ly))
                }
            }
        }

        // Compass badge (top-left)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(CircleShape)
                .background(colors.surface.copy(alpha = 0.88f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "N ↑ · ${String.format("%.1f", scale)}×",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
        }

        // Zoom & Reset Controls (bottom-right) with full 48dp touch targets
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = { scale = (scale * 1.35f).coerceAtMost(4.2f) },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.surface.copy(alpha = 0.9f))
                    .testTag("map_zoom_in_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Zoom in map", tint = colors.primaryAccent, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = {
                    scale = (scale / 1.35f).coerceAtLeast(1f)
                    if (scale == 1f) panOffset = Offset.Zero
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.surface.copy(alpha = 0.9f))
                    .testTag("map_zoom_out_btn")
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Zoom out map", tint = colors.textPrimary, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = { scale = 1f; panOffset = Offset.Zero },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.surface.copy(alpha = 0.9f))
                    .testTag("map_reset_btn")
            ) {
                Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "Reset map view", tint = colors.secondaryAccent, modifier = Modifier.size(18.dp))
            }
        }

        // Route & Reconstruction Legend (bottom-left)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(tokens.radius.sm))
                .background(colors.surface.copy(alpha = 0.88f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "● Attested",
                style = MaterialTheme.typography.labelSmall,
                color = markerPrimary
            )
            Text(
                text = "╌ Approx.",
                style = MaterialTheme.typography.labelSmall,
                color = markerUncertain
            )
        }
    }
}

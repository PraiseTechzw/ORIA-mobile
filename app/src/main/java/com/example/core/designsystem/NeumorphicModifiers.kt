package com.example.core.designsystem

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Tactile dual-shadow neumorphic raised surface modifier.
 * Uses multi-layer concentric translucent rounded shadows for smooth,
 * artifact-free rendering across all Android API levels, dark modes, and AMOLED displays.
 */
@Composable
fun Modifier.neumorphicRaised(
    cornerRadius: Dp = OriaTheme.tokens.radius.lg,
    elevation: OriaElevation = OriaElevation.SOFT,
    colors: OriaColorTokens = OriaTheme.colors,
    pressed: Boolean = false,
    accentRim: Boolean = false,
    customSurface: Color? = null
): Modifier {
    val shadowOffsetDp = when {
        pressed -> 1.5.dp
        elevation == OriaElevation.NONE -> 0.dp
        elevation == OriaElevation.SUBTLE -> 3.dp
        elevation == OriaElevation.SOFT -> 5.5.dp
        elevation == OriaElevation.RAISED -> 8.dp
        else -> 11.dp
    }

    val layers = when {
        pressed -> 3
        elevation == OriaElevation.NONE -> 0
        elevation == OriaElevation.SUBTLE -> 4
        else -> 6
    }

    val darkPeakAlpha = when (colors.mode) {
        OriaThemeMode.LIGHT -> if (pressed) 0.18f else 0.34f
        OriaThemeMode.SEPIA -> if (pressed) 0.20f else 0.36f
        OriaThemeMode.DARK -> if (pressed) 0.32f else 0.56f
        OriaThemeMode.AMOLED -> if (pressed) 0.0f else 0.45f
    }

    val lightPeakAlpha = when (colors.mode) {
        OriaThemeMode.LIGHT -> if (pressed) 0.38f else 0.72f
        OriaThemeMode.SEPIA -> if (pressed) 0.36f else 0.68f
        OriaThemeMode.DARK -> if (pressed) 0.12f else 0.24f
        OriaThemeMode.AMOLED -> if (pressed) 0.12f else 0.22f
    }

    val surfaceFill = customSurface ?: if (pressed) colors.surfacePressed else colors.surface

    return this.drawBehind {
        val radiusPx = min(cornerRadius.toPx(), min(size.width, size.height) / 2f)
        val corner = CornerRadius(radiusPx, radiusPx)
        val baseOffsetPx = shadowOffsetDp.toPx()

        if (layers > 0 && baseOffsetPx > 0f) {
            // Soft lower-right dark cast shadow
            for (i in layers downTo 1) {
                val fraction = i.toFloat() / layers.toFloat()
                val spread = baseOffsetPx * fraction * 1.15f
                val shift = baseOffsetPx * fraction
                val alpha = (darkPeakAlpha * (1f - fraction * 0.72f)) / (layers * 0.42f)
                drawRoundRect(
                    color = colors.shadowDark.copy(alpha = alpha.coerceIn(0f, 0.32f)),
                    topLeft = Offset(shift - spread * 0.28f, shift - spread * 0.28f),
                    size = Size(size.width + spread * 0.56f, size.height + spread * 0.56f),
                    cornerRadius = CornerRadius(radiusPx + spread * 0.3f, radiusPx + spread * 0.3f)
                )
            }

            // Soft upper-left light halo
            for (i in layers downTo 1) {
                val fraction = i.toFloat() / layers.toFloat()
                val spread = baseOffsetPx * fraction * 1.05f
                val shift = baseOffsetPx * fraction * 0.85f
                val alpha = (lightPeakAlpha * (1f - fraction * 0.70f)) / (layers * 0.46f)
                drawRoundRect(
                    color = colors.shadowLight.copy(alpha = alpha.coerceIn(0f, 0.42f)),
                    topLeft = Offset(-shift - spread * 0.24f, -shift - spread * 0.24f),
                    size = Size(size.width + spread * 0.48f, size.height + spread * 0.48f),
                    cornerRadius = CornerRadius(radiusPx + spread * 0.25f, radiusPx + spread * 0.25f)
                )
            }
        }

        // Tactile directional surface sheen (top-left warm light to bottom-right soft shade)
        val topTint = if (pressed) {
            surfaceFill
        } else {
            when (colors.mode) {
                OriaThemeMode.LIGHT, OriaThemeMode.SEPIA -> colors.surfaceElevated
                OriaThemeMode.DARK -> Color(
                    red = (surfaceFill.red + 0.025f).coerceAtMost(1f),
                    green = (surfaceFill.green + 0.025f).coerceAtMost(1f),
                    blue = (surfaceFill.blue + 0.028f).coerceAtMost(1f),
                    alpha = 1f
                )
                OriaThemeMode.AMOLED -> Color(0xFF141519)
            }
        }
        val bottomTint = if (pressed) {
            colors.surfacePressed
        } else {
            when (colors.mode) {
                OriaThemeMode.LIGHT, OriaThemeMode.SEPIA -> colors.background
                OriaThemeMode.DARK -> Color(
                    red = (surfaceFill.red - 0.018f).coerceAtLeast(0f),
                    green = (surfaceFill.green - 0.018f).coerceAtLeast(0f),
                    blue = (surfaceFill.blue - 0.018f).coerceAtLeast(0f),
                    alpha = 1f
                )
                OriaThemeMode.AMOLED -> Color(0xFF070709)
            }
        }

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(topTint, surfaceFill, bottomTint),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            ),
            cornerRadius = corner
        )

        // Subtle bevel rim highlight (upper-left crisp light, lower-right gentle shadow)
        val rimBrush = if (accentRim) {
            Brush.linearGradient(
                colors = listOf(
                    colors.primaryAccent.copy(alpha = 0.65f),
                    colors.primaryAccent.copy(alpha = 0.18f),
                    colors.primaryAccent.copy(alpha = 0.35f)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    if (pressed) colors.bevelDark else colors.bevelLight,
                    Color.Transparent,
                    if (pressed) colors.bevelLight.copy(alpha = 0.4f) else colors.bevelDark
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        }

        drawRoundRect(
            brush = rimBrush,
            cornerRadius = corner,
            style = Stroke(width = if (accentRim) 1.3.dp.toPx() else 1.dp.toPx())
        )
    }
}

/**
 * Convincing recessed / debossed neumorphic well for inputs, search bars, toggle tracks,
 * and active pressed states.
 */
@Composable
fun Modifier.neumorphicInset(
    cornerRadius: Dp = OriaTheme.tokens.radius.lg,
    colors: OriaColorTokens = OriaTheme.colors,
    depth: Dp = OriaTheme.tokens.shadows.insetDepth
): Modifier = this.drawWithContent {
    val radiusPx = min(cornerRadius.toPx(), min(size.width, size.height) / 2f)
    val corner = CornerRadius(radiusPx, radiusPx)
    val depthPx = depth.toPx()

    // Base recessed fill
    drawRoundRect(
        color = colors.surfaceInset,
        cornerRadius = corner
    )

    val clipShape = Path().apply {
        addRoundRect(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                cornerRadius = corner
            )
        )
    }

    val darkAlpha = when (colors.mode) {
        OriaThemeMode.LIGHT -> 0.28f
        OriaThemeMode.SEPIA -> 0.30f
        OriaThemeMode.DARK -> 0.62f
        OriaThemeMode.AMOLED -> 0.72f
    }
    val lightAlpha = when (colors.mode) {
        OriaThemeMode.LIGHT -> 0.72f
        OriaThemeMode.SEPIA -> 0.65f
        OriaThemeMode.DARK -> 0.14f
        OriaThemeMode.AMOLED -> 0.14f
    }

    clipPath(clipShape) {
        // Top & left inner shadow strokes
        for (i in 1..4) {
            val f = i / 4f
            drawRoundRect(
                color = colors.shadowDark.copy(alpha = darkAlpha * (1f - f * 0.72f) * 0.65f),
                topLeft = Offset(depthPx * f * 0.9f, depthPx * f * 0.9f),
                size = Size(size.width + depthPx * 2f, size.height + depthPx * 2f),
                cornerRadius = CornerRadius(radiusPx + depthPx * 0.2f, radiusPx + depthPx * 0.2f),
                style = Stroke(width = depthPx * 0.95f)
            )
            // Bottom & right inner highlight
            drawRoundRect(
                color = colors.shadowLight.copy(alpha = lightAlpha * (1f - f * 0.72f) * 0.55f),
                topLeft = Offset(-depthPx * (1f + f * 0.4f), -depthPx * (1f + f * 0.4f)),
                size = Size(size.width + depthPx * 1.1f, size.height + depthPx * 1.1f),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
                style = Stroke(width = depthPx * 0.7f)
            )
        }
    }

    // Subtle outer hairline to keep inset sharp on AMOLED and dark themes
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(colors.bevelDark, colors.borderSubtle),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        ),
        cornerRadius = corner,
        style = Stroke(width = 0.8.dp.toPx())
    )

    drawContent()
}

/**
 * Convenience helper for circular neumorphic raised buttons and medallions.
 */
@Composable
fun Modifier.neumorphicCircle(
    elevation: OriaElevation = OriaElevation.SOFT,
    colors: OriaColorTokens = OriaTheme.colors,
    pressed: Boolean = false,
    accentRim: Boolean = false,
    customSurface: Color? = null
): Modifier = this.neumorphicRaised(
    cornerRadius = 999.dp,
    elevation = elevation,
    colors = colors,
    pressed = pressed,
    accentRim = accentRim,
    customSurface = customSurface
)

fun oriaCardShape(radius: Dp = 20.dp): RoundedCornerShape = RoundedCornerShape(radius)
val OriaCircleShape = CircleShape

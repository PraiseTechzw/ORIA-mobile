package com.example.core.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.bible.ImportProgress
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Seamless animated splash screen matching Android's `#1E2B34` launch window background.
 * Features a subtle golden dawn halo, spring-scaled ORIA emblem, staggered wordmark,
 * and live offline Bible seeding progress when importing for the first time.
 */
@Composable
fun OriaAnimatedSplashScreen(
    visible: Boolean,
    seedingProgress: ImportProgress?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = colorResource(id = R.color.oria_splash_bg)
    val goldColor = colorResource(id = R.color.oria_widget_gold)
    val ivoryColor = colorResource(id = R.color.oria_widget_ivory)
    val mutedColor = colorResource(id = R.color.oria_widget_muted)

    val logoScale = remember { Animatable(0.76f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(18f) }
    val taglineAlpha = remember { Animatable(0f) }
    var canTapSkip by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "oria_splash_ambient")
    val rayAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_ray_angle"
    )
    val haloPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_halo_pulse"
    )

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        delay(220)
        launch {
            titleAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            titleOffsetY.animateTo(0f, animationSpec = tween(460, easing = FastOutSlowInEasing))
        }
        delay(220)
        canTapSkip = true
        taglineAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(visible, seedingProgress == null) {
        if (visible && seedingProgress == null) {
            delay(1300)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(420, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 1.04f, animationSpec = tween(420, easing = FastOutSlowInEasing)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .testTag("oria_animated_splash")
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = canTapSkip && seedingProgress == null
                ) {
                    onFinished()
                },
            contentAlignment = Alignment.Center
        ) {
            // Subtle animated dawn rays & breathing golden halo
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.44f)
                val baseRadius = size.minDimension * 0.42f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            goldColor.copy(alpha = 0.18f),
                            goldColor.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseRadius * 1.45f * haloPulse
                    ),
                    radius = baseRadius * 1.45f * haloPulse,
                    center = center
                )

                drawCircle(
                    color = goldColor.copy(alpha = 0.14f),
                    radius = baseRadius * 0.62f * haloPulse,
                    center = center,
                    style = Stroke(width = 1.5f)
                )
                drawCircle(
                    color = goldColor.copy(alpha = 0.08f),
                    radius = baseRadius * 0.88f,
                    center = center,
                    style = Stroke(width = 1f)
                )

                rotate(degrees = rayAngle, pivot = center) {
                    val rayCount = 12
                    for (i in 0 until rayCount) {
                        val theta = (i * (360f / rayCount)) * (PI / 180.0)
                        val inner = baseRadius * 0.42f
                        val outer = baseRadius * if (i % 2 == 0) 0.78f else 0.64f
                        val start = Offset(
                            x = center.x + (cos(theta) * inner).toFloat(),
                            y = center.y + (sin(theta) * inner).toFloat()
                        )
                        val end = Offset(
                            x = center.x + (cos(theta) * outer).toFloat(),
                            y = center.y + (sin(theta) * outer).toFloat()
                        )
                        drawLine(
                            color = goldColor.copy(alpha = if (i % 2 == 0) 0.16f else 0.08f),
                            start = start,
                            end = end,
                            strokeWidth = if (i % 2 == 0) 2.2f else 1.2f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Emblem mark with champagne-gold ring
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                        .clip(CircleShape)
                        .background(goldColor.copy(alpha = 0.08f))
                        .border(1.5.dp, goldColor.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_oria_logo),
                        contentDescription = "ORIA emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(28.dp))
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "ORIA",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 10.sp
                    ),
                    color = ivoryColor,
                    modifier = Modifier.graphicsLayer {
                        alpha = titleAlpha.value
                        translationY = titleOffsetY.value
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Scripture  ·  Reflection  ·  Peace",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        letterSpacing = 1.4.sp
                    ),
                    color = goldColor.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(taglineAlpha.value)
                )

                // Optional first-run offline Bible seeding progress
                if (seedingProgress != null) {
                    Spacer(modifier = Modifier.height(34.dp))
                    LinearProgressIndicator(
                        progress = { seedingProgress.fraction.coerceIn(0.05f, 1f) },
                        color = goldColor,
                        trackColor = ivoryColor.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (seedingProgress.currentBookName.isNotBlank()) {
                            "Preparing offline Bible · ${seedingProgress.currentBookName}"
                        } else {
                            seedingProgress.stage.ifBlank { "Preparing offline Scripture library..." }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = mutedColor,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Text(
                text = "Offline-First Bible Sanctuary",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = mutedColor.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 42.dp)
                    .alpha(taglineAlpha.value)
            )
        }
    }
}

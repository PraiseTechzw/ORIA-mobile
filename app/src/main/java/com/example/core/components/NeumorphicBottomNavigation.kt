package com.example.core.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaThemeMode
import com.example.core.designsystem.OriaTypographyTokens
import kotlin.math.min

enum class OriaNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val customDrawableRes: Int? = null
) {
    HOME(
        route = "home",
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    BIBLE(
        route = "bible",
        label = "Bible",
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_bible"
    ),
    STUDY(
        route = "study",
        label = "Study",
        selectedIcon = Icons.Rounded.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_study"
    ),
    AI(
        route = "ai",
        label = "AI Bible",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_ai",
        customDrawableRes = R.drawable.img_nav_ai_bible_1797669696150
    ),
    PROFILE(
        route = "profile",
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
}

@Composable
private fun NavTabIcon(
    tab: OriaNavTab,
    selected: Boolean,
    reTapPulse: Int,
    tint: Color
) {
    val colors = OriaTheme.tokens.colors
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = 0.6f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "nav_icon_scale"
    )
    val bounceFactor = remember { Animatable(1f) }
    LaunchedEffect(reTapPulse) {
        if (reTapPulse > 0) {
            bounceFactor.snapTo(0.84f)
            bounceFactor.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.42f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }
    val scaleModifier = Modifier.graphicsLayer {
        val combined = iconScale * bounceFactor.value
        scaleX = combined
        scaleY = combined
    }
    if (tab.customDrawableRes != null) {
        val imageAlpha by animateFloatAsState(
            targetValue = if (selected) 1f else 0.8f,
            animationSpec = tween(OriaTheme.tokens.animation.fastMs),
            label = "nav_ai_alpha"
        )
        Box(
            modifier = scaleModifier
                .size(25.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 1.5.dp else 0.75.dp,
                    color = if (selected) colors.primaryAccent else colors.divider,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = tab.customDrawableRes),
                contentDescription = tab.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(25.dp)
                    .clip(CircleShape)
                    .alpha(imageAlpha)
            )
        }
    } else {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = tint,
            modifier = scaleModifier.size(22.dp)
        )
    }
}

/**
 * Floating translucent frosted-glass pill navigation bar.
 * On Android 12+ (API 31+) renders a real-time blurred slice of [backdropLayer] behind the pill;
 * on older APIs falls back gracefully to a multi-layer translucent frosted tint with soft halo shadows.
 */
@Composable
fun NeumorphicBottomNavigation(
    currentRoute: String,
    onNavigate: (OriaNavTab) -> Unit,
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset = Offset.Zero,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val haptics = LocalHapticFeedback.current
    var pillOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val pillShape = CircleShape

    val isLight = colors.mode.isLightSurface
    val glassBaseColor = when (colors.mode) {
        OriaThemeMode.LIGHT -> colors.surfaceElevated.copy(alpha = 0.74f)
        OriaThemeMode.SEPIA -> colors.surfaceElevated.copy(alpha = 0.78f)
        OriaThemeMode.DARK -> colors.surfaceElevated.copy(alpha = 0.68f)
        OriaThemeMode.AMOLED -> Color(0xFF14161B).copy(alpha = 0.72f)
    }
    val glassFallbackColor = when (colors.mode) {
        OriaThemeMode.LIGHT -> colors.surfaceElevated.copy(alpha = 0.92f)
        OriaThemeMode.SEPIA -> colors.surfaceElevated.copy(alpha = 0.93f)
        OriaThemeMode.DARK -> colors.surfaceElevated.copy(alpha = 0.90f)
        OriaThemeMode.AMOLED -> Color(0xFF14161B).copy(alpha = 0.92f)
    }
    val hasRealBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdropLayer != null
    val sheenBrush = Brush.verticalGradient(
        colors = if (isLight) {
            listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.06f),
                colors.shadowDark.copy(alpha = 0.04f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.03f),
                Color.Black.copy(alpha = 0.16f)
            )
        }
    )
    val rimBrush = Brush.verticalGradient(
        colors = if (isLight) {
            listOf(
                Color.White.copy(alpha = 0.85f),
                colors.divider.copy(alpha = 0.55f),
                colors.primaryAccent.copy(alpha = 0.16f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.24f),
                colors.divider.copy(alpha = 0.42f),
                colors.primaryAccent.copy(alpha = 0.22f)
            )
        }
    )
    val activeCapsuleFill = colors.primaryAccent.copy(alpha = if (isLight) 0.14f else 0.22f)
    val activeCapsuleBorder = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isLight) 0.65f else 0.20f),
            colors.primaryAccent.copy(alpha = if (isLight) 0.20f else 0.30f)
        )
    )

    val selectedIndex = OriaNavTab.entries.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 18.dp, end = 18.dp, bottom = 14.dp, top = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .height(66.dp)
                // Soft diffused ambient shadow halo lifting the pill above scrolling content
                .drawBehind {
                    val corner = CornerRadius(size.height / 2f, size.height / 2f)
                    val shadowLayers = 7
                    val maxSpread = 16.dp.toPx()
                    val maxDrop = 10.dp.toPx()
                    val peakAlpha = if (isLight) 0.16f else 0.42f
                    for (i in shadowLayers downTo 1) {
                        val f = i.toFloat() / shadowLayers.toFloat()
                        val spread = maxSpread * f
                        val drop = maxDrop * f
                        val a = (peakAlpha * (1f - f * 0.65f)) / (shadowLayers * 0.52f)
                        drawRoundRect(
                            color = (if (isLight) colors.shadowDark else Color.Black).copy(alpha = a.coerceIn(0f, 0.22f)),
                            topLeft = Offset(-spread * 0.32f, drop - spread * 0.18f),
                            size = Size(size.width + spread * 0.64f, size.height + spread * 0.42f),
                            cornerRadius = CornerRadius(corner.x + spread * 0.32f, corner.y + spread * 0.32f)
                        )
                    }
                }
                .onGloballyPositioned { pillOriginInRoot = it.positionInRoot() }
                .clip(pillShape)
        ) {
            // Layer 1: Live blurred slice of the scrolling content directly behind the pill (API 31+)
            if (hasRealBlur && backdropLayer != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(pillShape)
                        .graphicsLayer {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                renderEffect = RenderEffect.createBlurEffect(
                                    36f,
                                    36f,
                                    Shader.TileMode.CLAMP
                                ).asComposeRenderEffect()
                            }
                            clip = true
                        }
                        .drawBehind {
                            if (backdropLayer.size.width > 0 && backdropLayer.size.height > 0) {
                                val dx = backdropOriginInRoot.x - pillOriginInRoot.x
                                val dy = backdropOriginInRoot.y - pillOriginInRoot.y
                                translate(left = dx, top = dy) {
                                    drawLayer(backdropLayer)
                                }
                            }
                        }
                )
            }

            // Layer 2: Frosted glass surface tint, specular sheen & hairline luminous rim
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(if (hasRealBlur) glassBaseColor else glassFallbackColor, pillShape)
                    .background(sheenBrush, pillShape)
                    .border(width = 1.dp, brush = rimBrush, shape = pillShape)
            )

            // Layer 3: Sliding active pill indicator + tabs
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val tabCount = OriaNavTab.entries.size
                val slotWidth = maxWidth / tabCount
                val indicatorOffsetX by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.76f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "nav_pill_indicator_x"
                )

                // Gliding translucent capsule behind the active tab
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffsetX)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(activeCapsuleFill, CircleShape)
                        .border(width = 0.75.dp, brush = activeCapsuleBorder, shape = CircleShape)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OriaNavTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        var reTapPulse by remember { mutableIntStateOf(0) }
                        val tint by animateColorAsState(
                            targetValue = if (selected) colors.primaryAccent else colors.textSecondary,
                            animationSpec = tween(tokens.animation.fastMs),
                            label = "nav_tint"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag(tab.testTag)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = colors.primaryAccent),
                                    role = Role.Tab,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (selected) reTapPulse++
                                        onNavigate(tab)
                                    }
                                )
                                .padding(horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            NavTabIcon(
                                tab = tab,
                                selected = selected,
                                reTapPulse = reTapPulse,
                                tint = tint
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NeumorphicNavigationRail(
    currentRoute: String,
    onNavigate: (OriaNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val haptics = LocalHapticFeedback.current
    val isLight = colors.mode.isLightSurface
    val railShape = RoundedCornerShape(36.dp)
    val rimBrush = Brush.verticalGradient(
        colors = if (isLight) {
            listOf(
                Color.White.copy(alpha = 0.85f),
                colors.divider.copy(alpha = 0.55f),
                colors.primaryAccent.copy(alpha = 0.14f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.20f),
                colors.divider.copy(alpha = 0.40f),
                colors.primaryAccent.copy(alpha = 0.20f)
            )
        }
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(tokens.dimensions.railWidth)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = tokens.spacing.lg, horizontal = tokens.spacing.xs)
            .drawBehind {
                val r = min(36.dp.toPx(), size.width / 2f)
                val maxSpread = 12.dp.toPx()
                val peakAlpha = if (isLight) 0.14f else 0.36f
                for (i in 5 downTo 1) {
                    val f = i.toFloat() / 5f
                    val spread = maxSpread * f
                    val a = (peakAlpha * (1f - f * 0.65f)) / 2.6f
                    drawRoundRect(
                        color = (if (isLight) colors.shadowDark else Color.Black).copy(alpha = a.coerceIn(0f, 0.2f)),
                        topLeft = Offset(spread * 0.2f, spread * 0.3f),
                        size = Size(size.width + spread * 0.2f, size.height + spread * 0.2f),
                        cornerRadius = CornerRadius(r + spread * 0.2f, r + spread * 0.2f)
                    )
                }
            }
            .clip(railShape)
            .background(colors.surfaceElevated.copy(alpha = if (isLight) 0.88f else 0.84f), railShape)
            .border(width = 1.dp, brush = rimBrush, shape = railShape)
            .padding(vertical = tokens.spacing.lg, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
    ) {
        Text(
            text = "ORIA",
            style = OriaTypographyTokens.labelSmallFallback(),
            color = colors.primaryAccent
        )
        Spacer(modifier = Modifier.height(tokens.spacing.sm))

        OriaNavTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            var reTapPulse by remember { mutableIntStateOf(0) }
            val tint by animateColorAsState(
                targetValue = if (selected) colors.primaryAccent else colors.textSecondary,
                animationSpec = tween(tokens.animation.fastMs),
                label = "rail_tint"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 58.dp)
                    .testTag(tab.testTag)
                    .clip(CircleShape)
                    .background(
                        color = if (selected) colors.primaryAccent.copy(alpha = if (isLight) 0.14f else 0.22f) else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable(
                        role = Role.Tab,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (selected) reTapPulse++
                            onNavigate(tab)
                        }
                    )
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                NavTabIcon(tab = tab, selected = selected, reTapPulse = reTapPulse, tint = tint)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun OriaTypographyTokens.labelSmallFallback() = brandWordmark.copy(
    fontSize = androidx.compose.ui.unit.TextUnit(13f, androidx.compose.ui.unit.TextUnitType.Sp),
    letterSpacing = androidx.compose.ui.unit.TextUnit(2.5f, androidx.compose.ui.unit.TextUnitType.Sp)
)

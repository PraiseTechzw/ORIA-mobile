package com.example.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaTypographyTokens
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised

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
    tint: androidx.compose.ui.graphics.Color
) {
    val colors = OriaTheme.tokens.colors
    if (tab.customDrawableRes != null) {
        val imageAlpha by animateFloatAsState(
            targetValue = if (selected) 1f else 0.78f,
            animationSpec = tween(OriaTheme.tokens.animation.fastMs),
            label = "nav_ai_alpha"
        )
        Box(
            modifier = Modifier
                .size(26.dp)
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
                    .size(26.dp)
                    .clip(CircleShape)
                    .alpha(imageAlpha)
            )
        }
    } else {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun NeumorphicBottomNavigation(
    currentRoute: String,
    onNavigate: (OriaNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = tokens.spacing.md, vertical = tokens.spacing.sm),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicRaised(
                    cornerRadius = tokens.radius.xxl,
                    elevation = OriaElevation.FLOATING,
                    colors = colors,
                    customSurface = colors.surfaceElevated
                )
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OriaNavTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val tint by animateColorAsState(
                    targetValue = if (selected) colors.primaryAccent else colors.textTertiary,
                    animationSpec = tween(tokens.animation.fastMs),
                    label = "nav_tint"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 54.dp)
                        .testTag(tab.testTag)
                        .then(
                            if (selected) {
                                Modifier.neumorphicInset(
                                    cornerRadius = tokens.radius.xl,
                                    colors = colors,
                                    depth = 3.dp
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clip(RoundedCornerShape(tokens.radius.xl))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = colors.primaryAccent),
                            role = Role.Tab,
                            onClick = { onNavigate(tab) }
                        )
                        .padding(vertical = 7.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    NavTabIcon(tab = tab, selected = selected, tint = tint)
                    Spacer(modifier = Modifier.height(3.dp))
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

@Composable
fun NeumorphicNavigationRail(
    currentRoute: String,
    onNavigate: (OriaNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(tokens.dimensions.railWidth)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = tokens.spacing.lg, horizontal = tokens.spacing.xs)
            .neumorphicRaised(
                cornerRadius = tokens.radius.xxl,
                elevation = OriaElevation.RAISED,
                colors = colors,
                customSurface = colors.surfaceElevated
            )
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
            val tint by animateColorAsState(
                targetValue = if (selected) colors.primaryAccent else colors.textTertiary,
                animationSpec = tween(tokens.animation.fastMs),
                label = "rail_tint"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 58.dp)
                    .testTag(tab.testTag)
                    .then(
                        if (selected) {
                            Modifier.neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 3.dp)
                        } else {
                            Modifier
                        }
                    )
                    .clip(RoundedCornerShape(tokens.radius.lg))
                    .clickable(
                        role = Role.Tab,
                        onClick = { onNavigate(tab) }
                    )
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                NavTabIcon(tab = tab, selected = selected, tint = tint)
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

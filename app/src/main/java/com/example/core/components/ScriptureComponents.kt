package com.example.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaReaderFont
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaThemeMode
import com.example.core.designsystem.OriaTypographyTokens
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.core.designsystem.toFontFamily

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String? = null
) {
    val colors = OriaTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textTertiary
                )
            }
        }
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(role = Role.Button, onClick = onActionClick)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryAccent
                )
            }
        }
    }
}

@Composable
fun ScriptureCard(
    eyebrow: String,
    quote: String,
    reference: String,
    translationCode: String,
    modifier: Modifier = Modifier,
    isBookmarked: Boolean = false,
    isSpeaking: Boolean = false,
    showArtworkBackdrop: Boolean = true,
    onOpenPassage: () -> Unit = {},
    onToggleBookmark: () -> Unit = {},
    onShare: () -> Unit = {},
    onToggleAudio: () -> Unit = {},
    onAskAi: () -> Unit = {}
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .neumorphicRaised(
                cornerRadius = tokens.radius.xxl,
                elevation = OriaElevation.RAISED,
                colors = colors,
                accentRim = true
            )
            .clip(RoundedCornerShape(tokens.radius.xxl))
            .clickable(
                indication = ripple(color = colors.primaryAccent),
                interactionSource = null,
                role = Role.Button,
                onClick = onOpenPassage
            )
    ) {
        if (showArtworkBackdrop) {
            Image(
                painter = painterResource(id = R.drawable.img_verse_day_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(
                        when (colors.mode) {
                            OriaThemeMode.LIGHT -> 0.42f
                            OriaThemeMode.SEPIA -> 0.34f
                            OriaThemeMode.DARK -> 0.10f
                            OriaThemeMode.AMOLED -> 0.06f
                        }
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.surfaceElevated.copy(alpha = 0.25f),
                                colors.surface.copy(alpha = if (colors.mode.isLightSurface) 0.58f else 0.85f)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(tokens.spacing.xl)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                    color = colors.primaryAccent
                )
                Box(
                    modifier = Modifier
                        .neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 2.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = translationCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(tokens.spacing.md))

            Text(
                text = "“$quote”",
                style = OriaTypographyTokens.scriptureDisplay.copy(fontStyle = FontStyle.Normal),
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(tokens.spacing.md))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(1.5.dp)
                        .background(colors.primaryAccent, RoundedCornerShape(999.dp))
                )
                Text(
                    text = reference,
                    style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 0.4.sp),
                    color = colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(tokens.spacing.lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeumorphicIconButton(
                        icon = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark verse",
                        onClick = onToggleBookmark,
                        active = isBookmarked,
                        testTag = "votd_bookmark_btn"
                    )
                    NeumorphicIconButton(
                        icon = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isSpeaking) "Stop listening" else "Listen to verse",
                        onClick = onToggleAudio,
                        active = isSpeaking,
                        testTag = "votd_audio_btn"
                    )
                    NeumorphicIconButton(
                        icon = Icons.Outlined.Share,
                        contentDescription = "Share verse",
                        onClick = onShare,
                        testTag = "votd_share_btn"
                    )
                }

                NeumorphicButton(
                    text = "Reflect",
                    onClick = onAskAi,
                    style = NeumorphicButtonStyle.SECONDARY,
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    testTag = "votd_ask_ai_btn"
                )
            }
        }
    }
}

@Composable
fun VerseTile(
    verseNumber: Int,
    text: String,
    fontScale: Float,
    showVerseNumber: Boolean,
    modifier: Modifier = Modifier,
    readerFont: OriaReaderFont = OriaReaderFont.LORA,
    lineSpacingMultiplier: Float = 1.62f,
    isParagraphStart: Boolean = false,
    paragraphSpacingDp: Float = 12f,
    isPoetry: Boolean = false,
    isOmittedInEdition: Boolean = false,
    sectionHeading: String? = null,
    showSectionHeadings: Boolean = true,
    highlightColorKey: String? = null,
    customHighlightColorHex: Long? = null,
    isBookmarked: Boolean = false,
    isFavourite: Boolean = false,
    hasNote: Boolean = false,
    isSelected: Boolean = false,
    isMultiSelectActive: Boolean = false,
    isBeingSpoken: Boolean = false,
    spokenRange: IntRange? = null,
    dimForAudioFocus: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val highlightColor = customHighlightColorHex?.let { Color(it.toInt()).copy(alpha = 0.42f) }
        ?: colors.highlightColorFor(highlightColorKey)

    val containerBg by animateColorAsState(
        targetValue = when {
            isBeingSpoken -> colors.primaryAccentSoft
            isSelected -> colors.primaryAccentSoft.copy(alpha = 0.78f)
            highlightColor != null -> highlightColor
            else -> Color.Transparent
        },
        animationSpec = tween(tokens.animation.fastMs),
        label = "verse_bg"
    )
    val rowAlpha by animateFloatAsState(
        targetValue = if (dimForAudioFocus && !isBeingSpoken && !isSelected) 0.56f else 1f,
        animationSpec = tween(durationMillis = 260),
        label = "verse_audio_focus_alpha"
    )

    val baseSizeSp = 17.5f * fontScale
    val scriptureStyle = OriaTypographyTokens.scriptureBody.copy(
        fontFamily = readerFont.toFontFamily(),
        fontSize = baseSizeSp.sp,
        lineHeight = (baseSizeSp * lineSpacingMultiplier).sp,
        fontStyle = if (isOmittedInEdition) FontStyle.Italic else FontStyle.Normal,
        color = if (isOmittedInEdition) colors.textTertiary else colors.textPrimary
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = if (isParagraphStart) paragraphSpacingDp.dp else 0.dp)
    ) {
        if (showSectionHeadings && !sectionHeading.isNullOrBlank()) {
            Text(
                text = sectionHeading,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primaryAccent,
                    letterSpacing = 0.25.sp
                ),
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 16.dp, bottom = 6.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(rowAlpha)
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(tokens.radius.md))
                .background(containerBg)
                .then(
                    if (isSelected || isBeingSpoken) {
                        Modifier.border(
                            width = 1.dp,
                            color = colors.primaryAccent.copy(alpha = if (isBeingSpoken) 0.75f else 0.45f),
                            shape = RoundedCornerShape(tokens.radius.md)
                        )
                    } else {
                        Modifier
                    }
                )
                .combinedClickable(
                    indication = ripple(color = colors.primaryAccent),
                    interactionSource = null,
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(
                    start = if (isPoetry) 22.dp else 10.dp,
                    end = 10.dp,
                    top = 7.dp,
                    bottom = 7.dp
                ),
            verticalAlignment = Alignment.Top
        ) {
            if (isBeingSpoken && !isMultiSelectActive) {
                val pulseTransition = rememberInfiniteTransition(label = "spoken_bar_pulse")
                val barAlpha by pulseTransition.animateFloat(
                    initialValue = 0.65f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "spoken_bar_alpha"
                )
                val barHeight by pulseTransition.animateFloat(
                    initialValue = 16f,
                    targetValue = 22f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "spoken_bar_height"
                )
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp, end = 8.dp)
                        .width(3.5.dp)
                        .height(barHeight.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.primaryAccent.copy(alpha = barAlpha))
                )
            }
            if (isMultiSelectActive) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = if (isSelected) "Selected" else "Not selected",
                    tint = if (isSelected) colors.primaryAccent else colors.divider,
                    modifier = Modifier
                        .padding(top = 5.dp, end = 8.dp)
                        .size(18.dp)
                )
            }

            val displayText = if (isOmittedInEdition || text.isBlank()) {
                "[Omitted in main text of this edition]"
            } else {
                text
            }

            Text(
                text = buildAnnotatedString {
                    if (showVerseNumber) {
                        withStyle(
                            SpanStyle(
                                fontFamily = OriaTypographyTokens.verseNumber.fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (baseSizeSp * 0.63f).coerceIn(10f, 13f).sp,
                                color = colors.primaryAccent.copy(alpha = 0.92f),
                                baselineShift = BaselineShift.Superscript
                            )
                        ) {
                            append("$verseNumber\u00A0")
                        }
                    }
                    val startIdx = if (isBeingSpoken && spokenRange != null && !isOmittedInEdition && displayText.isNotEmpty()) {
                        spokenRange.first.coerceIn(0, displayText.length)
                    } else -1
                    val endIdx = if (startIdx >= 0 && spokenRange != null) {
                        (spokenRange.last + 1).coerceIn(startIdx, displayText.length)
                    } else -1
                    if (startIdx >= 0 && endIdx > startIdx) {
                        if (startIdx > 0) append(displayText.substring(0, startIdx))
                        withStyle(
                            SpanStyle(
                                background = colors.primaryAccent.copy(alpha = 0.28f),
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append(displayText.substring(startIdx, endIdx))
                        }
                        if (endIdx < displayText.length) append(displayText.substring(endIdx))
                    } else {
                        append(displayText)
                    }
                },
                style = scriptureStyle,
                modifier = Modifier.weight(1f)
            )

            if (isBookmarked || isFavourite || hasNote) {
                Spacer(modifier = Modifier.width(6.dp))
                Column(
                    modifier = Modifier.padding(top = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isFavourite) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Favourite",
                            tint = colors.error,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    if (isBookmarked) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = "Bookmarked",
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    if (hasNote) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "Has personal note",
                            tint = colors.secondaryAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NeumorphicProgressRing(
    progress: Float,
    centerLabel: String,
    centerSublabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    strokeWidth: Dp = 9.dp
) {
    val colors = OriaTheme.colors
    val clamped = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .size(size)
            .neumorphicInset(cornerRadius = 999.dp, colors = colors, depth = 3.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = colors.divider,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        colors.primaryAccent,
                        colors.secondaryAccent,
                        colors.primaryAccent
                    )
                ),
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(
            modifier = Modifier
                .size(size - strokeWidth * 2 - 20.dp)
                .clip(CircleShape),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
            Text(
                text = centerSublabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary
            )
        }
    }
}

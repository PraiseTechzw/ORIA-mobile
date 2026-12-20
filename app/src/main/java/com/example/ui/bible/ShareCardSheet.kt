package com.example.ui.bible

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.rememberOriaClipboardCopy
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaTypographyTokens
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.domain.share.ScriptureShareHelper
import com.example.domain.share.ShareCardAspectRatio
import com.example.domain.share.ShareCardStyle

@Composable
fun ShareCardSheet(
    quote: String,
    reference: String,
    translationCode: String,
    onDismiss: () -> Unit,
    onCopyReference: () -> Unit
) {
    val context = LocalContext.current
    val copyToClipboard = rememberOriaClipboardCopy("ORIA Scripture")
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var style by remember { mutableStateOf(ShareCardStyle.IVORY) }
    var aspectRatio by remember { mutableStateOf(ShareCardAspectRatio.PORTRAIT_4_5) }

    val animBgTop by animateColorAsState(Color(style.bgTop), tween(240), label = "share_bg_top")
    val animBgBottom by animateColorAsState(Color(style.bgBottom), tween(240), label = "share_bg_bottom")
    val animText by animateColorAsState(Color(style.textColor), tween(240), label = "share_text")
    val animAccent by animateColorAsState(Color(style.accentColor), tween(240), label = "share_accent")
    val animSubtle by animateColorAsState(Color(style.subtleColor), tween(240), label = "share_subtle")

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Share Scripture",
        subtitle = "${aspectRatio.widthPx}×${aspectRatio.heightPx} PNG · Text · Devotional Summary"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Format / Aspect Ratio Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShareCardAspectRatio.entries.forEach { ratio ->
                    val selected = aspectRatio == ratio
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .then(
                                if (selected) Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 2.dp)
                                else Modifier.neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                            )
                            .clip(RoundedCornerShape(tokens.radius.pill))
                            .clickable(role = Role.RadioButton) { aspectRatio = ratio }
                            .testTag("share_ratio_${ratio.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ratio.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                            color = if (selected) colors.primaryAccent else colors.textPrimary
                        )
                    }
                }
            }

            // Live Scaled Card Preview
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = when (aspectRatio) {
                            ShareCardAspectRatio.STORY_9_16 -> 205.dp
                            ShareCardAspectRatio.PORTRAIT_4_5 -> 255.dp
                            ShareCardAspectRatio.SQUARE_1_1 -> 240.dp
                        })
                        .aspectRatio(aspectRatio.previewRatio)
                        .clip(RoundedCornerShape(tokens.radius.xl))
                        .background(Brush.linearGradient(listOf(animBgTop, animBgBottom)))
                        .border(1.5.dp, animAccent.copy(alpha = 0.45f), RoundedCornerShape(tokens.radius.xl))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ORIA",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 4.sp, fontWeight = FontWeight.Bold),
                            color = animAccent
                        )
                        Box(modifier = Modifier.width(28.dp).height(1.dp).background(animAccent.copy(alpha = 0.6f)))
                        Text(
                            text = "“${quote.trim().trim('"', '“', '”')}”",
                            style = OriaTypographyTokens.scriptureBody.copy(
                                fontSize = if (quote.length > 180) 11.5.sp else 13.sp,
                                lineHeight = if (quote.length > 180) 17.sp else 19.sp
                            ),
                            color = animText,
                            textAlign = TextAlign.Center,
                            maxLines = 9,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(modifier = Modifier.width(24.dp).height(1.dp).background(animAccent.copy(alpha = 0.6f)))
                        Text(
                            text = reference,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = animAccent,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = translationCode.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = animSubtle
                        )
                    }
                }
            }

            // Scrollable 6-Style Swatches
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShareCardStyle.entries.forEach { st ->
                    val selected = style == st
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 78.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(tokens.radius.md))
                            .background(Brush.linearGradient(listOf(Color(st.bgTop), Color(st.bgBottom))))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) colors.primaryAccent else colors.divider,
                                shape = RoundedCornerShape(tokens.radius.md)
                            )
                            .clickable(role = Role.RadioButton) { style = st }
                            .padding(horizontal = 12.dp)
                            .testTag("share_style_${st.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = st.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(st.textColor)
                        )
                    }
                }
            }

            // Primary Image Card Action
            NeumorphicButton(
                text = "Share Image Card (${aspectRatio.label})",
                onClick = {
                    ScriptureShareHelper.renderAndShareImageCard(
                        context = context,
                        quote = quote,
                        reference = reference,
                        translationCode = translationCode,
                        style = style,
                        aspectRatio = aspectRatio
                    )
                    onDismiss()
                },
                leadingIcon = Icons.Outlined.Image,
                style = NeumorphicButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth(),
                testTag = "share_image_card_btn"
            )

            // Secondary Multi-Way Sharing Actions
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeumorphicButton(
                    text = "Share Text",
                    onClick = {
                        ScriptureShareHelper.sharePlainText(
                            context,
                            ScriptureShareHelper.formatCleanQuote(quote, reference, translationCode)
                        )
                        onDismiss()
                    },
                    leadingIcon = Icons.Outlined.Share,
                    style = NeumorphicButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f),
                    testTag = "share_text_btn"
                )
                NeumorphicButton(
                    text = "Reflection",
                    onClick = {
                        ScriptureShareHelper.shareDevotionalSummary(
                            context = context,
                            quote = quote,
                            reference = reference,
                            translationCode = translationCode
                        )
                        onDismiss()
                    },
                    leadingIcon = Icons.Outlined.AutoStories,
                    style = NeumorphicButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f),
                    testTag = "share_reflection_btn"
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeumorphicButton(
                    text = "Copy Quote",
                    onClick = {
                        copyToClipboard(ScriptureShareHelper.formatCleanQuote(quote, reference, translationCode))
                        onDismiss()
                    },
                    leadingIcon = Icons.Outlined.FormatQuote,
                    style = NeumorphicButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f),
                    testTag = "share_copy_quote_btn"
                )
                NeumorphicButton(
                    text = "Copy Ref",
                    onClick = {
                        onCopyReference()
                        onDismiss()
                    },
                    leadingIcon = Icons.Outlined.ContentCopy,
                    style = NeumorphicButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f),
                    testTag = "share_copy_ref_btn"
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

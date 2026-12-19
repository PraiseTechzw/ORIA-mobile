package com.example.ui.ai

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicCard
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.domain.ai.AiLanguage
import com.example.domain.ai.ReferenceVerificationSummary
import com.example.domain.bible.BibleSearchEngine

/**
 * Visually distinct inset block strictly for direct biblical quotations from installed translations.
 * Clearly separates canonical Scripture text from AI-generated explanations.
 */
@Composable
fun ScriptureQuoteBlock(
    reference: String,
    text: String,
    translationCode: String,
    onOpenReference: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    if (text.isBlank()) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 3.dp)
            .clip(RoundedCornerShape(tokens.radius.lg))
            .then(
                if (onOpenReference != null) Modifier.clickable(role = Role.Button) { onOpenReference() } else Modifier
            )
            .padding(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.primaryAccent)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DIRECT SCRIPTURE · ${reference.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                    if (translationCode.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(tokens.radius.pill))
                                .background(colors.primaryAccentSoft)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = translationCode,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.primaryAccent
                            )
                        }
                    }
                }
                Text(
                    text = "\"$text\"",
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = colors.textPrimary
                )
            }
        }
    }
}

@Composable
fun AiDisclosureBanner(
    text: String = "AI-generated study assistance — not Scripture or inspired revelation. Always verify claims against the surrounding Bible passage.",
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.radius.md))
            .background(colors.primaryAccentSoft.copy(alpha = 0.5f))
            .border(1.dp, colors.divider, RoundedCornerShape(tokens.radius.md))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = colors.primaryAccent,
            modifier = Modifier.size(16.dp).padding(top = 1.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
    }
}

@Composable
fun ShonaInstallNoticeBanner(
    onOpenTranslations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.radius.md))
            .background(colors.primaryAccentSoft.copy(alpha = 0.65f))
            .border(1.dp, colors.primaryAccent.copy(alpha = 0.35f), RoundedCornerShape(tokens.radius.md))
            .clickable(role = Role.Button) { onOpenTranslations() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Translate,
            contentDescription = null,
            tint = colors.primaryAccent,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ChiShona AI Active · Install Licensed SNA",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary
            )
            Text(
                text = "AI explanations run in Shona without fabricating verses. Tap to install the licensed Shona Bible (CC BY-SA 4.0) for verbatim quotes.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
fun AiLanguageTogglePill(
    language: AiLanguage,
    onSelect: (AiLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    Row(
        modifier = modifier
            .neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 2.dp)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AiLanguage.entries.forEach { lang ->
            val selected = lang == language
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 42.dp)
                    .testTag("ai_lang_${lang.code}")
                    .then(
                        if (selected) {
                            Modifier.neumorphicRaised(
                                cornerRadius = tokens.radius.pill,
                                elevation = OriaElevation.SUBTLE,
                                colors = colors,
                                customSurface = colors.surfaceElevated
                            )
                        } else Modifier
                    )
                    .clip(RoundedCornerShape(tokens.radius.pill))
                    .clickable(role = Role.RadioButton) { onSelect(lang) }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lang.shortCode,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) colors.primaryAccent else colors.textSecondary
                )
            }
        }
    }
}

@Composable
fun AiLoadingCard(
    label: String = "Reflecting on Scripture...",
    modifier: Modifier = Modifier
) {
    val colors = OriaTheme.tokens.colors
    val pulse by rememberInfiniteTransition(label = "ai_pulse").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    NeumorphicCard(elevation = OriaElevation.SUBTLE, modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = colors.primaryAccent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                modifier = Modifier.alpha(pulse)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReferenceChipFlow(
    references: List<String>,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        references.forEach { rawRef ->
            val parsed = BibleSearchEngine.parseReference(rawRef.substringBefore("—").substringBefore("-").trim())
            val clickable = parsed != null
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(RoundedCornerShape(tokens.radius.pill))
                    .background(if (clickable) colors.primaryAccentSoft else colors.surfacePressed)
                    .border(
                        1.dp,
                        if (clickable) colors.primaryAccent.copy(alpha = 0.3f) else colors.divider,
                        RoundedCornerShape(tokens.radius.pill)
                    )
                    .then(
                        if (parsed != null) {
                            Modifier.clickable(role = Role.Button) {
                                onOpenPassage(parsed.usfmCode, parsed.chapterNumber, parsed.startVerse ?: 1)
                            }
                        } else Modifier
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (clickable) {
                    Icon(
                        imageVector = Icons.Outlined.AutoStories,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = rawRef,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (clickable) colors.primaryAccent else colors.textSecondary
                )
            }
        }
    }
}

/**
 * Cleanly renders AI markdown-lite headings, bullets, and concise paragraphs without clutter.
 */
@Composable
fun AiReadableText(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = OriaTheme.tokens.colors
    val lines = text.lines()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lines.forEach { rawLine ->
            val line = rawLine.trim()
            when {
                line.isEmpty() -> Spacer(modifier = Modifier.height(2.dp))
                line.startsWith("### ") -> Text(
                    text = line.removePrefix("### ").replace("**", ""),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent,
                    modifier = Modifier.padding(top = 6.dp)
                )
                line.startsWith("## ") -> Text(
                    text = line.removePrefix("## ").replace("**", ""),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )
                line.startsWith("# ") -> Text(
                    text = line.removePrefix("# ").replace("**", ""),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )
                line.startsWith("- ") || line.startsWith("* ") -> Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(colors.primaryAccent)
                    )
                    Text(
                        text = line.drop(2).replace("**", ""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> Text(
                    text = line.replace("**", ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }
        }
    }
}

/**
 * Displays the result of validating AI-cited Scripture references directly against the local SQLite Bible.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerificationSummaryBadge(
    summary: ReferenceVerificationSummary,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (summary.totalCount == 0) return
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val allVerified = summary.unverifiedCount == 0
    val accent = if (allVerified) colors.success else colors.secondaryAccent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.radius.md))
            .background(accent.copy(alpha = 0.1f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(tokens.radius.md))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (allVerified) Icons.Outlined.VerifiedUser else Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (allVerified) {
                    "${summary.verifiedCount}/${summary.totalCount} refs verified in offline Bible"
                } else {
                    "${summary.verifiedCount}/${summary.totalCount} verified · ${summary.unverifiedCount} unverified"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            summary.items.take(8).forEach { item ->
                val chipAccent = if (item.existsInLocalBible) colors.primaryAccent else colors.error
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 32.dp)
                        .clip(RoundedCornerShape(tokens.radius.pill))
                        .background(
                            if (item.existsInLocalBible) colors.primaryAccentSoft else colors.error.copy(alpha = 0.12f)
                        )
                        .then(
                            if (item.existsInLocalBible) {
                                Modifier.clickable(role = Role.Button) {
                                    onOpenPassage(item.usfmCode, item.chapterNumber, item.startVerse)
                                }
                            } else Modifier
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (item.existsInLocalBible) item.normalizedLabel else "${item.rawLabel} (?)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = chipAccent
                    )
                }
            }
        }
    }
}


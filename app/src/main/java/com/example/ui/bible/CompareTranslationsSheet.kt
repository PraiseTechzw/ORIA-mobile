package com.example.ui.bible

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.components.EmptyState
import com.example.core.components.LoadingState
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicIconButton
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaReaderFont
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaTypographyTokens
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.toFontFamily
import com.example.data.local.TranslationEntity
import com.example.ui.ComparisonState

@Composable
fun CompareTranslationsSheet(
    state: ComparisonState,
    installedTranslations: List<TranslationEntity>,
    readerFont: OriaReaderFont,
    fontScale: Float,
    onDismiss: () -> Unit,
    onSelectPair: (leftCode: String, rightCode: String) -> Unit,
    onNavigateChapter: (forward: Boolean) -> Unit,
    onOpenLibrary: () -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = if (state.leftBookName.isNotBlank() && state.rightBookName.isNotBlank() && state.leftBookName != state.rightBookName) {
            "${state.leftBookName} / ${state.rightBookName} ${state.chapterNumber}"
        } else {
            "${state.leftBookName.ifBlank { state.usfmCode }} ${state.chapterNumber} · Parallel"
        },
        subtitle = "Synchronized verse-by-verse offline comparison"
    ) {
        if (installedTranslations.size < 2) {
            EmptyState(
                icon = Icons.AutoMirrored.Rounded.LibraryBooks,
                title = "Need two translations",
                message = "Install another verified Bible (such as WEB, ASV, Shona, or Ndebele) to read side by side offline.",
                actionLabel = "Open Translation Library",
                onAction = {
                    onDismiss()
                    onOpenLibrary()
                }
            )
            return@NeumorphicBottomSheet
        }

        // Translation Pair Selectors (strictly installed translations only)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Column {
                    Text(
                        text = "LEFT TRANSLATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(installedTranslations, key = { "L_${it.code}" }) { tr ->
                            val selected = tr.code == state.leftCode
                            PairChip(
                                label = tr.shortName,
                                selected = selected,
                                onClick = {
                                    val nextRight = if (state.rightCode == tr.code) {
                                        installedTranslations.first { it.code != tr.code }.code
                                    } else state.rightCode
                                    onSelectPair(tr.code, nextRight)
                                }
                            )
                        }
                    }
                }
                Column {
                    Text(
                        text = "RIGHT TRANSLATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(installedTranslations.filter { it.code != state.leftCode }, key = { "R_${it.code}" }) { tr ->
                            val selected = tr.code == state.rightCode
                            PairChip(
                                label = tr.shortName,
                                selected = selected,
                                onClick = { onSelectPair(state.leftCode, tr.code) }
                            )
                        }
                    }
                }
            }
            if (state.leftCode.isNotBlank() && state.rightCode.isNotBlank()) {
                NeumorphicIconButton(
                    icon = Icons.Rounded.SwapHoriz,
                    contentDescription = "Swap left and right translations",
                    onClick = { onSelectPair(state.rightCode, state.leftCode) },
                    tint = colors.primaryAccent,
                    elevation = OriaElevation.SUBTLE,
                    testTag = "compare_swap_btn"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            state.isLoading -> LoadingState(message = "Aligning verses by canonical reference...")
            state.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.5.dp)
                        .padding(16.dp)
                ) {
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
            else -> {
                val pairedRows = remember(state.leftVerses, state.rightVerses) {
                    val rightMap = state.rightVerses.associateBy { it.verseNumber }
                    val leftMap = state.leftVerses.associateBy { it.verseNumber }
                    val allNums = (leftMap.keys + rightMap.keys).sorted()
                    allNums.map { num -> Triple(num, leftMap[num], rightMap[num]) }
                }

                val bodySp = (14.5f * fontScale).coerceIn(13f, 20f)
                val bodyStyle = OriaTypographyTokens.scriptureBody.copy(
                    fontFamily = readerFont.toFontFamily(),
                    fontSize = bodySp.sp,
                    lineHeight = (bodySp * 1.48f).sp
                )

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val sideBySide = maxWidth >= 500.dp

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(pairedRows, key = { it.first }) { (verseNum, leftV, rightV) ->
                            NeumorphicCard(
                                elevation = OriaElevation.SUBTLE,
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Text(
                                    text = "Verse $verseNum",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.primaryAccent
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                if (sideBySide) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ParallelVerseBlock(
                                            label = state.leftCode,
                                            text = leftV?.text.orEmpty(),
                                            isOmitted = leftV == null || leftV.isOmittedInEdition || leftV.text.isBlank(),
                                            textStyle = bodyStyle,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .fillMaxHeight()
                                                .background(colors.divider)
                                        )
                                        ParallelVerseBlock(
                                            label = state.rightCode,
                                            text = rightV?.text.orEmpty(),
                                            isOmitted = rightV == null || rightV.isOmittedInEdition || rightV.text.isBlank(),
                                            textStyle = bodyStyle,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    ParallelVerseBlock(
                                        label = state.leftCode,
                                        text = leftV?.text.orEmpty(),
                                        isOmitted = leftV == null || leftV.isOmittedInEdition || leftV.text.isBlank(),
                                        textStyle = bodyStyle,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(colors.divider)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    ParallelVerseBlock(
                                        label = state.rightCode,
                                        text = rightV?.text.orEmpty(),
                                        isOmitted = rightV == null || rightV.isOmittedInEdition || rightV.text.isBlank(),
                                        textStyle = bodyStyle,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeumorphicButton(
                        text = "Prev Ch",
                        onClick = { onNavigateChapter(false) },
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                        style = NeumorphicButtonStyle.SECONDARY,
                        enabled = state.chapterNumber > 1,
                        modifier = Modifier.weight(1f),
                        testTag = "compare_prev_ch_btn"
                    )
                    NeumorphicButton(
                        text = "Next Ch",
                        onClick = { onNavigateChapter(true) },
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        style = NeumorphicButtonStyle.SECONDARY,
                        enabled = state.chapterNumber < state.maxChapters,
                        modifier = Modifier.weight(1f),
                        testTag = "compare_next_ch_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun ParallelVerseBlock(
    label: String,
    text: String,
    isOmitted: Boolean,
    textStyle: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier
) {
    val colors = OriaTheme.colors
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.secondaryAccent
        )
        Text(
            text = if (isOmitted) "[Omitted in main text of this edition]" else text,
            style = textStyle.copy(
                fontStyle = if (isOmitted) FontStyle.Italic else FontStyle.Normal
            ),
            color = if (isOmitted) colors.textTertiary else colors.textPrimary
        )
    }
}

@Composable
private fun PairChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 58.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(tokens.radius.pill))
            .then(
                if (selected) {
                    Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 2.5.dp)
                } else {
                    Modifier.background(colors.surface, RoundedCornerShape(tokens.radius.pill))
                }
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) colors.primaryAccent else colors.textSecondary
        )
    }
}

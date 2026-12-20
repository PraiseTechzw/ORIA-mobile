package com.example.ui.study

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.components.EmptyState
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicDeleteActionSheet
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.RegisterScrollToTop
import com.example.core.designsystem.HighlightSwatch
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaTypographyTokens
import com.example.data.local.HighlightEntity
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.share.ScriptureShareHelper
import com.example.ui.OriaViewModel

@Composable
fun HighlightsManagerView(
    viewModel: OriaViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    val highlights by viewModel.highlights.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var selectedColorFilter by remember { mutableStateOf<String?>(null) }
    var groupByBook by remember { mutableStateOf(true) }
    var pendingDeleteHighlight by remember { mutableStateOf<HighlightEntity?>(null) }

    val customKeys = remember(highlights, settings.customHighlightColors) {
        val fromDb = highlights.mapNotNull { h -> h.customColorHex?.let { h.colorKey to it } }.toMap()
        val fromPrefs = settings.customHighlightColors.associate { hex -> "custom_${hex.toString(16)}" to hex }
        fromPrefs + fromDb
    }

    val filtered = remember(highlights, selectedColorFilter, query) {
        val q = query.trim().lowercase()
        highlights.filter { hl ->
            val matchColor = selectedColorFilter == null || hl.colorKey == selectedColorFilter
            val matchQuery = q.isEmpty() ||
                hl.bookName.lowercase().contains(q) ||
                hl.verseText.lowercase().contains(q) ||
                "${hl.chapterNumber}:${hl.verseNumber}".contains(q)
            matchColor && matchQuery
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { h ->
            CanonicalBibleCatalog.byUsfmCode[h.usfmCode]?.englishName ?: h.bookName
        }.entries.sortedBy { entry ->
            CanonicalBibleCatalog.byEnglishName[entry.key.lowercase()]?.order ?: 999
        }
    }

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
    ) {
        item(key = "hl_search") {
            NeumorphicInput(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search highlighted verses or books",
                leadingIcon = Icons.Rounded.Search,
                onClear = { query = "" },
                testTag = "highlights_search_input"
            )
        }
        // Controls Row (Group toggle + Export)
        item(key = "hl_controls") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyPillChip(
                        label = "Group by Book",
                        selected = groupByBook,
                        onClick = { groupByBook = true }
                    )
                    StudyPillChip(
                        label = "All (${filtered.size})",
                        selected = !groupByBook,
                        onClick = { groupByBook = false }
                    )
                }
                NeumorphicIconButton(
                    icon = Icons.Outlined.FileUpload,
                    contentDescription = "Export highlights as Markdown",
                    onClick = {
                        if (highlights.isEmpty()) viewModel.notifyMessage("No highlights to export")
                        else ScriptureShareHelper.exportHighlightsMarkdown(context, highlights)
                    }
                )
            }
        }

        // Preset + Custom Color Filter Chips
        item(key = "hl_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    StudyPillChip(
                        label = "All Colors",
                        selected = selectedColorFilter == null,
                        onClick = { selectedColorFilter = null }
                    )
                }
                items(HighlightSwatch.entries) { swatch ->
                    StudyPillChip(
                        label = swatch.label,
                        selected = selectedColorFilter == swatch.key,
                        leadingDotColor = colors.highlightColorFor(swatch.key),
                        onClick = {
                            selectedColorFilter = if (selectedColorFilter == swatch.key) null else swatch.key
                        }
                    )
                }
                items(customKeys.entries.toList(), key = { it.key }) { (key, argb) ->
                    StudyPillChip(
                        label = "Custom",
                        selected = selectedColorFilter == key,
                        leadingDotColor = Color(argb.toInt()),
                        onClick = {
                            selectedColorFilter = if (selectedColorFilter == key) null else key
                        }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "hl_empty") {
                EmptyState(
                    icon = Icons.Outlined.Highlight,
                    title = "No highlights yet",
                    message = "Tap any verse while reading to mark it with archival or custom highlight ink."
                )
            }
        } else if (groupByBook) {
            grouped.forEach { (bookTitle, list) ->
                item(key = "hl_hdr_$bookTitle") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${bookTitle.uppercase()} (${list.size})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                }
                items(list.sortedWith(compareBy({ it.chapterNumber }, { it.verseNumber })), key = { "hl_${it.id}" }) { hl ->
                    HighlightVerseCard(
                        hl = hl,
                        onOpen = {
                            val usfm = hl.usfmCode.ifBlank {
                                CanonicalBibleCatalog.byEnglishName[hl.bookName.lowercase()]?.usfmCode ?: "PSA"
                            }
                            onOpenPassage(usfm, hl.chapterNumber, hl.verseNumber)
                        },
                        onRemove = { pendingDeleteHighlight = hl }
                    )
                }
            }
        } else {
            items(filtered, key = { "hl_${it.id}" }) { hl ->
                HighlightVerseCard(
                    hl = hl,
                    onOpen = {
                        val usfm = hl.usfmCode.ifBlank {
                            CanonicalBibleCatalog.byEnglishName[hl.bookName.lowercase()]?.usfmCode ?: "PSA"
                        }
                        onOpenPassage(usfm, hl.chapterNumber, hl.verseNumber)
                    },
                    onRemove = { pendingDeleteHighlight = hl }
                )
            }
        }
    }

    pendingDeleteHighlight?.let { hl ->
        NeumorphicDeleteActionSheet(
            title = "Remove highlight?",
            message = "Clear highlight ink from ${hl.bookName} ${hl.chapterNumber}:${hl.verseNumber}.",
            confirmLabel = "Remove Highlight",
            onConfirm = {
                viewModel.removeHighlight(hl.verseId)
                pendingDeleteHighlight = null
            },
            onDismiss = { pendingDeleteHighlight = null }
        )
    }
}

@Composable
private fun HighlightVerseCard(
    hl: HighlightEntity,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val swatchColor = hl.customColorHex?.let { Color(it.toInt()).copy(alpha = 0.42f) }
        ?: colors.highlightColorFor(hl.colorKey)
        ?: colors.primaryAccentSoft
    val dotColor = hl.customColorHex?.let { Color(it.toInt()) }
        ?: colors.highlightColorFor(hl.colorKey)
        ?: colors.primaryAccent

    NeumorphicCard(elevation = OriaElevation.SUBTLE, onClick = onOpen) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .border(1.dp, colors.divider, CircleShape)
                )
                Text(
                    text = "${hl.bookName} ${hl.chapterNumber}:${hl.verseNumber} · ${hl.translationCode}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
            }
            NeumorphicIconButton(
                icon = Icons.Outlined.DeleteOutline,
                contentDescription = "Remove highlight",
                onClick = onRemove,
                elevation = OriaElevation.NONE
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.radius.sm))
                .background(swatchColor)
                .padding(10.dp)
        ) {
            Text(
                text = hl.verseText,
                style = OriaTypographyTokens.scriptureBody.copy(fontSize = 15.sp, lineHeight = 22.sp),
                color = colors.textPrimary
            )
        }
    }
}

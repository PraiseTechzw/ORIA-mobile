package com.example.ui.study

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.components.HideTabBarWhile
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicDeleteActionSheet
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.NeumorphicOverflowMenu
import com.example.core.components.OriaActionSheetOption
import com.example.core.components.RegisterScrollToTop
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.data.local.MemoryVerseEntity
import com.example.domain.memory.MemoryPracticeMode
import com.example.domain.memory.ReviewRating
import com.example.domain.memory.ScriptureMemoryEngine
import com.example.ui.OriaViewModel
import kotlin.math.roundToInt

private enum class MemoryFilter(val label: String) {
    ALL("All"),
    DUE("Due"),
    LEARNING("Learning"),
    MASTERED("Mastered")
}

@Composable
fun MemoryVersesView(
    viewModel: OriaViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val cards by viewModel.memoryVerses.collectAsStateWithLifecycle()
    val nowMs = remember { System.currentTimeMillis() }

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(MemoryFilter.ALL) }
    var selectedCollection by remember { mutableStateOf<String?>(null) }
    var activeCard by remember { mutableStateOf<MemoryVerseEntity?>(null) }
    var pendingDeleteCard by remember { mutableStateOf<MemoryVerseEntity?>(null) }

    HideTabBarWhile(activeCard != null)

    val collections = remember(cards) {
        cards.map { it.collectionLabel }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val dueCount = remember(cards, nowMs) { cards.count { it.nextReviewAt <= nowMs } }
    val masteredCount = remember(cards) { cards.count { it.masteryLevel == "MASTERED" } }

    val filtered = remember(cards, filter, selectedCollection, nowMs, query) {
        val q = query.trim().lowercase()
        cards.filter { card ->
            val matchesStatus = when (filter) {
                MemoryFilter.ALL -> true
                MemoryFilter.DUE -> card.nextReviewAt <= nowMs
                MemoryFilter.LEARNING -> card.masteryLevel == "NEW" || card.masteryLevel == "LEARNING" || card.masteryLevel == "REVIEWING"
                MemoryFilter.MASTERED -> card.masteryLevel == "MASTERED"
            }
            val matchesCollection = selectedCollection == null || card.collectionLabel == selectedCollection
            val matchesQuery = q.isEmpty() ||
                card.referenceLabel.lowercase().contains(q) ||
                card.verseText.lowercase().contains(q) ||
                card.collectionLabel.lowercase().contains(q)
            matchesStatus && matchesCollection && matchesQuery
        }
    }

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // KPI Strip
        item(key = "memory_kpi") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MemoryStatTile("DUE NOW", dueCount.toString(), highlight = dueCount > 0, modifier = Modifier.weight(1f))
                MemoryStatTile("MASTERED", masteredCount.toString(), highlight = false, modifier = Modifier.weight(1f))
                MemoryStatTile("TOTAL", cards.size.toString(), highlight = false, modifier = Modifier.weight(1f))
            }
        }

        // Action Bar
        item(key = "memory_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NeumorphicInput(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search memory verses or collections",
                    leadingIcon = Icons.Rounded.Search,
                    onClear = { query = "" },
                    testTag = "memory_search_input"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(MemoryFilter.entries) { f ->
                        StudyPillChip(
                            label = f.label,
                            selected = filter == f,
                            onClick = { filter = f },
                            testTag = "memory_filter_${f.name.lowercase()}"
                        )
                    }
                }
                if (collections.size > 1) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item(key = "col_all") {
                            StudyPillChip(
                                label = "All Collections",
                                selected = selectedCollection == null,
                                onClick = { selectedCollection = null },
                                testTag = "memory_col_all"
                            )
                        }
                        items(collections, key = { "col_$it" }) { col ->
                            StudyPillChip(
                                label = col,
                                selected = selectedCollection == col,
                                onClick = { selectedCollection = if (selectedCollection == col) null else col },
                                testTag = "memory_col_${col.lowercase().replace(' ', '_')}"
                            )
                        }
                    }
                }
            }
        }

        if (cards.isEmpty()) {
            item(key = "memory_empty") {
                NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Scripture Memorisation Deck",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Practice with SM-2 spaced repetition using Flashcards, First-Letter Clues, Fill-in-the-Blanks, and Typed Recall. Load 14 foundational verses from your installed Bible or tap \"Memorize\" on any verse in the reader.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        NeumorphicButton(
                            text = "Load 14 Starter Verses",
                            style = NeumorphicButtonStyle.PRIMARY,
                            onClick = { viewModel.seedStarterMemoryPack() },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "memory_load_starter_btn"
                        )
                    }
                }
            }
        } else {
            if (dueCount > 0) {
                item(key = "memory_practice_due_cta") {
                    NeumorphicButton(
                        text = "Practice Next Due Verse ($dueCount due)",
                        leadingIcon = Icons.Rounded.PlayArrow,
                        style = NeumorphicButtonStyle.PRIMARY,
                        onClick = {
                            activeCard = cards.filter { it.nextReviewAt <= nowMs }.minByOrNull { it.nextReviewAt }
                                ?: cards.firstOrNull()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "memory_practice_due_btn"
                    )
                }
            }

            if (filtered.isEmpty()) {
                item(key = "memory_filtered_empty") {
                    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                        Text(
                            text = "No verses match the \"${filter.label}\" filter right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { card ->
                    val isDue = card.nextReviewAt <= nowMs
                    NeumorphicCard(
                        elevation = OriaElevation.SOFT,
                        accentRim = isDue,
                        onClick = { activeCard = card },
                        testTag = "memory_card_${card.id}"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = card.referenceLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${card.collectionLabel} · ${card.translationCode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                            MasteryBadge(level = card.masteryLevel, isDue = isDue)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "\"${card.verseText}\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = colors.textSecondary,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatDueStatus(card, nowMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDue) colors.primaryAccent else colors.textTertiary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.AutoStories,
                                    contentDescription = "Open in Bible Reader",
                                    onClick = { onOpenPassage(card.usfmCode, card.chapterNumber, card.startVerse) },
                                    elevation = OriaElevation.NONE
                                )
                                NeumorphicIconButton(
                                    icon = Icons.Rounded.PlayArrow,
                                    contentDescription = "Practice verse",
                                    tint = colors.primaryAccent,
                                    onClick = { activeCard = card },
                                    elevation = OriaElevation.NONE
                                )
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove from memory deck",
                                    tint = colors.error,
                                    onClick = { pendingDeleteCard = card },
                                    elevation = OriaElevation.NONE
                                )
                                NeumorphicOverflowMenu(
                                    contentDescription = "Memory verse options",
                                    items = listOf(
                                        OriaActionSheetOption(
                                            label = "Practice now",
                                            icon = Icons.Rounded.PlayArrow,
                                            onClick = { activeCard = card }
                                        ),
                                        OriaActionSheetOption(
                                            label = "Open in Bible",
                                            icon = Icons.Outlined.AutoStories,
                                            onClick = { onOpenPassage(card.usfmCode, card.chapterNumber, card.startVerse) }
                                        ),
                                        OriaActionSheetOption(
                                            label = "Remove from deck",
                                            icon = Icons.Outlined.DeleteOutline,
                                            isDestructive = true,
                                            onClick = { pendingDeleteCard = card }
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeCard?.let { card ->
        MemoryPracticeModal(
            card = card,
            onDismiss = { activeCard = null },
            onListenAudio = {
                viewModel.toggleAudio("MEM_${card.id}", "${card.referenceLabel}. ${card.verseText}")
            },
            onRate = { rating, accuracy ->
                viewModel.reviewMemoryCard(card, rating, accuracy)
                activeCard = null
            }
        )
    }

    pendingDeleteCard?.let { card ->
        NeumorphicDeleteActionSheet(
            title = "Remove ${card.referenceLabel}?",
            message = "This removes the verse and its SM-2 review schedule from your memory deck.",
            confirmLabel = "Remove Verse",
            onConfirm = {
                viewModel.deleteMemoryCard(card.id)
                pendingDeleteCard = null
            },
            onDismiss = { pendingDeleteCard = null }
        )
    }
}

@Composable
private fun MemoryStatTile(
    label: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = OriaTheme.tokens.colors
    NeumorphicCard(
        elevation = OriaElevation.SUBTLE,
        accentRim = highlight,
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = if (highlight) colors.primaryAccent else colors.textPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary
            )
        }
    }
}

@Composable
private fun MasteryBadge(level: String, isDue: Boolean) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val badgeColor = when {
        level == "MASTERED" -> colors.success
        isDue -> colors.primaryAccent
        level == "REVIEWING" -> colors.secondaryAccent
        else -> colors.textSecondary
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(tokens.radius.pill))
            .background(badgeColor.copy(alpha = 0.14f))
            .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(tokens.radius.pill))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = if (isDue && level != "MASTERED") "DUE" else level,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = badgeColor
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemoryPracticeModal(
    card: MemoryVerseEntity,
    onDismiss: () -> Unit,
    onListenAudio: () -> Unit,
    onRate: (ReviewRating, Float) -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    var mode by remember(card.id) { mutableStateOf(MemoryPracticeMode.FLASHCARD) }
    var revealed by remember(card.id, mode) { mutableStateOf(false) }
    var typedAttempt by remember(card.id, mode) { mutableStateOf("") }
    var checkedAccuracy by remember(card.id, mode) { mutableStateOf<Float?>(null) }

    val scrambledBank = remember(card.id, card.verseText) {
        ScriptureMemoryEngine.buildScrambledTokens(card.verseText, seed = card.id.hashCode().toLong())
    }
    var pickedIndices by remember(card.id, mode) { mutableStateOf<List<Int>>(emptyList()) }

    val firstLetterClue = remember(card.verseText) {
        ScriptureMemoryEngine.generateFirstLetterClue(card.verseText)
    }
    val blankClue = remember(card.verseText) {
        ScriptureMemoryEngine.generateBlankClue(card.verseText, hideEvery = 3)
    }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = card.referenceLabel,
        subtitle = "${card.collectionLabel} · ${card.translationCode} · Interval ${card.intervalDays}d"
    ) {
        // 4 Practice Mode Selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MemoryPracticeMode.entries) { m ->
                StudyPillChip(
                    label = m.label,
                    selected = mode == m,
                    onClick = { mode = m },
                    testTag = "memory_mode_${m.name.lowercase()}"
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 3.dp)
                .clip(RoundedCornerShape(tokens.radius.lg))
                .clickable(role = Role.Button) { revealed = !revealed }
                .padding(16.dp)
        ) {
            when (mode) {
                MemoryPracticeMode.FLASHCARD -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (revealed) "ACTUAL VERSE" else "RECITE ALOUD, THEN TAP TO REVEAL",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent
                        )
                        Text(
                            text = if (revealed) "\"${card.verseText}\"" else "What does ${card.referenceLabel} say?",
                            style = if (revealed) MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic) else MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }
                }
                MemoryPracticeMode.FIRST_LETTER -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (revealed) "REVEALED VERSE" else "FIRST-LETTER CLUES (TAP TO REVEAL)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent
                        )
                        Text(
                            text = if (revealed) card.verseText else firstLetterClue,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary
                        )
                    }
                }
                MemoryPracticeMode.FILL_BLANK -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (revealed) "COMPLETED VERSE" else "FILL THE BLANKS (${blankClue.second.size} HIDDEN)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent
                        )
                        Text(
                            text = if (revealed) card.verseText else blankClue.first,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary
                        )
                        if (revealed && blankClue.second.isNotEmpty()) {
                            Text(
                                text = "Missing words: ${blankClue.second.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.success
                            )
                        }
                    }
                }
                MemoryPracticeMode.WORD_SCRAMBLE -> {
                    val builtText = pickedIndices.joinToString(" ") { scrambledBank[it] }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (revealed) "ACTUAL VERSE" else "TAP WORD CHIPS BELOW TO RECONSTRUCT",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent
                        )
                        Text(
                            text = when {
                                revealed -> "\"${card.verseText}\""
                                builtText.isNotBlank() -> builtText
                                else -> "Your reconstructed verse will appear here..."
                            },
                            style = if (revealed) MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic) else MaterialTheme.typography.bodyLarge,
                            color = if (builtText.isBlank() && !revealed) colors.textTertiary else colors.textPrimary
                        )
                    }
                }
                MemoryPracticeMode.TYPED_RECALL -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "TYPE FROM MEMORY",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent
                        )
                        if (revealed) {
                            Text(
                                text = "\"${card.verseText}\"",
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                color = colors.textPrimary
                            )
                        } else {
                            Text(
                                text = "Type ${card.referenceLabel} below, then check accuracy.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        if (mode == MemoryPracticeMode.WORD_SCRAMBLE) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                scrambledBank.forEachIndexed { idx, word ->
                    val used = idx in pickedIndices
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(tokens.radius.md))
                            .background(if (used) colors.surfacePressed else colors.primaryAccentSoft)
                            .border(
                                1.dp,
                                if (used) colors.divider else colors.primaryAccent.copy(alpha = 0.45f),
                                RoundedCornerShape(tokens.radius.md)
                            )
                            .clickable(enabled = !used, role = Role.Button) {
                                pickedIndices = pickedIndices + idx
                                checkedAccuracy = null
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = word,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (used) colors.textTertiary else colors.textPrimary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeumorphicButton(
                    text = "Undo",
                    leadingIcon = Icons.AutoMirrored.Rounded.Undo,
                    enabled = pickedIndices.isNotEmpty(),
                    style = NeumorphicButtonStyle.SECONDARY,
                    onClick = { pickedIndices = pickedIndices.dropLast(1); checkedAccuracy = null },
                    modifier = Modifier.weight(1f)
                )
                NeumorphicButton(
                    text = "Check Order",
                    enabled = pickedIndices.isNotEmpty(),
                    style = NeumorphicButtonStyle.SECONDARY,
                    onClick = {
                        val attempt = pickedIndices.joinToString(" ") { scrambledBank[it] }
                        val exactSeq = attempt.equals(card.verseText.trim().replace(Regex("\\s+"), " "), ignoreCase = true)
                        val acc = if (exactSeq) 1f else ScriptureMemoryEngine.calculateRecallAccuracy(card.verseText, attempt) * 0.85f
                        checkedAccuracy = acc
                        revealed = true
                    },
                    modifier = Modifier.weight(1.3f),
                    testTag = "memory_check_scramble_btn"
                )
            }
            checkedAccuracy?.let { acc ->
                val pct = (acc * 100f).roundToInt()
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (pct == 100) "Perfect Reconstruction (100%)!" else "Reconstruction Accuracy: $pct%",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (pct >= 85) colors.success else colors.primaryAccent
                )
            }
        }

        if (mode == MemoryPracticeMode.TYPED_RECALL) {
            Spacer(modifier = Modifier.height(10.dp))
            NeumorphicInput(
                value = typedAttempt,
                onValueChange = { typedAttempt = it },
                placeholder = "Type the verse from memory...",
                singleLine = false,
                minHeight = 96.dp,
                maxLines = 5,
                testTag = "memory_typed_input"
            )
            Spacer(modifier = Modifier.height(8.dp))
            NeumorphicButton(
                text = "Check Recall Accuracy",
                enabled = typedAttempt.isNotBlank(),
                style = NeumorphicButtonStyle.SECONDARY,
                onClick = {
                    val acc = ScriptureMemoryEngine.calculateRecallAccuracy(card.verseText, typedAttempt)
                    checkedAccuracy = acc
                    revealed = true
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "memory_check_recall_btn"
            )
            checkedAccuracy?.let { acc ->
                val pct = (acc * 100f).roundToInt()
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Word Recall Accuracy: $pct%",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (pct >= 80) colors.success else colors.primaryAccent
                )
            }
        } else if (mode != MemoryPracticeMode.WORD_SCRAMBLE) {
            Spacer(modifier = Modifier.height(10.dp))
            NeumorphicButton(
                text = if (revealed) "Hide Answer" else "Reveal Verse",
                style = NeumorphicButtonStyle.SECONDARY,
                onClick = { revealed = !revealed },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        NeumorphicButton(
            text = "Audio Repetition (TTS)",
            leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
            style = NeumorphicButtonStyle.SECONDARY,
            onClick = onListenAudio,
            modifier = Modifier.fillMaxWidth(),
            testTag = "memory_audio_repeat_btn"
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "RATE YOUR RECALL (SCHEDULES NEXT SM-2 REVIEW)",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textTertiary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReviewRating.entries.forEach { rating ->
                val accuracyForRating = checkedAccuracy ?: if (rating.quality >= 3) 1f else 0.3f
                val preview = ScriptureMemoryEngine.scheduleReview(card, rating, accuracyForRating)
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 72.dp, minHeight = 48.dp)
                        .testTag("memory_rate_${rating.name.lowercase()}")
                        .clip(RoundedCornerShape(tokens.radius.lg))
                        .background(
                            when (rating) {
                                ReviewRating.AGAIN -> colors.error.copy(alpha = 0.14f)
                                ReviewRating.HARD -> colors.secondaryAccent.copy(alpha = 0.14f)
                                ReviewRating.GOOD -> colors.primaryAccentSoft
                                ReviewRating.EASY -> colors.success.copy(alpha = 0.14f)
                            }
                        )
                        .border(
                            1.dp,
                            when (rating) {
                                ReviewRating.AGAIN -> colors.error.copy(alpha = 0.45f)
                                ReviewRating.HARD -> colors.secondaryAccent.copy(alpha = 0.45f)
                                ReviewRating.GOOD -> colors.primaryAccent.copy(alpha = 0.45f)
                                ReviewRating.EASY -> colors.success.copy(alpha = 0.45f)
                            },
                            RoundedCornerShape(tokens.radius.lg)
                        )
                        .clickable(role = Role.Button) { onRate(rating, accuracyForRating) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = rating.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${preview.intervalDays}d",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

private fun formatDueStatus(card: MemoryVerseEntity, nowMs: Long): String {
    val diffMs = card.nextReviewAt - nowMs
    if (diffMs <= 0L) {
        return if (card.totalReviews == 0) "Ready for first review" else "Due for review today"
    }
    val days = ((diffMs + 86_399_999L) / 86_400_000L).coerceAtLeast(1L)
    return if (days == 1L) "Next review in 1 day" else "Next review in $days days"
}

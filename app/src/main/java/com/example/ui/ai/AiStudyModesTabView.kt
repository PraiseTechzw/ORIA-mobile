package com.example.ui.ai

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.components.ErrorState
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.RegisterScrollToTop
import com.example.core.components.rememberOriaClipboardCopy
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.data.local.TranslationEntity
import com.example.domain.ai.AiCuratedLists
import com.example.domain.ai.AiJsonParsers
import com.example.domain.ai.AiLanguage
import com.example.domain.ai.AiStudyMode
import com.example.domain.ai.ContextualVerseAnalysis
import com.example.domain.bible.BibleSearchEngine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiStudyModesTabView(
    uiState: AiCompanionUiState,
    installedTranslations: List<TranslationEntity>,
    aiViewModel: AiCompanionViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    onOpenTranslations: () -> Unit,
    onNotify: (String) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val copyToClipboard = rememberOriaClipboardCopy("ORIA Study")
    val mode = uiState.selectedStudyMode

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 6 Study Mode Selector Pills
        item(key = "mode_selector") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiStudyMode.entries) { m ->
                    val selected = m == mode
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ai_study_mode_${m.name.lowercase()}")
                            .then(
                                if (selected) {
                                    Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 3.dp)
                                } else {
                                    Modifier.neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                                }
                            )
                            .clip(RoundedCornerShape(tokens.radius.pill))
                            .clickable(role = Role.Button) { aiViewModel.selectStudyMode(m) }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = m.shortLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) colors.primaryAccent else colors.textSecondary
                        )
                    }
                }
            }
        }

        if (uiState.language == AiLanguage.SHONA && !uiState.isShonaInstalled) {
            item(key = "shona_warn") {
                ShonaInstallNoticeBanner(onOpenTranslations = onOpenTranslations)
            }
        }

        // Input Card for the selected mode
        item(key = "mode_input") {
            NeumorphicCard(elevation = OriaElevation.SOFT) {
                Text(
                    text = mode.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = mode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                val placeholder = when (mode) {
                    AiStudyMode.VERSE_STUDY -> "e.g., John 3:16 or Psalm 23:1"
                    AiStudyMode.CHAPTER_STUDY -> "e.g., Romans 8 or Psalm 23"
                    AiStudyMode.BOOK_STUDY -> "e.g., Philippians or Ruth"
                    AiStudyMode.CHARACTER_STUDY -> "e.g., Esther, Peter, or David"
                    AiStudyMode.TOPIC_STUDY -> "e.g., Forgiveness, Grace, Wisdom"
                    AiStudyMode.COMPARATIVE_STUDY -> "e.g., John 1:1 or Psalm 23:1-6"
                }

                NeumorphicInput(
                    value = uiState.studyTargetInput,
                    onValueChange = { aiViewModel.updateStudyTargetInput(it) },
                    placeholder = placeholder,
                    singleLine = true,
                    imeAction = ImeAction.Search,
                    onImeAction = { aiViewModel.runStudyMode(mode, uiState.studyTargetInput) },
                    testTag = "ai_study_target_input"
                )

                // Quick-Pick Chips depending on mode
                when (mode) {
                    AiStudyMode.TOPIC_STUDY -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AiCuratedLists.studyTopics.forEach { topic ->
                                StudyQuickChip(
                                    label = topic,
                                    selected = uiState.studyTargetInput.equals(topic, ignoreCase = true),
                                    onClick = { aiViewModel.updateStudyTargetInput(topic) }
                                )
                            }
                        }
                    }
                    AiStudyMode.CHARACTER_STUDY -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AiCuratedLists.notableCharacters.forEach { person ->
                                StudyQuickChip(
                                    label = person,
                                    selected = uiState.studyTargetInput.equals(person, ignoreCase = true),
                                    onClick = { aiViewModel.updateStudyTargetInput(person) }
                                )
                            }
                        }
                    }
                    AiStudyMode.COMPARATIVE_STUDY -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "COMPARE WITH INSTALLED TRANSLATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textTertiary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(installedTranslations, key = { it.code }) { tr ->
                                StudyQuickChip(
                                    label = tr.code,
                                    selected = uiState.studyCompareTranslation == tr.code,
                                    onClick = {
                                        aiViewModel.selectStudyCompareTranslation(
                                            if (uiState.studyCompareTranslation == tr.code) "" else tr.code
                                        )
                                    }
                                )
                            }
                        }
                    }
                    else -> Unit
                }

                Spacer(modifier = Modifier.height(12.dp))
                val isLoading = uiState.studyModeState is StudyModeResultState.Loading ||
                    uiState.studyModeState is StudyModeResultState.StreamingText
                NeumorphicButton(
                    text = if (isLoading) "Analyzing..." else "Begin ${mode.label}",
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    enabled = !isLoading && uiState.studyTargetInput.isNotBlank(),
                    onClick = { aiViewModel.runStudyMode(mode, uiState.studyTargetInput) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ai_run_study_mode_btn"
                )
            }
        }

        // Result Display
        when (val result = uiState.studyModeState) {
            StudyModeResultState.Idle -> item(key = "mode_disclosure") {
                AiDisclosureBanner()
            }
            StudyModeResultState.Loading -> item(key = "mode_loading") {
                AiLoadingCard("Preparing ${mode.label.lowercase()}...")
            }
            is StudyModeResultState.StreamingText -> item(key = "mode_stream") {
                NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
                    Text(
                        text = "${result.mode.label.uppercase()} · STREAMING",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    AiReadableText(text = result.text)
                }
            }
            is StudyModeResultState.TextSuccess -> item(key = "mode_text_success") {
                NeumorphicCard(elevation = OriaElevation.SOFT) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${result.mode.label}: ${result.target}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            NeumorphicIconButton(
                                icon = Icons.Outlined.BookmarkAdd,
                                contentDescription = "Save study to notebook",
                                onClick = {
                                    aiViewModel.saveStudyResultToNotebook(
                                        title = "${result.mode.label}: ${result.target}",
                                        body = result.text,
                                        reference = result.quoteRef
                                    )
                                    onNotify("Saved to Study Notebook")
                                },
                                elevation = OriaElevation.NONE
                            )
                            NeumorphicIconButton(
                                icon = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy study",
                                onClick = {
                                    copyToClipboard(result.text)
                                    onNotify("Study copied")
                                },
                                elevation = OriaElevation.NONE
                            )
                        }
                    }
                    if (result.quoteText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val parsed = BibleSearchEngine.parseReference(result.quoteRef)
                        ScriptureQuoteBlock(
                            reference = result.quoteRef,
                            text = result.quoteText,
                            translationCode = result.quoteTranslation,
                            onOpenReference = parsed?.let { p ->
                                { onOpenPassage(p.usfmCode, p.chapterNumber, p.startVerse ?: 1) }
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AiReadableText(text = result.text)
                    uiState.studyVerification?.takeIf { it.totalCount > 0 }?.let { summary ->
                        Spacer(modifier = Modifier.height(8.dp))
                        VerificationSummaryBadge(summary = summary, onOpenPassage = onOpenPassage)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AiDisclosureBanner()
                }
            }
            is StudyModeResultState.VerseAnalysisSuccess -> item(key = "verse_analysis_card") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.studyVerification?.takeIf { it.totalCount > 0 }?.let { summary ->
                        VerificationSummaryBadge(summary = summary, onOpenPassage = onOpenPassage)
                    }
                    ContextualVerseAnalysisCard(
                        analysis = result.analysis,
                        onOpenPassage = onOpenPassage,
                        onCopy = {
                            copyToClipboard(AiJsonParsers.formatContextualAnalysisAsMarkdown(result.analysis))
                            onNotify("10-part analysis copied")
                        },
                        onSaveNote = {
                            aiViewModel.saveStudyResultToNotebook(
                                title = "Verse Study: ${result.analysis.reference}",
                                body = AiJsonParsers.formatContextualAnalysisAsMarkdown(result.analysis),
                                reference = result.analysis.reference
                            )
                            onNotify("Saved to Study Notebook")
                        },
                        onExploreTheme = { theme ->
                            aiViewModel.selectStudyMode(AiStudyMode.TOPIC_STUDY)
                            aiViewModel.updateStudyTargetInput(theme)
                            aiViewModel.runStudyMode(AiStudyMode.TOPIC_STUDY, theme)
                        }
                    )
                }
            }
            is StudyModeResultState.Error -> item(key = "mode_err") {
                ErrorState(
                    title = "Study Unavailable",
                    message = result.message,
                    retryLabel = "Retry",
                    onRetry = { aiViewModel.runStudyMode(mode, uiState.studyTargetInput) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContextualVerseAnalysisCard(
    analysis: ContextualVerseAnalysis,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    onCopy: () -> Unit,
    onSaveNote: () -> Unit,
    onExploreTheme: (String) -> Unit
) {
    val colors = OriaTheme.tokens.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CONTEXTUAL VERSE ANALYSIS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                    Text(
                        text = analysis.reference,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary
                    )
                }
                Row {
                    NeumorphicIconButton(
                        icon = Icons.Outlined.BookmarkAdd,
                        contentDescription = "Save analysis to notebook",
                        onClick = onSaveNote,
                        elevation = OriaElevation.NONE
                    )
                    NeumorphicIconButton(
                        icon = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy analysis",
                        onClick = onCopy,
                        elevation = OriaElevation.NONE
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val parsed = BibleSearchEngine.parseReference(analysis.reference)
            ScriptureQuoteBlock(
                reference = analysis.reference,
                text = analysis.scriptureQuote,
                translationCode = analysis.translationCode,
                onOpenReference = parsed?.let { p ->
                    { onOpenPassage(p.usfmCode, p.chapterNumber, p.startVerse ?: 1) }
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            AnalysisSection("1. Simple Explanation", analysis.simpleExplanation)
        }

        AnalysisCard("2. Historical Background", analysis.historicalBackground)
        AnalysisCard("3. Cultural Background", analysis.culturalBackground)
        AnalysisCard("4. Literary Context", analysis.literaryContext)
        AnalysisCard("5. Biblical Context", analysis.biblicalContext)

        if (analysis.importantThemes.isNotEmpty()) {
            NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                Text(
                    text = "6. Important Themes",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    analysis.importantThemes.forEach { theme ->
                        StudyQuickChip(
                            label = theme,
                            selected = false,
                            onClick = { onExploreTheme(theme) }
                        )
                    }
                }
            }
        }

        if (analysis.keyLessons.isNotEmpty()) {
            AnalysisListCard("7. Key Lessons", analysis.keyLessons)
        }

        AnalysisCard("8. Practical Application", analysis.practicalApplication)

        if (analysis.relatedScriptures.isNotEmpty()) {
            NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                Text(
                    text = "9. Related Scriptures (Tap to Open)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                ReferenceChipFlow(
                    references = analysis.relatedScriptures,
                    onOpenPassage = onOpenPassage
                )
            }
        }

        if (analysis.reflectionQuestions.isNotEmpty()) {
            AnalysisListCard("10. Questions for Reflection", analysis.reflectionQuestions)
        }

        if (analysis.interpretiveNotes.isNotBlank()) {
            AiDisclosureBanner(text = "Interpretive Nuance: ${analysis.interpretiveNotes}")
        }
        AiDisclosureBanner()
    }
}

@Composable
private fun AnalysisCard(title: String, body: String) {
    if (body.isBlank()) return
    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
        AnalysisSection(title, body)
    }
}

@Composable
private fun AnalysisSection(title: String, body: String) {
    val colors = OriaTheme.tokens.colors
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = colors.primaryAccent
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.textPrimary
    )
}

@Composable
private fun AnalysisListCard(title: String, items: List<String>) {
    val colors = OriaTheme.tokens.colors
    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.primaryAccent
        )
        Spacer(modifier = Modifier.height(6.dp))
        items.forEachIndexed { idx, line ->
            Text(
                text = "${idx + 1}. $line",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
internal fun StudyQuickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .then(
                if (selected) {
                    Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 2.dp)
                } else {
                    Modifier.neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                }
            )
            .clip(RoundedCornerShape(tokens.radius.pill))
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) colors.primaryAccent else colors.textSecondary
        )
    }
}

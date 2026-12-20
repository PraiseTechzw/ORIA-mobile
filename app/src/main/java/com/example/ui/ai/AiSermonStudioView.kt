package com.example.ui.ai

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.components.ErrorState
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicDeleteActionSheet
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.RegisterScrollToTop
import com.example.core.components.rememberOriaClipboardCopy
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.data.local.SermonEntity

@Composable
fun AiSermonStudioView(
    uiState: AiCompanionUiState,
    aiViewModel: AiCompanionViewModel,
    onNotify: (String) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val colors = OriaTheme.tokens.colors
    val context = LocalContext.current
    val copyToClipboard = rememberOriaClipboardCopy("ORIA Sermon")

    var topicInput by remember { mutableStateOf(uiState.activeContextPassage?.referenceLabel.orEmpty()) }
    var audienceInput by remember { mutableStateOf("Church Congregation") }
    var pendingDeleteSermon by remember { mutableStateOf<SermonEntity?>(null) }

    fun formatSermon(s: SermonEntity): String = buildString {
        appendLine(s.title)
        appendLine("Main Text: ${s.mainReference} (${s.mainTranslationCode.ifBlank { "Scripture" }})")
        appendLine("Audience: ${s.audience}")
        appendLine()
        if (s.mainScriptureText.isNotBlank()) {
            appendLine("\"${s.mainScriptureText}\"")
            appendLine()
        }
        appendLine("INTRODUCTION\n${s.introduction}\n")
        appendLine("HISTORICAL CONTEXT\n${s.historicalContext}\n")
        appendLine("MAIN POINTS\n${s.mainPointsText}\n")
        appendLine("SUPPORTING SCRIPTURES\n${s.supportingScripturesText}\n")
        appendLine("ILLUSTRATIONS\n${s.illustrationsText}\n")
        appendLine("PRACTICAL APPLICATIONS\n${s.practicalApplicationsText}\n")
        appendLine("CONCLUSION\n${s.conclusion}\n")
        appendLine("DISCUSSION QUESTIONS\n${s.discussionQuestionsText}\n")
        appendLine("PRAYER POINTS\n${s.prayerPointsText}")
    }

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "sermon_composer") {
            NeumorphicCard(elevation = OriaElevation.SOFT) {
                Text(
                    text = "SERMON PREPARATION STUDIO",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                Text(
                    text = "Draft titles, structure, context, illustrations, applications, discussion questions, and prayer points. Edit and save locally.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                NeumorphicInput(
                    value = topicInput,
                    onValueChange = { topicInput = it },
                    placeholder = "Main Scripture or topic (e.g., Romans 8:28-39)",
                    singleLine = true,
                    imeAction = ImeAction.Next,
                    testTag = "ai_sermon_topic_input"
                )
                Spacer(modifier = Modifier.height(8.dp))
                NeumorphicInput(
                    value = audienceInput,
                    onValueChange = { audienceInput = it },
                    placeholder = "Audience (e.g., Sunday Service, Youth, Leaders)",
                    singleLine = true,
                    imeAction = ImeAction.Done,
                    testTag = "ai_sermon_audience_input"
                )
                Spacer(modifier = Modifier.height(12.dp))
                val isLoading = uiState.sermonState is GeneratorState.Loading
                NeumorphicButton(
                    text = if (isLoading) "Drafting Outline..." else "Generate Sermon Outline",
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    style = NeumorphicButtonStyle.PRIMARY,
                    enabled = !isLoading && topicInput.isNotBlank(),
                    onClick = { aiViewModel.generateSermon(topicInput, audienceInput) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ai_generate_sermon_btn"
                )
            }
        }

        when (val state = uiState.sermonState) {
            GeneratorState.Idle -> Unit
            GeneratorState.Loading -> item(key = "sermon_loading") {
                AiLoadingCard("Structuring sermon workspace...")
            }
            is GeneratorState.Error -> item(key = "sermon_err") {
                ErrorState(
                    title = "Sermon Draft Unavailable",
                    message = state.message,
                    retryLabel = "Retry",
                    onRetry = { aiViewModel.generateSermon(topicInput, audienceInput) }
                )
            }
            is GeneratorState.Ready -> item(key = "sermon_editor") {
                SermonEditorCard(
                    initial = state.data,
                    onSave = {
                        aiViewModel.saveSermon(it)
                        onNotify("Sermon saved locally")
                    },
                    onCopy = {
                        copyToClipboard(formatSermon(it))
                        onNotify("Sermon outline copied")
                    },
                    onShare = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, formatSermon(it))
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Sermon Outline"))
                    },
                    onClose = { aiViewModel.clearSermonDraft() }
                )
            }
        }

        if (uiState.savedSermons.isNotEmpty()) {
            item(key = "saved_sermons_hdr") {
                Text(
                    text = "SAVED SERMONS (${uiState.savedSermons.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textTertiary
                )
            }
            items(uiState.savedSermons, key = { it.id }) { sermon ->
                NeumorphicCard(
                    elevation = OriaElevation.SUBTLE,
                    onClick = { aiViewModel.openSermon(sermon) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sermon.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${sermon.mainReference} · ${sermon.audience} · ${sermon.languageCode.uppercase()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        NeumorphicIconButton(
                            icon = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete sermon",
                            tint = colors.error,
                            onClick = { pendingDeleteSermon = sermon },
                            elevation = OriaElevation.NONE
                        )
                    }
                }
            }
        }
    }

    pendingDeleteSermon?.let { sermon ->
        NeumorphicDeleteActionSheet(
            title = "Delete sermon?",
            message = "Permanently remove \"${sermon.title}\" from your saved sermons.",
            confirmLabel = "Delete Sermon",
            onConfirm = {
                aiViewModel.deleteSermon(sermon.id)
                pendingDeleteSermon = null
            },
            onDismiss = { pendingDeleteSermon = null }
        )
    }
}

@Composable
private fun SermonEditorCard(
    initial: SermonEntity,
    onSave: (SermonEntity) -> Unit,
    onCopy: (SermonEntity) -> Unit,
    onShare: (SermonEntity) -> Unit,
    onClose: () -> Unit
) {
    val colors = OriaTheme.tokens.colors
    var draft by remember(initial.id, initial.updatedAt) { mutableStateOf(initial) }
    var showPresentation by remember(initial.id) { mutableStateOf(false) }

    NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EDITABLE SERMON OUTLINE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.primaryAccent
            )
            Row {
                NeumorphicIconButton(
                    icon = Icons.Rounded.Slideshow,
                    contentDescription = "Present sermon outline",
                    tint = colors.primaryAccent,
                    onClick = { showPresentation = true },
                    elevation = OriaElevation.NONE,
                    testTag = "sermon_present_btn"
                )
                NeumorphicIconButton(
                    icon = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy sermon",
                    onClick = { onCopy(draft) },
                    elevation = OriaElevation.NONE
                )
                NeumorphicIconButton(
                    icon = Icons.Outlined.Share,
                    contentDescription = "Share sermon",
                    onClick = { onShare(draft) },
                    elevation = OriaElevation.NONE
                )
            }
        }
        if (draft.mainScriptureText.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            ScriptureQuoteBlock(
                reference = draft.mainReference,
                text = draft.mainScriptureText,
                translationCode = draft.mainTranslationCode
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        EditableField("Title", draft.title) { draft = draft.copy(title = it) }
        EditableField("Main Scripture Reference", draft.mainReference) { draft = draft.copy(mainReference = it) }
        EditableField("Introduction", draft.introduction, minLines = 3) { draft = draft.copy(introduction = it) }
        EditableField("Historical Context", draft.historicalContext, minLines = 2) { draft = draft.copy(historicalContext = it) }
        EditableField("Main Points", draft.mainPointsText, minLines = 4) { draft = draft.copy(mainPointsText = it) }
        EditableField("Supporting Scriptures", draft.supportingScripturesText, minLines = 2) { draft = draft.copy(supportingScripturesText = it) }
        EditableField("Illustrations", draft.illustrationsText, minLines = 3) { draft = draft.copy(illustrationsText = it) }
        EditableField("Practical Applications", draft.practicalApplicationsText, minLines = 3) { draft = draft.copy(practicalApplicationsText = it) }
        EditableField("Conclusion", draft.conclusion, minLines = 2) { draft = draft.copy(conclusion = it) }
        EditableField("Discussion Questions", draft.discussionQuestionsText, minLines = 3) { draft = draft.copy(discussionQuestionsText = it) }
        EditableField("Prayer Points", draft.prayerPointsText, minLines = 2) { draft = draft.copy(prayerPointsText = it) }

        Spacer(modifier = Modifier.height(8.dp))
        AiDisclosureBanner()
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NeumorphicButton(
                text = "Close",
                style = NeumorphicButtonStyle.SECONDARY,
                onClick = onClose,
                modifier = Modifier.weight(1f)
            )
            NeumorphicButton(
                text = "Save Sermon",
                leadingIcon = Icons.Rounded.Save,
                style = NeumorphicButtonStyle.PRIMARY,
                onClick = { onSave(draft) },
                modifier = Modifier.weight(1.4f),
                testTag = "ai_save_sermon_btn"
            )
        }
    }

    if (showPresentation) {
        PresentationModeModal(
            deckTitle = draft.title.ifBlank { "Sermon Outline" },
            slides = sermonToSlides(draft),
            onDismiss = { showPresentation = false }
        )
    }
}

@Composable
internal fun EditableField(
    label: String,
    value: String,
    minLines: Int = 1,
    onValueChange: (String) -> Unit
) {
    val colors = OriaTheme.tokens.colors
    Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = colors.textTertiary
    )
    Spacer(modifier = Modifier.height(4.dp))
    NeumorphicInput(
        value = value,
        onValueChange = onValueChange,
        placeholder = label,
        singleLine = minLines == 1,
        maxLines = if (minLines == 1) 1 else 10
    )
    Spacer(modifier = Modifier.height(10.dp))
}

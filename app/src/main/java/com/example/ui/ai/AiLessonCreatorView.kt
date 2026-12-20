package com.example.ui.ai

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.example.data.local.BibleLessonEntity
import com.example.domain.ai.LessonType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiLessonCreatorView(
    uiState: AiCompanionUiState,
    aiViewModel: AiCompanionViewModel,
    onNotify: (String) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val colors = OriaTheme.tokens.colors
    val context = LocalContext.current
    val copyToClipboard = rememberOriaClipboardCopy("ORIA Lesson")

    var topicInput by remember { mutableStateOf(uiState.activeContextPassage?.referenceLabel.orEmpty()) }
    var audienceAge by remember(uiState.selectedLessonType) {
        mutableStateOf(uiState.selectedLessonType.defaultAudience)
    }
    var pendingDeleteLesson by remember { mutableStateOf<BibleLessonEntity?>(null) }

    fun formatLesson(l: BibleLessonEntity): String = buildString {
        appendLine("${l.title} (${LessonType.fromName(l.lessonType).label})")
        appendLine("Audience: ${l.audienceAge} · Passage: ${l.passageReference}")
        appendLine()
        appendLine("OBJECTIVE\n${l.objective}\n")
        appendLine("INTRODUCTION\n${l.introduction}\n")
        appendLine("TEACHING POINTS\n${l.teachingPointsText}\n")
        appendLine("ACTIVITIES\n${l.activitiesText}\n")
        appendLine("DISCUSSION QUESTIONS\n${l.discussionQuestionsText}\n")
        appendLine("APPLICATION\n${l.application}\n")
        appendLine("CLOSING PRAYER PROMPT\n${l.closingPrayer}")
    }

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "lesson_builder") {
            NeumorphicCard(elevation = OriaElevation.SOFT) {
                Text(
                    text = "BIBLE LESSON CREATOR",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                Text(
                    text = "Create age-tailored youth, children's, small-group, Sunday school, church discussion guides, or personal devotionals.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LessonType.entries.forEach { type ->
                        StudyQuickChip(
                            label = type.label,
                            selected = uiState.selectedLessonType == type,
                            onClick = { aiViewModel.selectLessonType(type) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                NeumorphicInput(
                    value = audienceAge,
                    onValueChange = { audienceAge = it },
                    placeholder = "Age / Audience (e.g., Ages 6-9, Teens, Young Adults)",
                    singleLine = true,
                    testTag = "ai_lesson_audience_input"
                )
                Spacer(modifier = Modifier.height(8.dp))
                NeumorphicInput(
                    value = topicInput,
                    onValueChange = { topicInput = it },
                    placeholder = "Passage or topic (e.g., Luke 15:11-32, Kindness)",
                    singleLine = true,
                    testTag = "ai_lesson_topic_input"
                )
                Spacer(modifier = Modifier.height(12.dp))
                val isLoading = uiState.lessonState is GeneratorState.Loading
                NeumorphicButton(
                    text = if (isLoading) "Creating Lesson..." else "Create ${uiState.selectedLessonType.label}",
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    style = NeumorphicButtonStyle.PRIMARY,
                    enabled = !isLoading && topicInput.isNotBlank(),
                    onClick = { aiViewModel.generateLesson(uiState.selectedLessonType, audienceAge, topicInput) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ai_generate_lesson_btn"
                )
            }
        }

        when (val state = uiState.lessonState) {
            GeneratorState.Idle -> Unit
            GeneratorState.Loading -> item(key = "lesson_loading") {
                AiLoadingCard("Designing lesson plan...")
            }
            is GeneratorState.Error -> item(key = "lesson_err") {
                ErrorState(
                    title = "Lesson Builder Unavailable",
                    message = state.message,
                    retryLabel = "Retry",
                    onRetry = { aiViewModel.generateLesson(uiState.selectedLessonType, audienceAge, topicInput) }
                )
            }
            is GeneratorState.Ready -> item(key = "lesson_editor") {
                var draft by remember(state.data.id, state.data.updatedAt) { mutableStateOf(state.data) }
                var showPresentation by remember(state.data.id) { mutableStateOf(false) }
                NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${LessonType.fromName(draft.lessonType).label.uppercase()} · ${draft.audienceAge}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            NeumorphicIconButton(
                                icon = Icons.Rounded.Slideshow,
                                contentDescription = "Present lesson slides",
                                tint = colors.primaryAccent,
                                onClick = { showPresentation = true },
                                elevation = OriaElevation.NONE,
                                testTag = "lesson_present_btn"
                            )
                            NeumorphicIconButton(
                                icon = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy lesson",
                                onClick = {
                                    copyToClipboard(formatLesson(draft))
                                    onNotify("Lesson copied")
                                },
                                elevation = OriaElevation.NONE
                            )
                            NeumorphicIconButton(
                                icon = Icons.Outlined.Share,
                                contentDescription = "Share lesson",
                                onClick = {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, formatLesson(draft))
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Bible Lesson"))
                                },
                                elevation = OriaElevation.NONE
                            )
                        }
                    }
                    if (draft.scriptureText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        ScriptureQuoteBlock(
                            reference = draft.passageReference,
                            text = draft.scriptureText,
                            translationCode = draft.translationCode
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    EditableField("Title", draft.title) { draft = draft.copy(title = it) }
                    EditableField("Learning Objective", draft.objective, minLines = 2) { draft = draft.copy(objective = it) }
                    EditableField("Introduction", draft.introduction, minLines = 2) { draft = draft.copy(introduction = it) }
                    EditableField("Teaching Points", draft.teachingPointsText, minLines = 4) { draft = draft.copy(teachingPointsText = it) }
                    EditableField("Activities", draft.activitiesText, minLines = 3) { draft = draft.copy(activitiesText = it) }
                    EditableField("Discussion Questions", draft.discussionQuestionsText, minLines = 3) { draft = draft.copy(discussionQuestionsText = it) }
                    EditableField("Application", draft.application, minLines = 2) { draft = draft.copy(application = it) }
                    EditableField("Closing Prayer Prompt", draft.closingPrayer, minLines = 2) { draft = draft.copy(closingPrayer = it) }
                    AiDisclosureBanner()
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeumorphicButton(
                            text = "Close",
                            style = NeumorphicButtonStyle.SECONDARY,
                            onClick = { aiViewModel.clearLessonDraft() },
                            modifier = Modifier.weight(1f)
                        )
                        NeumorphicButton(
                            text = "Save Lesson",
                            leadingIcon = Icons.Rounded.Save,
                            style = NeumorphicButtonStyle.PRIMARY,
                            onClick = {
                                aiViewModel.saveLesson(draft)
                                onNotify("Lesson saved locally")
                            },
                            modifier = Modifier.weight(1.4f),
                            testTag = "ai_save_lesson_btn"
                        )
                    }
                }
                if (showPresentation) {
                    PresentationModeModal(
                        deckTitle = draft.title.ifBlank { "Bible Lesson" },
                        slides = lessonToSlides(draft),
                        onDismiss = { showPresentation = false }
                    )
                }
            }
        }

        if (uiState.savedLessons.isNotEmpty()) {
            item(key = "saved_lessons_hdr") {
                Text(
                    text = "SAVED LESSONS (${uiState.savedLessons.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textTertiary
                )
            }
            items(uiState.savedLessons, key = { it.id }) { lesson ->
                NeumorphicCard(
                    elevation = OriaElevation.SUBTLE,
                    onClick = { aiViewModel.openLesson(lesson) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${LessonType.fromName(lesson.lessonType).label} · ${lesson.audienceAge} · ${lesson.passageReference}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        NeumorphicIconButton(
                            icon = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete lesson",
                            tint = colors.error,
                            onClick = { pendingDeleteLesson = lesson },
                            elevation = OriaElevation.NONE
                        )
                    }
                }
            }
        }
    }

    pendingDeleteLesson?.let { lesson ->
        NeumorphicDeleteActionSheet(
            title = "Delete lesson?",
            message = "Permanently remove \"${lesson.title}\" from your saved lessons.",
            confirmLabel = "Delete Lesson",
            onConfirm = {
                aiViewModel.deleteLesson(lesson.id)
                pendingDeleteLesson = null
            },
            onDismiss = { pendingDeleteLesson = null }
        )
    }
}

package com.example.ui.ai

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.components.ErrorState
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicDeleteActionSheet
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.RegisterScrollToTop
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.data.local.QuizAttemptEntity
import com.example.domain.ai.AiCuratedLists
import com.example.domain.ai.AiJsonParsers
import com.example.domain.ai.QuizDifficulty
import com.example.domain.ai.QuizQuestionType
import com.example.domain.ai.QuizScope
import com.example.domain.bible.BibleSearchEngine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiQuizArenaView(
    uiState: AiCompanionUiState,
    aiViewModel: AiCompanionViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    var scope by remember { mutableStateOf(QuizScope.CHAPTER) }
    var scopeLabel by remember { mutableStateOf(uiState.activeContextPassage?.let { "${it.bookName} ${it.chapterNumber}" } ?: "Psalm 23") }
    var difficulty by remember { mutableStateOf(QuizDifficulty.BEGINNER) }
    var questionType by remember { mutableStateOf(QuizQuestionType.MIXED) }
    var questionCount by remember { mutableIntStateOf(5) }
    var fillBlankInput by remember { mutableStateOf("") }
    var confirmClearHistory by remember { mutableStateOf(false) }
    var pendingDeleteAttempt by remember { mutableStateOf<QuizAttemptEntity?>(null) }

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (val state = uiState.quizState) {
            is GeneratorState.Ready -> {
                val active = state.data
                if (active.isFinished) {
                    val total = active.quiz.questions.size
                    val correctCount = active.quiz.questions.indices.count { i ->
                        AiJsonParsers.isQuizAnswerCorrect(
                            active.quiz.questions[i],
                            active.selectedAnswers[i].orEmpty()
                        )
                    }
                    val pct = if (total == 0) 0 else (correctCount * 100) / total
                    item(key = "quiz_summary") {
                        NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "QUIZ COMPLETE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.primaryAccent
                                )
                                Text(
                                    text = "$correctCount / $total",
                                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "$pct% accuracy · ${active.quiz.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    NeumorphicButton(
                                        text = "Retry",
                                        leadingIcon = Icons.Rounded.Refresh,
                                        style = NeumorphicButtonStyle.SECONDARY,
                                        onClick = {
                                            fillBlankInput = ""
                                            aiViewModel.retryActiveQuiz()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    NeumorphicButton(
                                        text = "New Quiz",
                                        onClick = {
                                            fillBlankInput = ""
                                            aiViewModel.closeActiveQuiz()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val idx = active.currentIndex
                    val q = active.quiz.questions[idx]
                    val revealed = idx in active.revealedIndices
                    val userAnswer = active.selectedAnswers[idx].orEmpty()
                    val isRight = revealed && AiJsonParsers.isQuizAnswerCorrect(q, userAnswer)

                    item(key = "quiz_question_$idx") {
                        NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "QUESTION ${idx + 1} OF ${active.quiz.questions.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.primaryAccent
                                )
                                Text(
                                    text = q.type.replace('_', ' '),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textTertiary
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = q.prompt,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            if (q.type == "FILL_BLANK" || q.options.isEmpty()) {
                                NeumorphicInput(
                                    value = if (revealed) userAnswer else fillBlankInput,
                                    onValueChange = { if (!revealed) fillBlankInput = it },
                                    placeholder = "Type your answer...",
                                    singleLine = true,
                                    enabled = !revealed
                                )
                                if (!revealed) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    NeumorphicButton(
                                        text = "Check Answer",
                                        enabled = fillBlankInput.isNotBlank(),
                                        onClick = { aiViewModel.submitQuizAnswer(idx, fillBlankInput) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    q.options.forEach { option ->
                                        val isSelected = userAnswer == option
                                        val isCorrectOpt = AiJsonParsers.isQuizAnswerCorrect(q, option)
                                        val borderColor = when {
                                            revealed && isCorrectOpt -> colors.success
                                            revealed && isSelected && !isCorrectOpt -> colors.error
                                            isSelected -> colors.primaryAccent
                                            else -> colors.divider
                                        }
                                        val bgColor = when {
                                            revealed && isCorrectOpt -> colors.success.copy(alpha = 0.14f)
                                            revealed && isSelected && !isCorrectOpt -> colors.error.copy(alpha = 0.12f)
                                            else -> colors.surfaceElevated
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .clip(RoundedCornerShape(tokens.radius.lg))
                                                .background(bgColor)
                                                .border(1.5.dp, borderColor, RoundedCornerShape(tokens.radius.lg))
                                                .clickable(enabled = !revealed, role = Role.Button) {
                                                    aiViewModel.submitQuizAnswer(idx, option)
                                                }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isSelected || (revealed && isCorrectOpt)) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = colors.textPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            if (revealed) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(tokens.radius.md))
                                        .background(
                                            if (isRight) colors.success.copy(alpha = 0.12f) else colors.error.copy(alpha = 0.1f)
                                        )
                                        .padding(12.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = if (isRight) "Correct!" else "Answer: ${q.correctAnswer}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (isRight) colors.success else colors.error
                                        )
                                        if (q.explanation.isNotBlank()) {
                                            Text(
                                                text = q.explanation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.textPrimary
                                            )
                                        }
                                        if (q.scriptureReference.isNotBlank()) {
                                            val parsed = BibleSearchEngine.parseReference(q.scriptureReference)
                                            Text(
                                                text = "Read ${q.scriptureReference}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.primaryAccent,
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 40.dp)
                                                    .clickable(enabled = parsed != null, role = Role.Button) {
                                                        parsed?.let { p ->
                                                            onOpenPassage(p.usfmCode, p.chapterNumber, p.startVerse ?: 1)
                                                        }
                                                    }
                                                    .padding(top = 6.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    NeumorphicButton(
                                        text = "Exit",
                                        style = NeumorphicButtonStyle.SECONDARY,
                                        onClick = {
                                            fillBlankInput = ""
                                            aiViewModel.closeActiveQuiz()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    NeumorphicButton(
                                        text = if (idx < active.quiz.questions.lastIndex) "Next Question" else "Finish Quiz",
                                        onClick = {
                                            fillBlankInput = ""
                                            aiViewModel.nextQuizQuestion()
                                        },
                                        modifier = Modifier.weight(1.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                item(key = "quiz_setup") {
                    NeumorphicCard(elevation = OriaElevation.SOFT) {
                        Text(
                            text = "SCRIPTURE-GROUNDED QUIZZES",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent
                        )
                        Text(
                            text = "Questions are generated from actual Bible text with verse references for every answer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("SCOPE", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuizScope.entries.forEach { s ->
                                StudyQuickChip(
                                    label = s.label,
                                    selected = scope == s,
                                    onClick = {
                                        scope = s
                                        scopeLabel = when (s) {
                                            QuizScope.CHAPTER -> "Psalm 23"
                                            QuizScope.BOOK -> "Philippians"
                                            QuizScope.CHARACTER -> "David"
                                            QuizScope.TOPIC -> "Faith"
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        NeumorphicInput(
                            value = scopeLabel,
                            onValueChange = { scopeLabel = it },
                            placeholder = "e.g., John 3, Ruth, Peter, Forgiveness",
                            singleLine = true,
                            testTag = "ai_quiz_scope_input"
                        )
                        if (scope == QuizScope.TOPIC || scope == QuizScope.CHARACTER) {
                            Spacer(modifier = Modifier.height(8.dp))
                            val suggestions = if (scope == QuizScope.TOPIC) AiCuratedLists.studyTopics else AiCuratedLists.notableCharacters
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                suggestions.take(6).forEach { sug ->
                                    StudyQuickChip(label = sug, selected = scopeLabel == sug, onClick = { scopeLabel = sug })
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("FORMAT", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuizQuestionType.entries.forEach { t ->
                                StudyQuickChip(label = t.label, selected = questionType == t, onClick = { questionType = t })
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("DIFFICULTY & LENGTH", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuizDifficulty.entries.forEach { d ->
                                StudyQuickChip(label = d.label, selected = difficulty == d, onClick = { difficulty = d })
                            }
                            listOf(3, 5, 8).forEach { c ->
                                StudyQuickChip(label = "$c Qs", selected = questionCount == c, onClick = { questionCount = c })
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        val isLoading = state is GeneratorState.Loading
                        NeumorphicButton(
                            text = if (isLoading) "Generating Quiz..." else "Start AI Quiz",
                            leadingIcon = Icons.Rounded.AutoAwesome,
                            style = NeumorphicButtonStyle.PRIMARY,
                            enabled = !isLoading && scopeLabel.isNotBlank(),
                            onClick = { aiViewModel.generateQuiz(scope, scopeLabel, difficulty, questionType, questionCount) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "ai_generate_quiz_btn"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        NeumorphicButton(
                            text = "Practice Offline Quiz (No Internet)",
                            leadingIcon = Icons.Rounded.WifiOff,
                            style = NeumorphicButtonStyle.SECONDARY,
                            enabled = !isLoading && scopeLabel.isNotBlank(),
                            onClick = { aiViewModel.generateOfflineQuiz(scopeLabel, difficulty, questionCount) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "ai_generate_offline_quiz_btn"
                        )
                    }
                }

                if (state is GeneratorState.Loading) {
                    item(key = "quiz_loading") { AiLoadingCard("Grounding questions in Scripture...") }
                } else if (state is GeneratorState.Error) {
                    item(key = "quiz_err") {
                        ErrorState(
                            title = "Quiz Unavailable",
                            message = state.message,
                            retryLabel = "Retry",
                            onRetry = { aiViewModel.generateQuiz(scope, scopeLabel, difficulty, questionType, questionCount) }
                        )
                    }
                }
            }
        }

        if (uiState.quizAttempts.isNotEmpty()) {
            item(key = "quiz_history_hdr") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QUIZ HISTORY (${uiState.quizAttempts.size})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.textTertiary
                    )
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.error,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable(role = Role.Button) { confirmClearHistory = true }
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }
            }
            items(uiState.quizAttempts, key = { it.id }) { attempt ->
                NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attempt.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${attempt.scopeLabel} · ${attempt.difficulty} · ${attempt.questionType.replace('_', ' ')}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${attempt.score}/${attempt.totalQuestions}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryAccent
                            )
                            NeumorphicIconButton(
                                icon = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete quiz attempt",
                                tint = colors.error,
                                onClick = { pendingDeleteAttempt = attempt },
                                elevation = OriaElevation.NONE
                            )
                        }
                    }
                }
            }
        }
    }

    if (confirmClearHistory) {
        NeumorphicDeleteActionSheet(
            title = "Clear all quiz history?",
            message = "This removes all ${uiState.quizAttempts.size} saved quiz scores from this device.",
            confirmLabel = "Clear History",
            onConfirm = {
                aiViewModel.clearQuizHistory()
                confirmClearHistory = false
            },
            onDismiss = { confirmClearHistory = false }
        )
    }

    pendingDeleteAttempt?.let { attempt ->
        NeumorphicDeleteActionSheet(
            title = "Delete quiz attempt?",
            message = "Remove \"${attempt.title}\" (${attempt.score}/${attempt.totalQuestions}) from history.",
            confirmLabel = "Delete Attempt",
            onConfirm = {
                aiViewModel.deleteQuizAttempt(attempt.id)
                pendingDeleteAttempt = null
            },
            onDismiss = { pendingDeleteAttempt = null }
        )
    }
}

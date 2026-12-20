package com.example.ui.ai

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.components.HideTabBarWhile
import com.example.core.components.LocalTabRetapCoordinator
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.TabRetapCoordinator
import com.example.core.components.TabRetapEffect
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.data.local.TranslationEntity
import com.example.domain.ai.AiLaunchRequest
import com.example.domain.ai.AiWorkspaceTab

@Composable
fun AiCompanionScreen(
    aiViewModel: AiCompanionViewModel,
    reTapSignal: Int = 0,
    installedTranslations: List<TranslationEntity> = emptyList(),
    pendingLaunch: AiLaunchRequest? = null,
    onConsumePendingLaunch: () -> Unit = {},
    onOpenBiblePassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit = { _, _, _ -> },
    onOpenTranslationLibrary: () -> Unit = {},
    onNotify: (String) -> Unit,
    bottomPadding: PaddingValues = PaddingValues(bottom = 112.dp)
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val uiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    var showHistoryModal by remember { mutableStateOf(false) }
    val retapCoordinator = remember { TabRetapCoordinator() }
    val isQuizFocused = uiState.activeTab == AiWorkspaceTab.QUIZZES &&
        (uiState.quizState as? GeneratorState.Ready)?.data?.isFinished == false

    HideTabBarWhile(isQuizFocused || showHistoryModal)
    BackHandler(enabled = isQuizFocused) {
        aiViewModel.closeActiveQuiz()
    }

    TabRetapEffect(
        reTapSignal = reTapSignal,
        coordinator = retapCoordinator,
        onResetToFirstScreen = {
            if (showHistoryModal) {
                showHistoryModal = false
            } else if (uiState.activeTab != AiWorkspaceTab.CHAT) {
                aiViewModel.selectTab(AiWorkspaceTab.CHAT)
            }
        }
    )

    LaunchedEffect(pendingLaunch) {
        if (pendingLaunch != null) {
            onConsumePendingLaunch()
            aiViewModel.handleLaunchRequest(pendingLaunch)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = tokens.dimensions.maxContentWidth)
                .statusBarsPadding()
                .imePadding()
                .padding(horizontal = tokens.spacing.screenHorizontal)
        ) {
            Spacer(modifier = Modifier.height(tokens.spacing.md))

            // Header with Emblem, EN/SN Language Pill, History, and New Thread
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_emblem),
                        contentDescription = "ORIA AI Companion",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Text(
                            text = "COMPANION",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent
                        )
                        Text(
                            text = uiState.activeTab.label,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isQuizFocused) {
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Exit active quiz",
                            onClick = { aiViewModel.closeActiveQuiz() },
                            elevation = OriaElevation.SUBTLE,
                            testTag = "ai_quiz_exit_btn"
                        )
                    } else {
                        AiLanguageTogglePill(
                            language = uiState.language,
                            onSelect = { aiViewModel.setLanguage(it) }
                        )
                        NeumorphicIconButton(
                            icon = Icons.Outlined.History,
                            contentDescription = "AI conversation history",
                            onClick = { showHistoryModal = true },
                            elevation = OriaElevation.SUBTLE,
                            testTag = "ai_history_btn"
                        )
                        if (uiState.activeTab == AiWorkspaceTab.CHAT) {
                            NeumorphicIconButton(
                                icon = Icons.Rounded.AddComment,
                                contentDescription = "New conversation",
                                onClick = { aiViewModel.startNewConversation() },
                                elevation = OriaElevation.SUBTLE,
                                testTag = "ai_new_chat_btn"
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(tokens.spacing.sm))

            // 6-Workspace Scrollable Neumorphic Tab Bar (hidden during active quiz focus)
            AnimatedVisibility(visible = !isQuizFocused) {
                Column {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(AiWorkspaceTab.entries) { tab ->
                            val selected = tab == uiState.activeTab
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ai_tab_${tab.name.lowercase()}")
                                    .then(
                                        if (selected) {
                                            Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 3.dp)
                                        } else {
                                            Modifier.neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                                        }
                                    )
                                    .clip(RoundedCornerShape(tokens.radius.pill))
                                    .clickable(role = Role.Tab) { aiViewModel.selectTab(tab) }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) colors.primaryAccent else colors.textSecondary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(tokens.spacing.sm))
                }
            }

            CompositionLocalProvider(LocalTabRetapCoordinator provides retapCoordinator) {
                AnimatedContent(
                    targetState = uiState.activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ai_workspace_tab",
                    modifier = Modifier.weight(1f)
                ) { tab ->
                when (tab) {
                    AiWorkspaceTab.CHAT -> AiChatTabView(
                        uiState = uiState,
                        aiViewModel = aiViewModel,
                        onOpenPassage = onOpenBiblePassage,
                        onOpenTranslations = onOpenTranslationLibrary,
                        onNotify = onNotify,
                        bottomPadding = bottomPadding
                    )
                    AiWorkspaceTab.MODES -> AiStudyModesTabView(
                        uiState = uiState,
                        installedTranslations = installedTranslations,
                        aiViewModel = aiViewModel,
                        onOpenPassage = onOpenBiblePassage,
                        onOpenTranslations = onOpenTranslationLibrary,
                        onNotify = onNotify,
                        bottomPadding = bottomPadding
                    )
                    AiWorkspaceTab.SERMONS -> AiSermonStudioView(
                        uiState = uiState,
                        aiViewModel = aiViewModel,
                        onNotify = onNotify,
                        bottomPadding = bottomPadding
                    )
                    AiWorkspaceTab.LESSONS -> AiLessonCreatorView(
                        uiState = uiState,
                        aiViewModel = aiViewModel,
                        onNotify = onNotify,
                        bottomPadding = bottomPadding
                    )
                    AiWorkspaceTab.PRAYER -> AiPrayerAssistantView(
                        uiState = uiState,
                        aiViewModel = aiViewModel,
                        onNotify = onNotify,
                        bottomPadding = bottomPadding
                    )
                    AiWorkspaceTab.QUIZZES -> AiQuizArenaView(
                        uiState = uiState,
                        aiViewModel = aiViewModel,
                        onOpenPassage = onOpenBiblePassage,
                        bottomPadding = bottomPadding
                    )
                }
            }
            }
        }
    }

    if (showHistoryModal) {
        AiHistoryModal(
            conversations = uiState.conversations,
            activeConversationId = uiState.activeConversationId,
            onSelect = { aiViewModel.selectConversation(it) },
            onDelete = { aiViewModel.deleteConversation(it) },
            onNewChat = { aiViewModel.startNewConversation() },
            onDeleteAll = {
                aiViewModel.deleteAllConversations()
                onNotify("AI conversation history deleted")
            },
            onDismiss = { showHistoryModal = false }
        )
    }
}

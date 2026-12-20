package com.example.ui.ai

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.components.ErrorState
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicDeleteActionSheet
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.RegisterScrollToTop
import com.example.core.components.rememberOriaClipboardCopy
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.data.local.AiConversationEntity
import com.example.domain.ai.AiCuratedLists
import com.example.domain.ai.AiLanguage
import com.example.domain.ai.StudyLens
import com.example.domain.bible.BibleSearchEngine

@Composable
fun AiChatTabView(
    uiState: AiCompanionUiState,
    aiViewModel: AiCompanionViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    onOpenTranslations: () -> Unit,
    onNotify: (String) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val copyToClipboard = rememberOriaClipboardCopy("ORIA Study Note")
    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    val starterPrompts = if (uiState.language == AiLanguage.SHONA) {
        AiCuratedLists.starterPromptsSn
    } else {
        AiCuratedLists.starterPromptsEn
    }

    LaunchedEffect(uiState.messages.size, uiState.responseState) {
        val total = uiState.messages.size + if (uiState.responseState !is AiResponseState.Idle) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Active Study Lens Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(StudyLens.entries) { lens ->
                val selected = lens == uiState.selectedLens
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ai_lens_${lens.name.lowercase()}")
                        .then(
                            if (selected) {
                                Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 3.dp)
                            } else {
                                Modifier.neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                            }
                        )
                        .clip(RoundedCornerShape(tokens.radius.pill))
                        .clickable(role = Role.Button) { aiViewModel.selectLens(lens) }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lens.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) colors.primaryAccent else colors.textSecondary
                    )
                }
            }
        }

        // Attached Passage Context Chip (when opened from Bible Reader)
        uiState.activeContextPassage?.let { passage ->
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(tokens.radius.md))
                    .background(colors.primaryAccentSoft.copy(alpha = 0.7f))
                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GROUNDED IN ${passage.referenceLabel} (${passage.translationCode})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                    Text(
                        text = passage.directText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary,
                        maxLines = 2
                    )
                }
                NeumorphicIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Detach passage context",
                    onClick = { aiViewModel.clearContextPassage() },
                    elevation = OriaElevation.NONE
                )
            }
        }

        // Honest Shona notice when licensed SNA is not yet installed
        if (uiState.language == AiLanguage.SHONA && !uiState.isShonaInstalled) {
            Spacer(modifier = Modifier.height(8.dp))
            ShonaInstallNoticeBanner(onOpenTranslations = onOpenTranslations)
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Message Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.messages.isEmpty() && uiState.responseState is AiResponseState.Idle) {
                item(key = "welcome_ai") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ai_emblem),
                            contentDescription = "ORIA AI Companion emblem",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (uiState.language == AiLanguage.SHONA) "Dzidza Rugwaro Pamwechete" else "Explore Scripture Together",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AiDisclosureBanner()
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            starterPrompts.forEachIndexed { idx, prompt ->
                                NeumorphicCard(
                                    elevation = OriaElevation.SUBTLE,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                                    onClick = { aiViewModel.sendPrompt(prompt) },
                                    testTag = "ai_starter_$idx"
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(uiState.messages, key = { it.id }) { msg ->
                    if (msg.isUser) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 310.dp)
                                    .neumorphicInset(cornerRadius = tokens.radius.xl, colors = colors, depth = 3.dp)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "${msg.lens} · ${msg.languageCode.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    } else {
                        NeumorphicCard(
                            elevation = OriaElevation.SOFT,
                            contentPadding = PaddingValues(16.dp),
                            accentRim = msg.isPinned
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "AI EXPLANATION · ${msg.lens}".uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.primaryAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    NeumorphicIconButton(
                                        icon = if (msg.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = if (msg.isPinned) "Unpin response" else "Pin response",
                                        tint = if (msg.isPinned) colors.primaryAccent else colors.textSecondary,
                                        onClick = { aiViewModel.toggleMessagePin(msg) },
                                        elevation = OriaElevation.NONE
                                    )
                                    NeumorphicIconButton(
                                        icon = Icons.Outlined.BookmarkAdd,
                                        contentDescription = "Save to notebook",
                                        onClick = {
                                            aiViewModel.saveStudyResultToNotebook(
                                                title = msg.quotedReference.ifBlank { "AI Study Reflection" },
                                                body = msg.text,
                                                reference = msg.quotedReference
                                            )
                                            onNotify("Saved to Study Notebook")
                                        },
                                        elevation = OriaElevation.NONE
                                    )
                                    NeumorphicIconButton(
                                        icon = Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy response",
                                        onClick = {
                                            copyToClipboard(msg.text)
                                            onNotify("Study note copied")
                                        },
                                        elevation = OriaElevation.NONE
                                    )
                                }
                            }
                            if (msg.quotedScriptureText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                val parsed = BibleSearchEngine.parseReference(msg.quotedReference)
                                ScriptureQuoteBlock(
                                    reference = msg.quotedReference,
                                    text = msg.quotedScriptureText,
                                    translationCode = msg.quotedTranslationCode,
                                    onOpenReference = parsed?.let { p ->
                                        { onOpenPassage(p.usfmCode, p.chapterNumber, p.startVerse ?: 1) }
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            AiReadableText(text = msg.text)
                            uiState.verifiedMessageRefs[msg.id]?.takeIf { it.totalCount > 0 }?.let { summary ->
                                Spacer(modifier = Modifier.height(8.dp))
                                VerificationSummaryBadge(
                                    summary = summary,
                                    onOpenPassage = onOpenPassage
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "AI study commentary — verify with Scripture in context.",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary
                            )
                        }
                    }
                }

                when (val state = uiState.responseState) {
                    is AiResponseState.Loading -> item(key = "ai_loading") {
                        AiLoadingCard(
                            label = if (uiState.language == AiLanguage.SHONA) "Kufunga nezveRugwaro..." else "Reflecting on Scripture..."
                        )
                    }

                    is AiResponseState.Streaming -> item(key = "ai_streaming") {
                        NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(colors.primaryAccent)
                                )
                                Text(
                                    text = "RESPONDING...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            AiReadableText(text = state.partialText)
                        }
                    }

                    is AiResponseState.Error -> item(key = "ai_error") {
                        ErrorState(
                            title = "Study Companion Unavailable",
                            message = state.message,
                            retryLabel = "Retry Question",
                            onRetry = if (state.failedPrompt != null) ({ aiViewModel.retryLastFailed() }) else null
                        )
                    }

                    AiResponseState.Idle -> Unit
                }
            }
        }

        // Input Composer + Subtle Rate Counter
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = bottomPadding.calculateBottomPadding())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quota: ${uiState.remainingRequestsMinute}/min · ${uiState.remainingRequestsHour}/hr",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textTertiary
                )
                Text(
                    text = "Bible reader stays offline-ready",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textTertiary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeumorphicInput(
                    value = uiState.draftInput,
                    onValueChange = { aiViewModel.updateDraft(it) },
                    placeholder = if (uiState.language == AiLanguage.SHONA) {
                        "Bvunza nezvevhesi kana dingindira..."
                    } else {
                        "Ask about a verse, word, or theme..."
                    },
                    singleLine = true,
                    imeAction = ImeAction.Send,
                    onImeAction = { aiViewModel.sendPrompt() },
                    modifier = Modifier.weight(1f),
                    testTag = "ai_prompt_input"
                )
                val busy = uiState.responseState is AiResponseState.Loading ||
                    uiState.responseState is AiResponseState.Streaming
                NeumorphicIconButton(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send question",
                    onClick = { aiViewModel.sendPrompt() },
                    enabled = uiState.draftInput.isNotBlank() && !busy,
                    tint = colors.primaryAccent,
                    size = 54.dp,
                    elevation = OriaElevation.SOFT,
                    testTag = "ai_send_btn"
                )
            }
        }
    }
}

@Composable
fun AiHistoryModal(
    conversations: List<AiConversationEntity>,
    activeConversationId: Long?,
    onSelect: (AiConversationEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onNewChat: () -> Unit,
    onDeleteAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = OriaTheme.tokens.colors
    var searchQuery by remember { mutableStateOf("") }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var pendingDeleteConv by remember { mutableStateOf<AiConversationEntity?>(null) }

    val filteredConversations = remember(conversations, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) conversations
        else conversations.filter {
            it.title.lowercase().contains(q) || it.mode.lowercase().contains(q)
        }
    }

    NeumorphicBottomSheet(
        title = "AI Study History",
        subtitle = "Stored locally on this device · ${conversations.size} threads",
        onDismissRequest = onDismiss
    ) {
        NeumorphicInput(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Search conversation history...",
            leadingIcon = Icons.Rounded.Search,
            onClear = { searchQuery = "" },
            testTag = "ai_history_search_input"
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "+ New Conversation",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.primaryAccent,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(role = Role.Button) {
                        onNewChat()
                        onDismiss()
                    }
                    .padding(horizontal = 4.dp, vertical = 12.dp)
            )
            if (conversations.isNotEmpty()) {
                Text(
                    text = "Delete All",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = colors.error,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(role = Role.Button) { confirmDeleteAll = true }
                        .padding(horizontal = 4.dp, vertical = 12.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (filteredConversations.isEmpty()) {
            Text(
                text = if (conversations.isEmpty()) "No saved AI conversations yet." else "No conversations match \"$searchQuery\".",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.height(280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredConversations, key = { it.id }) { conv ->
                    val isActive = conv.id == activeConversationId
                    NeumorphicCard(
                        elevation = OriaElevation.SUBTLE,
                        accentRim = isActive,
                        contentPadding = PaddingValues(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        onClick = {
                            onSelect(conv)
                            onDismiss()
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = conv.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${conv.mode.replace('_', ' ')} · ${conv.languageCode.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textTertiary
                                )
                            }
                            NeumorphicIconButton(
                                icon = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete conversation",
                                tint = colors.error,
                                onClick = { pendingDeleteConv = conv },
                                elevation = OriaElevation.NONE
                            )
                        }
                    }
                }
            }
        }
    }

    if (confirmDeleteAll) {
        NeumorphicDeleteActionSheet(
            title = "Delete all ${conversations.size} conversations?",
            message = "This permanently clears your local AI study chat history on this device.",
            confirmLabel = "Delete All History",
            onConfirm = {
                confirmDeleteAll = false
                onDeleteAll()
                onDismiss()
            },
            onDismiss = { confirmDeleteAll = false }
        )
    }

    pendingDeleteConv?.let { conv ->
        NeumorphicDeleteActionSheet(
            title = "Delete conversation?",
            message = "Remove \"${conv.title}\" from your local history.",
            confirmLabel = "Delete Thread",
            onConfirm = {
                onDelete(conv.id)
                pendingDeleteConv = null
            },
            onDismiss = { pendingDeleteConv = null }
        )
    }
}

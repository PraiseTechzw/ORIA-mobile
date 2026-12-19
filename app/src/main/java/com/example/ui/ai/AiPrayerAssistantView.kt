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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.NeumorphicModal
import com.example.core.components.rememberOriaClipboardCopy
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.data.local.PrayerEntryEntity
import com.example.domain.ai.AiCuratedLists

private enum class PrayerFilter(val label: String) {
    ALL("All"),
    FAVORITES("Saved"),
    ANSWERED("Answered")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiPrayerAssistantView(
    uiState: AiCompanionUiState,
    aiViewModel: AiCompanionViewModel,
    onNotify: (String) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val colors = OriaTheme.tokens.colors
    val context = LocalContext.current
    val copyToClipboard = rememberOriaClipboardCopy("ORIA Prayer")

    var selectedTopic by remember { mutableStateOf(AiCuratedLists.prayerTopics.first()) }
    var scriptureRef by remember { mutableStateOf(uiState.activeContextPassage?.referenceLabel.orEmpty()) }
    var personalNote by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(PrayerFilter.ALL) }
    var showJournalModal by remember { mutableStateOf(false) }

    val filteredPrayers = remember(uiState.savedPrayers, filter) {
        when (filter) {
            PrayerFilter.ALL -> uiState.savedPrayers
            PrayerFilter.FAVORITES -> uiState.savedPrayers.filter { it.isFavorite }
            PrayerFilter.ANSWERED -> uiState.savedPrayers.filter { it.isAnswered }
        }
    }

    fun formatPrayer(p: PrayerEntryEntity): String = buildString {
        appendLine(p.title)
        if (p.scriptureReference.isNotBlank()) appendLine("Scripture: ${p.scriptureReference}")
        appendLine()
        appendLine(p.prayerBody)
        if (p.isAiDrafted) {
            appendLine()
            appendLine("(AI-drafted prayer aid — not divinely inspired.)")
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "prayer_disclaimer") {
            AiDisclosureBanner(
                text = "Prayer drafts are thoughtful human-readable writing aids grounded in Scripture themes. They are not divinely inspired or authoritative revelation."
            )
        }

        item(key = "prayer_builder") {
            NeumorphicCard(elevation = OriaElevation.SOFT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PRAYER ASSISTANT",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                    NeumorphicIconButton(
                        icon = Icons.Rounded.EditNote,
                        contentDescription = "Write personal prayer journal entry",
                        tint = colors.primaryAccent,
                        onClick = { showJournalModal = true },
                        elevation = OriaElevation.NONE
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiCuratedLists.prayerTopics.forEach { topic ->
                        StudyQuickChip(
                            label = topic,
                            selected = selectedTopic == topic,
                            onClick = { selectedTopic = topic }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                NeumorphicInput(
                    value = scriptureRef,
                    onValueChange = { scriptureRef = it },
                    placeholder = "Optional Scripture reference (e.g., Psalm 23)",
                    singleLine = true,
                    testTag = "ai_prayer_ref_input"
                )
                Spacer(modifier = Modifier.height(8.dp))
                NeumorphicInput(
                    value = personalNote,
                    onValueChange = { personalNote = it },
                    placeholder = "Optional personal focus or request...",
                    singleLine = false,
                    maxLines = 4,
                    testTag = "ai_prayer_note_input"
                )
                Spacer(modifier = Modifier.height(12.dp))
                val isLoading = uiState.prayerState is GeneratorState.Loading
                NeumorphicButton(
                    text = if (isLoading) "Drafting Prayer..." else "Draft Scripture Prayer",
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    style = NeumorphicButtonStyle.PRIMARY,
                    enabled = !isLoading,
                    onClick = { aiViewModel.generatePrayer(selectedTopic, scriptureRef, personalNote) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ai_generate_prayer_btn"
                )
            }
        }

        when (val state = uiState.prayerState) {
            GeneratorState.Idle -> Unit
            GeneratorState.Loading -> item(key = "prayer_loading") {
                AiLoadingCard("Preparing Scripture-guided prayer draft...")
            }
            is GeneratorState.Error -> item(key = "prayer_err") {
                ErrorState(
                    title = "Prayer Assistant Unavailable",
                    message = state.message,
                    retryLabel = "Retry",
                    onRetry = { aiViewModel.generatePrayer(selectedTopic, scriptureRef, personalNote) }
                )
            }
            is GeneratorState.Ready -> item(key = "prayer_draft") {
                var draft by remember(state.data.id, state.data.updatedAt) { mutableStateOf(state.data) }
                NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
                    Text(
                        text = if (draft.isAiDrafted) "AI-DRAFTED PRAYER · EDITABLE" else "PERSONAL PRAYER ENTRY",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                    if (draft.scriptureText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        ScriptureQuoteBlock(
                            reference = draft.scriptureReference,
                            text = draft.scriptureText,
                            translationCode = draft.translationCode
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    EditableField("Prayer Title", draft.title) { draft = draft.copy(title = it) }
                    EditableField("Prayer", draft.prayerBody, minLines = 5) { draft = draft.copy(prayerBody = it) }
                    if (draft.reflectionNote.isNotBlank()) {
                        Text(
                            text = draft.reflectionNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    var protectWithKeystore by remember(draft.id, draft.updatedAt) {
                        mutableStateOf(draft.isEncrypted)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (protectWithKeystore) colors.primaryAccent else colors.textTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Protect with Android Keystore",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textPrimary
                            )
                        }
                        Switch(
                            checked = protectWithKeystore,
                            onCheckedChange = { protectWithKeystore = it }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeumorphicButton(
                            text = "Close",
                            style = NeumorphicButtonStyle.SECONDARY,
                            onClick = { aiViewModel.clearPrayerDraft() },
                            modifier = Modifier.weight(1f)
                        )
                        NeumorphicButton(
                            text = "Save to Journal",
                            leadingIcon = Icons.Rounded.Save,
                            style = NeumorphicButtonStyle.PRIMARY,
                            onClick = {
                                aiViewModel.savePrayer(draft, encryptWithKeystore = protectWithKeystore)
                                onNotify(
                                    if (protectWithKeystore) "Saved & protected in Prayer Journal"
                                    else "Saved to Prayer Journal"
                                )
                            },
                            modifier = Modifier.weight(1.4f),
                            testTag = "ai_save_prayer_btn"
                        )
                    }
                }
            }
        }

        // Prayer Journal History
        item(key = "prayer_history_hdr") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PRAYER JOURNAL (${filteredPrayers.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textTertiary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PrayerFilter.entries.forEach { f ->
                        StudyQuickChip(
                            label = f.label,
                            selected = filter == f,
                            onClick = { filter = f }
                        )
                    }
                }
            }
        }

        if (filteredPrayers.isEmpty()) {
            item(key = "prayer_empty") {
                NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                    Text(
                        text = "No prayers in this view yet. Draft a Scripture-guided prayer above or tap the pencil icon to write your own offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            items(filteredPrayers, key = { it.id }) { prayer ->
                NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = prayer.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary
                                )
                                if (prayer.isEncrypted) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Protected with Android Keystore",
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = buildString {
                                    append(prayer.topic)
                                    if (prayer.scriptureReference.isNotBlank()) append(" · ${prayer.scriptureReference}")
                                    append(if (prayer.isAiDrafted) " · AI Draft" else " · Personal")
                                    if (prayer.isEncrypted) append(" · Keystore")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent
                            )
                        }
                        Row {
                            NeumorphicIconButton(
                                icon = if (prayer.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle saved prayer",
                                tint = if (prayer.isFavorite) colors.primaryAccent else colors.textSecondary,
                                onClick = { aiViewModel.togglePrayerFavorite(prayer) },
                                elevation = OriaElevation.NONE
                            )
                            NeumorphicIconButton(
                                icon = if (prayer.isAnswered) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = "Toggle answered prayer",
                                tint = if (prayer.isAnswered) colors.success else colors.textSecondary,
                                onClick = { aiViewModel.togglePrayerAnswered(prayer) },
                                elevation = OriaElevation.NONE
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = prayer.prayerBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        NeumorphicIconButton(
                            icon = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy prayer",
                            onClick = {
                                copyToClipboard(formatPrayer(prayer))
                                onNotify("Prayer copied")
                            },
                            elevation = OriaElevation.NONE
                        )
                        NeumorphicIconButton(
                            icon = Icons.Outlined.Share,
                            contentDescription = "Share prayer",
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, formatPrayer(prayer))
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Prayer"))
                            },
                            elevation = OriaElevation.NONE
                        )
                        NeumorphicIconButton(
                            icon = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete prayer",
                            tint = colors.error,
                            onClick = { aiViewModel.deletePrayer(prayer.id) },
                            elevation = OriaElevation.NONE
                        )
                    }
                }
            }
        }
    }

    if (showJournalModal) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var encryptPersonal by remember { mutableStateOf(uiState.isKeystoreAvailable) }
        NeumorphicModal(
            title = "Write Personal Prayer",
            subtitle = "Saved privately offline on this device",
            onDismissRequest = { showJournalModal = false }
        ) {
            NeumorphicInput(
                value = title,
                onValueChange = { title = it },
                placeholder = "Title (e.g., Morning Gratitude)",
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            NeumorphicInput(
                value = body,
                onValueChange = { body = it },
                placeholder = "Write your prayer...",
                singleLine = false,
                maxLines = 8
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (encryptPersonal) colors.primaryAccent else colors.textTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Encrypt with Android Keystore",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textPrimary
                    )
                }
                Switch(
                    checked = encryptPersonal,
                    onCheckedChange = { encryptPersonal = it }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                NeumorphicButton(
                    text = "Cancel",
                    style = NeumorphicButtonStyle.SECONDARY,
                    onClick = { showJournalModal = false },
                    modifier = Modifier.weight(1f)
                )
                NeumorphicButton(
                    text = "Save",
                    enabled = body.isNotBlank(),
                    onClick = {
                        aiViewModel.savePrayer(
                            PrayerEntryEntity(
                                title = title.trim().ifBlank { "Personal Prayer" },
                                topic = selectedTopic,
                                scriptureReference = scriptureRef.trim(),
                                prayerBody = body.trim(),
                                isAiDrafted = false,
                                languageCode = uiState.language.code
                            ),
                            encryptWithKeystore = encryptPersonal
                        )
                        showJournalModal = false
                        onNotify("Personal prayer saved")
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

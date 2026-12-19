package com.example.ui.bible

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicToggle
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.domain.audio.AudioPlaybackState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AudioPlayerSheet(
    audioState: AudioPlaybackState,
    chapterTitle: String,
    onDismiss: () -> Unit,
    onPlayChapter: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSelectVoice: (String) -> Unit,
    onSetVerseByVerse: (Boolean) -> Unit,
    onSetAutoAdvance: (Boolean) -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onVoiceNavigate: (() -> Unit)? = null,
    onImportAudioFile: ((android.net.Uri, String) -> Unit)? = null
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val importAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && onImportAudioFile != null) {
            val label = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')?.ifBlank { "Audio Chapter" }
                ?: "Audio Chapter"
            onImportAudioFile(uri, label)
        }
    }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Audio Bible",
        subtitle = if (audioState.isLocalFilePlayback) {
            "Playing imported offline audio file"
        } else {
            "Device Speech (TTS) · Or import recorded MP3/M4A files"
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Now Playing Display
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 3.dp)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = audioState.activeTitle.ifBlank { chapterTitle },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary
                )
                val statusText = when {
                    audioState.isSpeaking && audioState.isLocalFilePlayback ->
                        "Playing imported audio file · ${String.format("%.2fx", audioState.speechRate)}"
                    audioState.isSpeaking && audioState.activeVerseNumber != null ->
                        "Speaking verse ${audioState.activeVerseNumber} (${audioState.queueIndex + 1}/${audioState.queueSize})"
                    audioState.isSpeaking -> "Speaking offline via device TTS"
                    audioState.isPaused -> "Paused"
                    else -> "Ready to read aloud"
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.primaryAccent
                )
                if (audioState.sleepRemainingSeconds > 0) {
                    val m = audioState.sleepRemainingSeconds / 60
                    val s = audioState.sleepRemainingSeconds % 60
                    Text(
                        text = String.format("Sleep timer: %02d:%02d remaining", m, s),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondaryAccent
                    )
                }
                if (!audioState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = audioState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
            }

            // Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeumorphicIconButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous verse or section",
                    onClick = onPrev,
                    testTag = "audio_prev_btn"
                )
                NeumorphicIconButton(
                    icon = if (audioState.isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (audioState.isSpeaking) "Pause" else "Play",
                    size = 62.dp,
                    active = audioState.isSpeaking,
                    elevation = OriaElevation.SOFT,
                    tint = colors.primaryAccent,
                    onClick = {
                        when {
                            audioState.isSpeaking -> onPause()
                            audioState.isPaused -> onResume()
                            else -> onPlayChapter()
                        }
                    },
                    testTag = "audio_play_pause_btn"
                )
                NeumorphicIconButton(
                    icon = Icons.Rounded.Stop,
                    contentDescription = "Stop playback",
                    onClick = onStop,
                    testTag = "audio_stop_btn"
                )
                NeumorphicIconButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = "Next verse or chapter",
                    onClick = onNext,
                    testTag = "audio_next_btn"
                )
            }

            // Speed Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Reading Speed", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeumorphicIconButton(
                        icon = Icons.Rounded.Remove,
                        contentDescription = "Slower reading speed",
                        onClick = { onSetSpeed(audioState.speechRate - 0.1f) }
                    )
                    Text(
                        text = String.format("%.2fx", audioState.speechRate),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                    NeumorphicIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Faster reading speed",
                        onClick = { onSetSpeed(audioState.speechRate + 0.1f) }
                    )
                }
            }

            // Mode Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Verse-by-Verse Mode", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text("Highlights each spoken verse as TTS reads", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
                NeumorphicToggle(checked = audioState.verseByVerseMode, onCheckedChange = onSetVerseByVerse, label = "Verse by verse mode")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-Advance Chapters", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text("Continue to the next chapter automatically", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
                NeumorphicToggle(checked = audioState.autoAdvanceChapter, onCheckedChange = onSetAutoAdvance, label = "Auto advance chapters")
            }

            // Sleep Timer
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SLEEP TIMER", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Off", 5 to "5m", 15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m").forEach { (mins, lbl) ->
                        val selected = audioState.sleepTimerMinutes == mins
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 54.dp, minHeight = 48.dp)
                                .then(
                                    if (selected) Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 2.5.dp)
                                    else Modifier.neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                                )
                                .clip(RoundedCornerShape(tokens.radius.pill))
                                .clickable(role = Role.RadioButton) { onSetSleepTimer(mins) }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                color = if (selected) colors.primaryAccent else colors.textPrimary
                            )
                        }
                    }
                }
            }

            // Voice Selection
            if (audioState.availableVoices.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TTS VOICE SELECTION", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        audioState.availableVoices.take(8).forEach { v ->
                            val selected = audioState.selectedVoiceName == v.name
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(tokens.radius.md))
                                    .background(if (selected) colors.primaryAccentSoft else colors.surface)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) colors.primaryAccent else colors.divider,
                                        shape = RoundedCornerShape(tokens.radius.md)
                                    )
                                    .clickable(role = Role.RadioButton) { onSelectVoice(v.name) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = v.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.primaryAccent else colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            if (onImportAudioFile != null) {
                NeumorphicButton(
                    text = "Play Imported Audio Bible File (MP3 / M4A / OGG)",
                    leadingIcon = Icons.Rounded.AudioFile,
                    style = NeumorphicButtonStyle.SECONDARY,
                    onClick = { importAudioLauncher.launch(arrayOf("audio/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "audio_import_file_btn"
                )
            }

            if (onVoiceNavigate != null) {
                NeumorphicButton(
                    text = "Voice Command (e.g. \"Go to John 3:16\")",
                    leadingIcon = Icons.Rounded.Mic,
                    style = NeumorphicButtonStyle.SECONDARY,
                    onClick = onVoiceNavigate,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "audio_voice_nav_btn"
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Audio uses device Text-to-Speech with local notification controls. Voice commands use Android's speech recognizer (no microphone permission stored by ORIA). Offline voice quality and Shona/Ndebele speech support depend on the language packs installed on your device.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary
            )
        }
    }
}

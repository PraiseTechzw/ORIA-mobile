package com.example.ui.bible

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.domain.audio.ScriptureAudioService
import kotlin.math.abs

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
    onPrevChapter: () -> Unit = {},
    onNextChapter: () -> Unit = {},
    onSetSpeed: (Float) -> Unit,
    onSetPitch: (Float) -> Unit = {},
    onSelectVoice: (String) -> Unit,
    onPreviewVoice: (String) -> Unit = onSelectVoice,
    onSetVerseByVerse: (Boolean) -> Unit,
    onSetAutoAdvance: (Boolean) -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onVoiceNavigate: (() -> Unit)? = null,
    onImportAudioFile: ((android.net.Uri, String) -> Unit)? = null,
    onOpenVoiceSelector: (() -> Unit)? = null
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

    val waveTransition = rememberInfiniteTransition(label = "audio_wave")
    val waveA by waveTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wave_a"
    )
    val waveB by waveTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(680, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wave_b"
    )
    val waveC by waveTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(430, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wave_c"
    )

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Ebook Audio Bible",
        subtitle = if (audioState.isLocalFilePlayback) {
            "Playing imported offline audio file"
        } else {
            "Natural read-along speech · Highlights & scrolls verses"
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Now Playing Display with Animated Waveform Bars
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 3.dp)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(22.dp)
                ) {
                    val factors = listOf(waveA, waveB, waveC, waveA * 0.85f, waveB)
                    factors.forEach { f ->
                        val barH = if (audioState.isSpeaking) (6f + 16f * f).dp else 5.dp
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(barH)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (audioState.isSpeaking) colors.primaryAccent
                                    else colors.divider
                                )
                        )
                    }
                }
                Text(
                    text = audioState.activeTitle.ifBlank { chapterTitle },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary
                )
                val statusText = when {
                    audioState.isPreviewingVoice -> "Previewing selected voice…"
                    audioState.isSpeaking && audioState.isLocalFilePlayback ->
                        "Playing imported audio file · ${String.format("%.2fx", audioState.speechRate)}"
                    audioState.isSpeaking && audioState.activeVerseNumber != null ->
                        "Reading verse ${audioState.activeVerseNumber} (${audioState.queueIndex + 1}/${audioState.queueSize})"
                    audioState.isSpeaking -> "Reading aloud offline via device voice"
                    audioState.isPaused -> "Paused · Tap Play to resume"
                    else -> "Ready · Choose voice, pace, and warmth below"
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

            // Transport Controls: Prev Chapter · Prev Verse · Play/Pause · Stop · Next Verse · Next Chapter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeumorphicIconButton(
                    icon = Icons.Rounded.FastRewind,
                    contentDescription = "Previous chapter",
                    onClick = onPrevChapter,
                    testTag = "audio_prev_chapter_btn"
                )
                NeumorphicIconButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous verse",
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
                    contentDescription = "Next verse",
                    onClick = onNext,
                    testTag = "audio_next_btn"
                )
                NeumorphicIconButton(
                    icon = Icons.Rounded.FastForward,
                    contentDescription = "Next chapter",
                    onClick = onNextChapter,
                    testTag = "audio_next_chapter_btn"
                )
            }

            // Narrator Persona & Voice Selector Modal Launcher
            if (onOpenVoiceSelector != null) {
                val activePersona = ScriptureAudioService.NARRATOR_PERSONAS.firstOrNull {
                    it.id == audioState.activePersonaId
                }
                val activeVoice = audioState.availableVoices.firstOrNull {
                    it.name == audioState.selectedVoiceName
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 60.dp)
                        .testTag("audio_open_voice_selector_btn")
                        .neumorphicRaised(
                            cornerRadius = tokens.radius.lg,
                            elevation = OriaElevation.SOFT,
                            colors = colors,
                            accentRim = true
                        )
                        .clip(RoundedCornerShape(tokens.radius.lg))
                        .clickable(role = Role.Button) { onOpenVoiceSelector() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = activePersona?.name ?: "Custom Narrator",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(activeVoice?.displayName ?: "System voice")
                                append(" · Pitch ${String.format("%.2fx", audioState.pitch)}")
                                if (audioState.availableVoices.isNotEmpty()) {
                                    append(" · ${audioState.availableVoices.size} voices")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open voice selector",
                        tint = colors.primaryAccent
                    )
                }
            }

            // Speed Control + Natural Presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reading Pace", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Remove,
                            contentDescription = "Slower reading speed",
                            onClick = { onSetSpeed(audioState.speechRate - 0.05f) },
                            testTag = "audio_speed_down_btn"
                        )
                        Text(
                            text = String.format("%.2fx", audioState.speechRate),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent
                        )
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Faster reading speed",
                            onClick = { onSetSpeed(audioState.speechRate + 0.05f) },
                            testTag = "audio_speed_up_btn"
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScriptureAudioService.SPEED_PRESETS.forEach { preset ->
                        val selected = abs(audioState.speechRate - preset.rate) < 0.03f
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .then(
                                    if (selected) Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 2.dp)
                                    else Modifier.neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                                )
                                .clip(RoundedCornerShape(tokens.radius.pill))
                                .clickable(role = Role.RadioButton) { onSetSpeed(preset.rate) }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${preset.label} ${String.format("%.2fx", preset.rate)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                color = if (selected) colors.primaryAccent else colors.textPrimary
                            )
                        }
                    }
                }
            }

            // Voice Warmth (Pitch) Control
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Voice Warmth (Tone)", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(
                            text = ScriptureAudioService.pitchDescriptor(audioState.pitch),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Text(
                        text = String.format("%.2fx", audioState.pitch),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                }
                Slider(
                    value = audioState.pitch,
                    onValueChange = onSetPitch,
                    valueRange = 0.70f..1.35f,
                    steps = 31,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.primaryAccent,
                        activeTrackColor = colors.primaryAccent,
                        inactiveTrackColor = colors.divider
                    ),
                    modifier = Modifier.testTag("audio_pitch_slider")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Remove,
                            contentDescription = "Lower voice tone by 0.02",
                            onClick = { onSetPitch(audioState.pitch - 0.02f) },
                            elevation = OriaElevation.SUBTLE,
                            testTag = "audio_pitch_down_btn"
                        )
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Raise voice tone by 0.02",
                            onClick = { onSetPitch(audioState.pitch + 0.02f) },
                            elevation = OriaElevation.SUBTLE,
                            testTag = "audio_pitch_up_btn"
                        )
                    }
                    NeumorphicButton(
                        text = "Reset 0.94×",
                        onClick = { onSetPitch(0.94f) },
                        style = NeumorphicButtonStyle.SECONDARY,
                        testTag = "audio_pitch_reset_btn"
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
                    Text("Verse-by-Verse Follow", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text("Highlights & auto-scrolls each spoken verse", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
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
                    Text("Seamlessly read on into the next chapter", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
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

            // Inline Voice Library fallback only when dedicated VoiceSelectorModal isn't wired
            if (onOpenVoiceSelector == null && audioState.availableVoices.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "NARRATOR VOICES (${audioState.availableVoices.size})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.textTertiary
                        )
                        if (audioState.selectedVoiceName.isNotBlank()) {
                            Text(
                                text = "Tap speaker to preview",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        audioState.availableVoices.forEach { v ->
                            val selected = audioState.selectedVoiceName == v.name
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .clip(RoundedCornerShape(tokens.radius.md))
                                    .background(if (selected) colors.primaryAccentSoft else colors.surface)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) colors.primaryAccent else colors.divider,
                                        shape = RoundedCornerShape(tokens.radius.md)
                                    )
                                    .clickable(role = Role.RadioButton) { onSelectVoice(v.name) }
                                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = v.displayName,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) colors.primaryAccent else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = if (v.isOfflineCapable) "Offline" else "Online",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (v.isOfflineCapable) colors.success else colors.secondaryAccent
                                        )
                                        Text(
                                            text = "· ${v.qualityLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textTertiary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onPreviewVoice(v.name) },
                                    modifier = Modifier.testTag("audio_preview_${v.name.take(18)}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Test ${v.displayName}",
                                        tint = if (selected) colors.primaryAccent else colors.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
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
                text = "Uses your device's installed speech voices (no extra permissions stored). For richer studio narration or Shona/Ndebele packs, install voices in Android Settings → Text-to-Speech, or import local MP3/M4A files above.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary
            )
        }
    }
}

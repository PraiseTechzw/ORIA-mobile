package com.example.ui.bible

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.domain.audio.AudioPlaybackState
import com.example.domain.audio.NarratorPersona
import com.example.domain.audio.ScriptureAudioService

private fun personaIcon(id: String): ImageVector = when (id) {
    "warm_storyteller" -> Icons.AutoMirrored.Rounded.MenuBook
    "calm_meditative" -> Icons.Rounded.NightsStay
    "classic_scholar" -> Icons.Rounded.School
    "crisp_study" -> Icons.Rounded.Speed
    "bright_devotional" -> Icons.Rounded.WbSunny
    else -> Icons.Rounded.Tune
}

/**
 * Dedicated modal sheet for choosing narrator personas, tuning exact vocal pitch/tone,
 * searching/filtering installed device voices, and previewing samples live.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceSelectorModal(
    audioState: AudioPlaybackState,
    onDismiss: () -> Unit,
    onSelectPersona: (NarratorPersona) -> Unit,
    onSetPitch: (Float) -> Unit,
    onSelectVoice: (String) -> Unit,
    onPreviewVoice: (String) -> Unit,
    onPreviewCurrent: () -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("ALL") }

    val activePersona = remember(audioState.activePersonaId) {
        ScriptureAudioService.NARRATOR_PERSONAS.firstOrNull { it.id == audioState.activePersonaId }
    }
    val activeVoice = remember(audioState.availableVoices, audioState.selectedVoiceName) {
        audioState.availableVoices.firstOrNull { it.name == audioState.selectedVoiceName }
    }
    val languageGroups = remember(audioState.availableVoices) {
        audioState.availableVoices.map { it.languageGroup }.distinct().sorted()
    }
    val filteredVoices = remember(audioState.availableVoices, searchQuery, activeFilter) {
        val q = searchQuery.trim().lowercase()
        audioState.availableVoices.filter { v ->
            val matchesFilter = when (activeFilter) {
                "ALL" -> true
                "OFFLINE" -> v.isOfflineCapable
                else -> v.languageGroup.equals(activeFilter, ignoreCase = true)
            }
            val matchesQuery = q.isEmpty() ||
                v.displayName.lowercase().contains(q) ||
                v.localeTag.lowercase().contains(q) ||
                v.languageGroup.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    val waveTransition = rememberInfiniteTransition(label = "voice_selector_wave")
    val w1 by waveTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(460, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "vs_w1"
    )
    val w2 by waveTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(610, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "vs_w2"
    )
    val w3 by waveTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "vs_w3"
    )

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Narrator & Voice Studio",
        subtitle = "Personas, fine pitch tuning & synchronized read-along voice"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Active Voice Preview Hero Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 3.dp)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.primaryAccent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (audioState.isPreviewingVoice) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(w1, w2, w3).forEach { factor ->
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height((6f + 16f * factor).dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(colors.primaryAccent)
                                )
                            }
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = activePersona?.name ?: "Custom Voice Profile",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activeVoice?.displayName ?: "System Default Speech Voice",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Pitch ${String.format("%.2fx", audioState.pitch)} · ${ScriptureAudioService.pitchDescriptor(audioState.pitch)} · Pace ${String.format("%.2fx", audioState.speechRate)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent
                    )
                }
                NeumorphicIconButton(
                    icon = if (audioState.isPreviewingVoice) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                    contentDescription = "Preview active narrator voice",
                    active = audioState.isPreviewingVoice,
                    tint = colors.primaryAccent,
                    onClick = onPreviewCurrent,
                    testTag = "voice_modal_preview_active_btn"
                )
            }

            // Narrator Personas Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NARRATOR PERSONAS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.textTertiary
                    )
                    if (audioState.activePersonaId == "custom") {
                        Text(
                            text = "Custom tuned",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScriptureAudioService.NARRATOR_PERSONAS.forEach { persona ->
                        val selected = audioState.activePersonaId == persona.id
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) colors.primaryAccent else colors.divider,
                            animationSpec = tween(tokens.animation.fastMs),
                            label = "persona_border"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 64.dp)
                                .testTag("voice_persona_${persona.id}")
                                .neumorphicRaised(
                                    cornerRadius = tokens.radius.lg,
                                    elevation = if (selected) OriaElevation.SOFT else OriaElevation.SUBTLE,
                                    colors = colors,
                                    accentRim = selected
                                )
                                .clip(RoundedCornerShape(tokens.radius.lg))
                                .border(
                                    width = if (selected) 1.5.dp else 0.75.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(tokens.radius.lg)
                                )
                                .clickable(role = Role.RadioButton) { onSelectPersona(persona) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(tokens.radius.md))
                                    .background(
                                        if (selected) colors.primaryAccent else colors.primaryAccent.copy(alpha = 0.12f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = personaIcon(persona.id),
                                    contentDescription = null,
                                    tint = if (selected) colors.onPrimaryAccent else colors.primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = persona.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) colors.primaryAccent else colors.textPrimary
                                    )
                                    Text(
                                        text = "· ${persona.tagline}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textTertiary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = persona.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 2
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Pitch ${String.format("%.2fx", persona.pitch)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.primaryAccent
                                    )
                                    Text(
                                        text = "Pace ${String.format("%.2fx", persona.speechRate)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textTertiary
                                    )
                                }
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Active persona",
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Precision Pitch & Tone Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 2.5.dp)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Vocal Pitch & Warmth",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary
                        )
                        Text(
                            text = ScriptureAudioService.pitchDescriptor(audioState.pitch),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Text(
                        text = String.format("%.2fx", audioState.pitch),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
                    modifier = Modifier.testTag("voice_modal_pitch_slider")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0.85f to "Deep",
                        0.94f to "Warm",
                        1.00f to "Natural",
                        1.12f to "Bright"
                    ).forEach { (presetPitch, label) ->
                        val selected = kotlin.math.abs(audioState.pitch - presetPitch) < 0.02f
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(tokens.radius.pill))
                                .background(
                                    if (selected) colors.primaryAccent else colors.surfaceElevated
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) colors.primaryAccent else colors.divider,
                                    shape = RoundedCornerShape(tokens.radius.pill)
                                )
                                .clickable(role = Role.RadioButton) { onSetPitch(presetPitch) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$label ${String.format("%.2f", presetPitch)}×",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) colors.onPrimaryAccent else colors.textPrimary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Remove,
                            contentDescription = "Lower pitch by 0.02",
                            onClick = { onSetPitch(audioState.pitch - 0.02f) },
                            elevation = OriaElevation.SUBTLE,
                            testTag = "voice_modal_pitch_down_btn"
                        )
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Raise pitch by 0.02",
                            onClick = { onSetPitch(audioState.pitch + 0.02f) },
                            elevation = OriaElevation.SUBTLE,
                            testTag = "voice_modal_pitch_up_btn"
                        )
                    }
                    NeumorphicButton(
                        text = "Preview Pitch",
                        leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                        style = NeumorphicButtonStyle.SECONDARY,
                        onClick = onPreviewCurrent,
                        testTag = "voice_modal_preview_pitch_btn"
                    )
                }
            }

            // Installed Device Voices with Search & Language Filter
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "DEVICE VOICES (${filteredVoices.size}/${audioState.availableVoices.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textTertiary
                )

                if (audioState.availableVoices.size > 4) {
                    NeumorphicInput(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "Search voice name or language",
                        leadingIcon = Icons.Rounded.Search,
                        onClear = { searchQuery = "" },
                        testTag = "voice_modal_search_input"
                    )
                }

                if (audioState.availableVoices.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val filters = listOf("ALL" to "All", "OFFLINE" to "Offline") +
                            languageGroups.map { it to it }
                        items(filters) { (key, label) ->
                            val selected = activeFilter == key
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(tokens.radius.pill))
                                    .background(if (selected) colors.primaryAccent else colors.surfaceElevated)
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) colors.primaryAccent else colors.divider,
                                        shape = RoundedCornerShape(tokens.radius.pill)
                                    )
                                    .clickable(role = Role.Tab) { activeFilter = key }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) colors.onPrimaryAccent else colors.textPrimary
                                )
                            }
                        }
                    }
                }

                if (filteredVoices.isEmpty()) {
                    Text(
                        text = if (audioState.availableVoices.isEmpty()) {
                            "No additional speech voices reported by this device yet. The system default voice will be used."
                        } else {
                            "No installed voices match your filter."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredVoices.forEach { voice ->
                            val selected = audioState.selectedVoiceName == voice.name
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 54.dp)
                                    .clip(RoundedCornerShape(tokens.radius.md))
                                    .background(if (selected) colors.primaryAccentSoft else colors.surface)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) colors.primaryAccent else colors.divider,
                                        shape = RoundedCornerShape(tokens.radius.md)
                                    )
                                    .clickable(role = Role.RadioButton) { onSelectVoice(voice.name) }
                                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected voice",
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = voice.displayName,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) colors.primaryAccent else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = if (voice.isOfflineCapable) "Offline" else "Online",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (voice.isOfflineCapable) colors.success else colors.secondaryAccent
                                        )
                                        Text(
                                            text = "· ${voice.qualityLabel} · ${voice.localeTag}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textTertiary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onPreviewVoice(voice.name) },
                                    modifier = Modifier.testTag("voice_modal_preview_${voice.name.take(18)}")
                                ) {
                                    Icon(
                                        imageVector = if (selected && audioState.isPreviewingVoice) {
                                            Icons.Rounded.GraphicEq
                                        } else {
                                            Icons.AutoMirrored.Rounded.VolumeUp
                                        },
                                        contentDescription = "Preview ${voice.displayName}",
                                        tint = if (selected) colors.primaryAccent else colors.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Device text-to-speech powers offline playback & synchronized word highlighting. For additional HD or regional voices (including Shona/Ndebele packs), install voice data in Android Settings → Text-to-Speech.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary
            )
        }
    }
}

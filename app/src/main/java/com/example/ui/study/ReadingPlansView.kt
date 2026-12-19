package com.example.ui.study

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.NeumorphicModal
import com.example.core.components.NeumorphicProgressRing
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.data.local.ReadingPlanEntity
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.ui.OriaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadingPlansView(
    viewModel: OriaViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    val plansWithProgress by viewModel.plansWithProgress.collectAsStateWithLifecycle()
    val recentHistory by viewModel.recentHistory.collectAsStateWithLifecycle()

    var showCreateCustomModal by remember { mutableStateOf(false) }
    var reminderPlanTarget by remember { mutableStateOf<ReadingPlanEntity?>(null) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingNotificationAction?.invoke()
        } else {
            viewModel.notifyMessage("Enable notification permission to receive daily reading reminders.")
        }
        pendingNotificationAction = null
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                action()
            } else {
                pendingNotificationAction = action
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            action()
        }
    }

    val todayEpoch = remember { System.currentTimeMillis() / 86_400_000L }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
    ) {
        item(key = "plans_header_action") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${plansWithProgress.size} READING PLANS",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent
                    )
                    Text(
                        text = "Includes custom schedules & reminders",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                NeumorphicButton(
                    text = "Custom",
                    onClick = { showCreateCustomModal = true },
                    leadingIcon = Icons.Rounded.Add,
                    style = NeumorphicButtonStyle.SECONDARY,
                    testTag = "create_custom_plan_btn"
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Plans and schedules are optional reading habit aids — never a measure of your faith, devotion, or standing with God.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary
            )
        }

        items(plansWithProgress, key = { it.plan.id }) { pwp ->
            var expanded by remember(pwp.plan.id) { mutableStateOf(pwp.plan.isActive) }
            val startDay = pwp.plan.startDateEpochDay ?: todayEpoch
            val elapsedDays = ((todayEpoch - startDay) + 1L).coerceAtLeast(1L).toInt()
            val expectedCompleted = elapsedDays.coerceAtMost(pwp.plan.totalDays)
            val missedDays = if (!pwp.plan.isPaused && pwp.plan.isActive) {
                (expectedCompleted - pwp.completedCount).coerceAtLeast(0)
            } else 0

            NeumorphicCard(
                elevation = OriaElevation.SOFT,
                accentRim = pwp.plan.isActive && !pwp.plan.isPaused,
                onClick = { expanded = !expanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeumorphicProgressRing(
                        progress = pwp.progressFraction,
                        centerLabel = "${(pwp.progressFraction * 100).toInt()}%",
                        centerSublabel = "${pwp.completedCount}/${pwp.plan.totalDays}",
                        size = 78.dp,
                        strokeWidth = 7.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        val badge = buildList {
                            add(pwp.plan.category.uppercase())
                            if (pwp.plan.isActive && pwp.plan.isPaused) add("PAUSED")
                            else if (pwp.plan.isActive) add("ACTIVE")
                        }.joinToString(" · ")
                        Text(badge, style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                        Text(pwp.plan.title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        Text(pwp.plan.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        if (missedDays > 0) {
                            Text(
                                text = "$missedDays ${if (missedDays == 1) "day" else "days"} behind schedule",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.error
                            )
                        }
                    }
                    if (pwp.plan.isCustom) {
                        NeumorphicIconButton(
                            icon = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete custom plan",
                            onClick = { viewModel.deleteCustomPlan(pwp.plan.id) },
                            elevation = OriaElevation.NONE
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Toolbar
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!pwp.plan.isActive) {
                        StudyPillChip(
                            label = "Set Active",
                            selected = false,
                            onClick = { viewModel.setActivePlan(pwp.plan.id) }
                        )
                    }
                    StudyPillChip(
                        label = if (pwp.plan.isPaused) "Resume" else "Pause",
                        selected = pwp.plan.isPaused,
                        onClick = { viewModel.setPlanPaused(pwp.plan.id, !pwp.plan.isPaused) }
                    )
                    if (missedDays > 0) {
                        StudyPillChip(
                            label = "Catch Up",
                            selected = false,
                            onClick = { viewModel.catchUpPlan(pwp) }
                        )
                    }
                    StudyPillChip(
                        label = if (pwp.plan.reminderEnabled) {
                            String.format("Reminder %02d:%02d", pwp.plan.reminderHour, pwp.plan.reminderMinute)
                        } else {
                            "Set Reminder"
                        },
                        selected = pwp.plan.reminderEnabled,
                        onClick = { reminderPlanTarget = pwp.plan }
                    )
                }

                if (expanded) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val previewDays = remember(pwp.days, pwp.completedDayNumbers) {
                        val nextIdx = pwp.days.indexOfFirst { it.dayNumber !in pwp.completedDayNumbers }.coerceAtLeast(0)
                        val start = (nextIdx - 2).coerceAtLeast(0)
                        val end = (start + 14).coerceAtMost(pwp.days.size)
                        pwp.days.subList(start, end)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        previewDays.forEach { day ->
                            val done = day.dayNumber in pwp.completedDayNumbers
                            val usfm = day.usfmCode.ifBlank {
                                CanonicalBibleCatalog.byEnglishName[day.bookName.lowercase()]?.usfmCode ?: "GEN"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                                    .clip(RoundedCornerShape(tokens.radius.md))
                                    .clickable(role = Role.Button) {
                                        onOpenPassage(usfm, day.chapterNumber, 1)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Checkbox) {
                                            viewModel.togglePlanDayCompleted(pwp.plan.id, day.dayNumber, !done)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (done) "Mark day ${day.dayNumber} incomplete" else "Mark day ${day.dayNumber} complete",
                                        tint = if (done) colors.success else colors.textTertiary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Day ${day.dayNumber} · ${day.passageLabel.ifBlank { day.title }}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = day.reflection,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                        maxLines = 2
                                    )
                                }
                                if (day.reflection.isNotBlank()) {
                                    NeumorphicIconButton(
                                        icon = Icons.Rounded.EditNote,
                                        contentDescription = "Save reflection to private notes",
                                        tint = colors.secondaryAccent,
                                        elevation = OriaElevation.NONE,
                                        onClick = {
                                            viewModel.saveNote(
                                                title = "${pwp.plan.title} · Day ${day.dayNumber}",
                                                body = "Passage: ${day.passageLabel.ifBlank { day.title }}\n\nReflection prompt:\n${day.reflection}\n\nMy response:\n",
                                                tags = "devotional,reflection",
                                                noteType = "CHAPTER",
                                                attachedReferences = day.passageLabel.ifBlank { day.title },
                                                bookNameOverride = day.bookName,
                                                usfmCodeOverride = usfm,
                                                chapterNumberOverride = day.chapterNumber
                                            )
                                        },
                                        testTag = "plan_save_reflection_${pwp.plan.id}_${day.dayNumber}"
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = "Open passage",
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (pwp.days.size > previewDays.size) {
                            Text(
                                text = "Showing window around your current day (${pwp.days.size} total days in schedule).",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary
                            )
                        }
                    }
                }
            }
        }

        // Reading History Trail
        if (recentHistory.isNotEmpty()) {
            item(key = "plan_history_hdr") {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.History, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(18.dp))
                    Text("RECENT READING HISTORY", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                }
            }
            val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
            items(recentHistory.take(8), key = { "hist_${it.id}" }) { h ->
                val usfm = CanonicalBibleCatalog.byEnglishName[h.bookName.lowercase()]?.usfmCode ?: "PSA"
                NeumorphicCard(
                    elevation = OriaElevation.SUBTLE,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    onClick = { onOpenPassage(usfm, h.chapterNumber, h.verseNumber) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${h.bookName} ${h.chapterNumber} · ${h.translationCode}",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = fmt.format(Date(h.visitedAt)),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textTertiary
                        )
                    }
                }
            }
        }
    }

    if (showCreateCustomModal) {
        CustomPlanModal(
            onDismiss = { showCreateCustomModal = false },
            onCreate = { title, desc, scope, days, remEnabled, hr, min ->
                val commit = {
                    viewModel.createCustomPlan(title, desc, scope, days, remEnabled, hr, min)
                    showCreateCustomModal = false
                }
                if (remEnabled) runWithNotificationPermission(commit) else commit()
            }
        )
    }

    reminderPlanTarget?.let { plan ->
        ReminderConfigModal(
            plan = plan,
            onDismiss = { reminderPlanTarget = null },
            onSave = { enabled, hr, min ->
                val commit = {
                    viewModel.setPlanReminder(plan, enabled, hr, min)
                    reminderPlanTarget = null
                }
                if (enabled) runWithNotificationPermission(commit) else commit()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomPlanModal(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int, Boolean, Int, Int) -> Unit
) {
    val colors = OriaTheme.colors
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var scope by remember { mutableStateOf("NT") }
    var days by remember { mutableIntStateOf(30) }
    var reminderEnabled by remember { mutableStateOf(false) }
    var reminderHour by remember { mutableIntStateOf(7) }

    NeumorphicModal(
        onDismissRequest = onDismiss,
        title = "Create Custom Plan",
        subtitle = "Generated across real canonical chapter ranges"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 440.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NeumorphicInput(value = title, onValueChange = { title = it }, placeholder = "Plan title (e.g., Morning Gospels)")
            NeumorphicInput(value = description, onValueChange = { description = it }, placeholder = "Goal or description (optional)")
            Text("PASSAGE SCOPE", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("FULL" to "Full Bible", "OT" to "Old Test.", "NT" to "New Test.", "GOSPELS" to "Gospels", "WISDOM" to "Wisdom", "PSA" to "Psalms", "PRO" to "Proverbs", "JHN" to "John", "ROM" to "Romans").forEach { (k, lbl) ->
                    StudyPillChip(label = lbl, selected = scope == k, onClick = { scope = k })
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Duration (Days)", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeumorphicIconButton(icon = Icons.Rounded.Remove, contentDescription = "Fewer days", onClick = { days = (days - 5).coerceAtLeast(3) })
                    Text("$days d", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                    NeumorphicIconButton(icon = Icons.Rounded.Add, contentDescription = "More days", onClick = { days = (days + 5).coerceAtMost(365) })
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Reminder", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                StudyPillChip(
                    label = if (reminderEnabled) String.format("%02d:00", reminderHour) else "Off",
                    selected = reminderEnabled,
                    onClick = { reminderEnabled = !reminderEnabled }
                )
            }
            if (reminderEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reminder Hour", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeumorphicIconButton(icon = Icons.Rounded.Remove, contentDescription = "Earlier hour", onClick = { reminderHour = (reminderHour - 1 + 24) % 24 })
                        Text(String.format("%02d:00", reminderHour), style = MaterialTheme.typography.titleSmall, color = colors.primaryAccent)
                        NeumorphicIconButton(icon = Icons.Rounded.Add, contentDescription = "Later hour", onClick = { reminderHour = (reminderHour + 1) % 24 })
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeumorphicButton(text = "Cancel", onClick = onDismiss, style = NeumorphicButtonStyle.SECONDARY, modifier = Modifier.weight(1f))
                NeumorphicButton(
                    text = "Create",
                    onClick = { onCreate(title, description, scope, days, reminderEnabled, reminderHour, 0) },
                    style = NeumorphicButtonStyle.PRIMARY,
                    modifier = Modifier.weight(1f),
                    testTag = "confirm_create_plan_btn"
                )
            }
        }
    }
}

@Composable
private fun ReminderConfigModal(
    plan: ReadingPlanEntity,
    onDismiss: () -> Unit,
    onSave: (enabled: Boolean, hour: Int, minute: Int) -> Unit
) {
    val colors = OriaTheme.colors
    var enabled by remember { mutableStateOf(plan.reminderEnabled) }
    var hour by remember { mutableIntStateOf(plan.reminderHour) }
    var minute by remember { mutableIntStateOf(plan.reminderMinute) }

    NeumorphicModal(
        onDismissRequest = onDismiss,
        title = "Daily Reminder",
        subtitle = plan.title
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Enable Notifications", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            NeumorphicIconButton(
                icon = if (enabled) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                contentDescription = if (enabled) "Disable reminder" else "Enable reminder",
                active = enabled,
                onClick = { enabled = !enabled }
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Time", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeumorphicIconButton(icon = Icons.Rounded.Remove, contentDescription = "Earlier 15 minutes", onClick = {
                    val total = (hour * 60 + minute - 15 + 1440) % 1440
                    hour = total / 60; minute = total % 60
                })
                Text(String.format("%02d:%02d", hour, minute), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
                NeumorphicIconButton(icon = Icons.Rounded.Add, contentDescription = "Later 15 minutes", onClick = {
                    val total = (hour * 60 + minute + 15) % 1440
                    hour = total / 60; minute = total % 60
                })
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeumorphicButton(text = "Cancel", onClick = onDismiss, style = NeumorphicButtonStyle.SECONDARY, modifier = Modifier.weight(1f))
            NeumorphicButton(
                text = "Save",
                onClick = { onSave(enabled, hour, minute) },
                style = NeumorphicButtonStyle.PRIMARY,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

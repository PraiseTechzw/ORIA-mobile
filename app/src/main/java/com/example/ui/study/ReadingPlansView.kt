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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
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
import com.example.core.components.HideTabBarWhile
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicCheckboxRow
import com.example.core.components.NeumorphicDeleteActionSheet
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.NeumorphicProgressRing
import com.example.core.components.NeumorphicTimePickerModal
import com.example.core.components.RegisterScrollToTop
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

    var query by remember { mutableStateOf("") }
    var showCreateCustomModal by remember { mutableStateOf(false) }
    var reminderPlanTarget by remember { mutableStateOf<ReadingPlanEntity?>(null) }
    var pendingDeletePlan by remember { mutableStateOf<ReadingPlanEntity?>(null) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    HideTabBarWhile(showCreateCustomModal || reminderPlanTarget != null)

    val filteredPlans = remember(plansWithProgress, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) plansWithProgress
        else plansWithProgress.filter {
            it.plan.title.lowercase().contains(q) ||
                it.plan.subtitle.lowercase().contains(q) ||
                it.plan.category.lowercase().contains(q)
        }
    }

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

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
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
            Spacer(modifier = Modifier.height(8.dp))
            NeumorphicInput(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search reading plans...",
                leadingIcon = Icons.Rounded.Search,
                onClear = { query = "" },
                testTag = "plans_search_input"
            )
        }

        items(filteredPlans, key = { it.plan.id }) { pwp ->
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
                            onClick = { pendingDeletePlan = pwp.plan },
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

    pendingDeletePlan?.let { plan ->
        NeumorphicDeleteActionSheet(
            title = "Delete \"${plan.title}\"?",
            message = "This removes your custom reading plan and its progress log.",
            confirmLabel = "Delete Plan",
            onConfirm = {
                viewModel.deleteCustomPlan(plan.id)
                pendingDeletePlan = null
            },
            onDismiss = { pendingDeletePlan = null }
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
    var reminderMinute by remember { mutableIntStateOf(0) }
    var showTimePicker by remember { mutableStateOf(false) }

    NeumorphicBottomSheet(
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
            NeumorphicCheckboxRow(
                title = "Daily Reminder",
                subtitle = if (reminderEnabled) "Scheduled at ${String.format("%02d:%02d", reminderHour, reminderMinute)}" else "Tap to add a daily reading alert",
                checked = reminderEnabled,
                onCheckedChange = { reminderEnabled = it },
                testTag = "create_plan_reminder_checkbox"
            )
            if (reminderEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) { showTimePicker = true }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(18.dp))
                        Text("Reminder Time", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    }
                    Text(
                        text = String.format("%02d:%02d", reminderHour, reminderMinute),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeumorphicButton(text = "Cancel", onClick = onDismiss, style = NeumorphicButtonStyle.SECONDARY, modifier = Modifier.weight(1f))
                NeumorphicButton(
                    text = "Create",
                    onClick = { onCreate(title, description, scope, days, reminderEnabled, reminderHour, reminderMinute) },
                    style = NeumorphicButtonStyle.PRIMARY,
                    modifier = Modifier.weight(1f),
                    testTag = "confirm_create_plan_btn"
                )
            }
        }
    }

    if (showTimePicker) {
        NeumorphicTimePickerModal(
            title = "Plan Reminder Time",
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                reminderHour = h
                reminderMinute = m
                showTimePicker = false
            }
        )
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
    var showTimePicker by remember { mutableStateOf(false) }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Daily Reminder",
        subtitle = plan.title
    ) {
        NeumorphicCheckboxRow(
            title = "Enable Notifications",
            subtitle = "Applies when you tap Save",
            checked = enabled,
            onCheckedChange = { enabled = it },
            testTag = "plan_reminder_enable_checkbox"
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button) { showTimePicker = true }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(20.dp))
                Column {
                    Text("Reminder Time", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text("Tap to open clock picker", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                }
            }
            Text(
                text = String.format("%02d:%02d", hour, minute),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.primaryAccent
            )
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

    if (showTimePicker) {
        NeumorphicTimePickerModal(
            title = "Reminder Time",
            initialHour = hour,
            initialMinute = minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                hour = h
                minute = m
                showTimePicker = false
            }
        )
    }
}

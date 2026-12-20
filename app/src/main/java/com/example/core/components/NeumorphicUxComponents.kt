package com.example.core.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicRaised

data class OriaActionSheetOption(
    val label: String,
    val icon: ImageVector? = null,
    val isDestructive: Boolean = false,
    val testTag: String? = null,
    val onClick: () -> Unit
)

/**
 * Slides up from the bottom using platform ModalBottomSheet with clear action rows and a Cancel row.
 * Designed for risky actions (Delete / Clear All) and focused short choice lists.
 */
@Composable
fun NeumorphicActionSheet(
    title: String,
    subtitle: String? = null,
    options: List<OriaActionSheetOption>,
    cancelLabel: String = "Cancel",
    onDismiss: () -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = title,
        subtitle = subtitle
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                val tint = if (option.isDestructive) colors.error else colors.textPrimary
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .then(if (option.testTag != null) Modifier.testTag(option.testTag) else Modifier)
                        .clip(RoundedCornerShape(tokens.radius.lg))
                        .background(
                            if (option.isDestructive) colors.error.copy(alpha = 0.10f)
                            else colors.surfacePressed.copy(alpha = 0.65f)
                        )
                        .clickable(role = Role.Button) {
                            option.onClick()
                            onDismiss()
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (option.icon != null) {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (option.isDestructive) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = tint
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            NeumorphicButton(
                text = cancelLabel,
                onClick = onDismiss,
                style = NeumorphicButtonStyle.SECONDARY,
                modifier = Modifier.fillMaxWidth(),
                testTag = "action_sheet_cancel_btn"
            )
        }
    }
}

/**
 * Convenience Delete confirmation action sheet for single-tap trash icons across ORIA.
 */
@Composable
fun NeumorphicDeleteActionSheet(
    title: String,
    message: String,
    confirmLabel: String = "Delete",
    confirmIcon: ImageVector? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    NeumorphicActionSheet(
        title = title,
        subtitle = message,
        options = listOf(
            OriaActionSheetOption(
                label = confirmLabel,
                icon = confirmIcon,
                isDestructive = true,
                testTag = "action_sheet_confirm_delete_btn",
                onClick = onConfirm
            )
        ),
        cancelLabel = "Keep It",
        onDismiss = onDismiss
    )
}

/**
 * Expandable accordion section for long settings, policy, or reference groups.
 */
@Composable
fun NeumorphicAccordion(
    title: String,
    subtitle: String? = null,
    initiallyExpanded: Boolean = false,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "accordion_chevron"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .neumorphicRaised(
                cornerRadius = tokens.radius.xl,
                elevation = OriaElevation.SUBTLE,
                colors = colors
            )
            .clip(RoundedCornerShape(tokens.radius.xl))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .semantics {
                    stateDescription = if (expanded) "Expanded" else "Collapsed"
                }
                .clickable(role = Role.Button) { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = colors.primaryAccent,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(chevronRotation)
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                content = content
            )
        }
    }
}

/**
 * Checkbox row for forms that have an explicit Save/Create button (instead of an instant Switch).
 */
@Composable
fun NeumorphicCheckboxRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val colors = OriaTheme.tokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(OriaTheme.tokens.radius.md))
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = colors.primaryAccent,
                uncheckedColor = colors.textTertiary,
                checkmarkColor = colors.onPrimaryAccent
            )
        )
    }
}

/**
 * Overflow menu button wrapping platform DropdownMenu so card shortcuts are always discoverable.
 */
@Composable
fun NeumorphicOverflowMenu(
    contentDescription: String = "More options",
    items: List<OriaActionSheetOption>,
    testTag: String? = null
) {
    val colors = OriaTheme.tokens.colors
    var expanded by remember { mutableStateOf(false) }
    Box {
        NeumorphicIconButton(
            icon = Icons.Rounded.MoreVert,
            contentDescription = contentDescription,
            onClick = { expanded = true },
            elevation = OriaElevation.NONE,
            testTag = testTag
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surfaceElevated
        ) {
            items.forEach { item ->
                val tint = if (item.isDestructive) colors.error else colors.textPrimary
                DropdownMenuItem(
                    text = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (item.isDestructive) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = tint
                        )
                    },
                    leadingIcon = item.icon?.let { ic ->
                        { Icon(ic, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp)) }
                    },
                    onClick = {
                        expanded = false
                        item.onClick()
                    }
                )
            }
        }
    }
}

/**
 * Platform Material 3 PlainTooltip wrapper for icon-only toolbar actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeumorphicTooltipIconButton(
    icon: ImageVector,
    tooltipText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = OriaTheme.tokens.colors.textPrimary,
    active: Boolean = false,
    elevation: OriaElevation = OriaElevation.SUBTLE,
    testTag: String? = null
) {
    val colors = OriaTheme.tokens.colors
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                containerColor = colors.surfaceElevated,
                contentColor = colors.textPrimary
            ) {
                Text(tooltipText, style = MaterialTheme.typography.labelMedium)
            }
        },
        state = rememberTooltipState(),
        modifier = modifier
    ) {
        NeumorphicIconButton(
            icon = icon,
            contentDescription = tooltipText,
            onClick = onClick,
            size = size,
            tint = tint,
            active = active,
            elevation = elevation,
            testTag = testTag
        )
    }
}

/**
 * Clickable breadcrumb trail for 3+ level navigation hierarchies (e.g. OT › Psalms › Ch. 23).
 */
@Composable
fun NeumorphicBreadcrumbs(
    segments: List<Pair<String, (() -> Unit)?>>,
    modifier: Modifier = Modifier
) {
    val colors = OriaTheme.tokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        segments.forEachIndexed { idx, (label, action) ->
            val isLast = idx == segments.lastIndex
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .then(
                        if (!isLast && action != null) {
                            Modifier.clickable(role = Role.Button, onClick = action)
                        } else Modifier
                    )
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isLast) colors.textPrimary else colors.primaryAccent
                )
            }
            if (!isLast) {
                Text("›", style = MaterialTheme.typography.labelLarge, color = colors.textTertiary)
            }
        }
    }
}

/**
 * Native Material 3 TimePicker dialog/sheet styled with ORIA colors.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeumorphicTimePickerModal(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val colors = OriaTheme.tokens.colors
    val state = rememberTimePickerState(
        initialHour = initialHour.coerceIn(0, 23),
        initialMinute = initialMinute.coerceIn(0, 59),
        is24Hour = true
    )
    NeumorphicModal(
        onDismissRequest = onDismiss,
        title = title,
        subtitle = "Select exact hour and minute",
        testTag = "time_picker_modal"
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Time picker for $title" },
            contentAlignment = Alignment.Center
        ) {
            TimePicker(
                state = state,
                colors = TimePickerDefaults.colors(
                    clockDialColor = colors.surfacePressed,
                    selectorColor = colors.primaryAccent,
                    containerColor = colors.surfaceElevated,
                    clockDialSelectedContentColor = colors.onPrimaryAccent,
                    clockDialUnselectedContentColor = colors.textPrimary,
                    timeSelectorSelectedContainerColor = colors.primaryAccentSoft,
                    timeSelectorUnselectedContainerColor = colors.surfacePressed,
                    timeSelectorSelectedContentColor = colors.primaryAccent,
                    timeSelectorUnselectedContentColor = colors.textPrimary
                )
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeumorphicButton(
                text = "Cancel",
                onClick = onDismiss,
                style = NeumorphicButtonStyle.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            NeumorphicButton(
                text = "Set Time",
                onClick = { onConfirm(state.hour, state.minute) },
                style = NeumorphicButtonStyle.PRIMARY,
                modifier = Modifier.weight(1f),
                testTag = "time_picker_confirm_btn"
            )
        }
    }
}

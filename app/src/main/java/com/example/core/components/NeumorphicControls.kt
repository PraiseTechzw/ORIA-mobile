package com.example.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicCircle
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised

enum class NeumorphicButtonStyle {
    PRIMARY,
    SECONDARY,
    GHOST
}

@Composable
fun NeumorphicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: NeumorphicButtonStyle = NeumorphicButtonStyle.SECONDARY,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    testTag: String? = null
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = tokens.animation.springDamping,
            stiffness = tokens.animation.springStiffness
        ),
        label = "button_scale"
    )

    val containerColor = when (style) {
        NeumorphicButtonStyle.PRIMARY -> colors.primaryAccent
        NeumorphicButtonStyle.SECONDARY -> colors.surface
        NeumorphicButtonStyle.GHOST -> Color.Transparent
    }

    val contentColor = when {
        !enabled -> colors.textTertiary
        style == NeumorphicButtonStyle.PRIMARY -> colors.onPrimaryAccent
        style == NeumorphicButtonStyle.SECONDARY -> colors.textPrimary
        else -> colors.primaryAccent
    }

    val baseModifier = modifier
        .defaultMinSize(minHeight = tokens.dimensions.buttonHeight)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
        .then(
            when (style) {
                NeumorphicButtonStyle.GHOST -> Modifier
                else -> Modifier.neumorphicRaised(
                    cornerRadius = tokens.radius.pill,
                    elevation = if (enabled) OriaElevation.SOFT else OriaElevation.NONE,
                    colors = colors,
                    pressed = isPressed && enabled,
                    customSurface = if (!enabled && style == NeumorphicButtonStyle.PRIMARY) {
                        colors.surfacePressed
                    } else {
                        containerColor
                    }
                )
            }
        )
        .clip(RoundedCornerShape(tokens.radius.pill))
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(color = if (style == NeumorphicButtonStyle.PRIMARY) colors.onPrimaryAccent else colors.primaryAccent),
            enabled = enabled && !isLoading,
            role = Role.Button,
            onClick = onClick
        )
        .padding(horizontal = tokens.spacing.lg, vertical = tokens.spacing.sm)

    Row(
        modifier = baseModifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = contentColor
            )
            Spacer(modifier = Modifier.width(tokens.spacing.xs))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(tokens.iconSizes.sm)
            )
            Spacer(modifier = Modifier.width(tokens.spacing.xs))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!isLoading && trailingIcon != null) {
            Spacer(modifier = Modifier.width(tokens.spacing.xs))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(tokens.iconSizes.sm)
            )
        }
    }
}

@Composable
fun NeumorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = OriaTheme.tokens.radius.xl,
    elevation: OriaElevation = OriaElevation.SOFT,
    accentRim: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(OriaTheme.tokens.spacing.lg),
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = tokens.animation.springDamping,
            stiffness = tokens.animation.springStiffness
        ),
        label = "card_scale"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .neumorphicRaised(
                cornerRadius = cornerRadius,
                elevation = elevation,
                colors = colors,
                pressed = onClick != null && isPressed,
                accentRim = accentRim
            )
            .clip(RoundedCornerShape(cornerRadius))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = colors.primaryAccent),
                        role = Role.Button,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun NeumorphicIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = OriaTheme.tokens.iconSizes.sm,
    tint: Color = OriaTheme.colors.textPrimary,
    active: Boolean = false,
    enabled: Boolean = true,
    elevation: OriaElevation = OriaElevation.SUBTLE,
    testTag: String? = null
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = tokens.animation.springDamping,
            stiffness = tokens.animation.springStiffness
        ),
        label = "icon_btn_scale"
    )

    val resolvedSize = if (size < tokens.dimensions.minTouchTarget) tokens.dimensions.minTouchTarget else size
    val resolvedTint by animateColorAsState(
        targetValue = when {
            !enabled -> colors.textTertiary
            active -> colors.primaryAccent
            else -> tint
        },
        animationSpec = tween(tokens.animation.fastMs),
        label = "icon_tint"
    )

    Box(
        modifier = modifier
            .size(resolvedSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .then(
                if (active) {
                    Modifier.neumorphicInset(cornerRadius = 999.dp, colors = colors, depth = 3.dp)
                } else {
                    Modifier.neumorphicCircle(
                        elevation = elevation,
                        colors = colors,
                        pressed = isPressed && enabled,
                        accentRim = false
                    )
                }
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = colors.primaryAccent),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = resolvedTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun NeumorphicInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    enabled: Boolean = true,
    minHeight: Dp = OriaTheme.tokens.dimensions.inputHeight,
    imeAction: ImeAction = ImeAction.Search,
    onImeAction: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    testTag: String? = null
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = minHeight)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .neumorphicInset(
                cornerRadius = if (singleLine) tokens.radius.pill else tokens.radius.lg,
                colors = colors
            )
            .padding(
                start = tokens.spacing.md,
                end = if (value.isNotEmpty() && onClear != null) tokens.spacing.xs else tokens.spacing.md,
                top = if (singleLine) 0.dp else tokens.spacing.sm,
                bottom = if (singleLine) 0.dp else tokens.spacing.sm
            ),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = colors.textTertiary,
                modifier = Modifier
                    .padding(top = if (singleLine) 0.dp else 2.dp)
                    .size(tokens.iconSizes.sm)
            )
            Spacer(modifier = Modifier.width(tokens.spacing.sm))
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textTertiary,
                    maxLines = if (singleLine) 1 else 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = singleLine,
                maxLines = maxLines,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = if (enabled) colors.textPrimary else colors.textTertiary
                ),
                cursorBrush = SolidColor(colors.primaryAccent),
                keyboardOptions = KeyboardOptions(imeAction = imeAction),
                keyboardActions = KeyboardActions(
                    onSearch = { onImeAction?.invoke() },
                    onDone = { onImeAction?.invoke() },
                    onSend = { onImeAction?.invoke() }
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (value.isNotEmpty() && onClear != null) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClick = onClear
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear text",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun NeumorphicToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    testTag: String? = null
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 4.dp,
        animationSpec = spring(
            dampingRatio = tokens.animation.springDamping,
            stiffness = tokens.animation.springStiffness
        ),
        label = "toggle_thumb"
    )
    val trackTint by animateColorAsState(
        targetValue = if (checked) colors.primaryAccentSoft else colors.surfaceInset,
        animationSpec = tween(tokens.animation.normalMs),
        label = "toggle_track"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .semantics {
                if (label != null) {
                    contentDescription = label
                }
            }
            .clip(RoundedCornerShape(tokens.radius.pill))
            .clickable(
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(30.dp)
                .neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 3.dp)
                .background(trackTint, RoundedCornerShape(tokens.radius.pill)),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .neumorphicCircle(
                        elevation = OriaElevation.SUBTLE,
                        colors = colors,
                        customSurface = if (checked) colors.primaryAccent else colors.surfaceElevated
                    )
            )
        }
    }
}

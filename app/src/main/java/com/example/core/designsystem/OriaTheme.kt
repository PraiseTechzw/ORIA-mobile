package com.example.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalOriaTokens = staticCompositionLocalOf { OriaDesignTokens() }

object OriaTheme {
    val tokens: OriaDesignTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalOriaTokens.current

    val colors: OriaColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalOriaTokens.current.colors
}

private val OriaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun OriaTheme(
    themeMode: OriaThemeMode = OriaThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val colorTokens = when (themeMode) {
        OriaThemeMode.LIGHT -> LightOriaColors
        OriaThemeMode.SEPIA -> SepiaOriaColors
        OriaThemeMode.DARK -> DarkOriaColors
        OriaThemeMode.AMOLED -> AmoledOriaColors
    }

    val tokens = OriaDesignTokens(colors = colorTokens)

    val materialScheme = when (themeMode) {
        OriaThemeMode.LIGHT, OriaThemeMode.SEPIA -> lightColorScheme(
            primary = colorTokens.primaryAccent,
            onPrimary = colorTokens.onPrimaryAccent,
            primaryContainer = colorTokens.primaryAccentSoft,
            onPrimaryContainer = colorTokens.textPrimary,
            secondary = colorTokens.secondaryAccent,
            onSecondary = colorTokens.onPrimaryAccent,
            background = colorTokens.background,
            onBackground = colorTokens.textPrimary,
            surface = colorTokens.surface,
            onSurface = colorTokens.textPrimary,
            surfaceVariant = colorTokens.surfaceInset,
            onSurfaceVariant = colorTokens.textSecondary,
            outline = colorTokens.divider,
            error = colorTokens.error,
            onError = colorTokens.onPrimaryAccent
        )

        OriaThemeMode.DARK, OriaThemeMode.AMOLED -> darkColorScheme(
            primary = colorTokens.primaryAccent,
            onPrimary = colorTokens.onPrimaryAccent,
            primaryContainer = colorTokens.primaryAccentSoft,
            onPrimaryContainer = colorTokens.textPrimary,
            secondary = colorTokens.secondaryAccent,
            onSecondary = colorTokens.onPrimaryAccent,
            background = colorTokens.background,
            onBackground = colorTokens.textPrimary,
            surface = colorTokens.surface,
            onSurface = colorTokens.textPrimary,
            surfaceVariant = colorTokens.surfaceInset,
            onSurfaceVariant = colorTokens.textSecondary,
            outline = colorTokens.divider,
            error = colorTokens.error,
            onError = colorTokens.onPrimaryAccent
        )
    }

    CompositionLocalProvider(LocalOriaTokens provides tokens) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = OriaMaterialTypography,
            shapes = OriaShapes,
            content = content
        )
    }
}

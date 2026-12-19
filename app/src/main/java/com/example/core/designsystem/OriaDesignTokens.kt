package com.example.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class OriaColorTokens(
    val mode: OriaThemeMode,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfacePressed: Color,
    val surfaceInset: Color,
    val shadowLight: Color,
    val shadowDark: Color,
    val bevelLight: Color,
    val bevelDark: Color,
    val primaryAccent: Color,
    val onPrimaryAccent: Color,
    val primaryAccentSoft: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val borderSubtle: Color,
    val divider: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val errorSoft: Color,
    val highlightAmber: Color,
    val highlightSage: Color,
    val highlightSky: Color,
    val highlightRose: Color,
    val highlightLavender: Color,
    val scrim: Color
) {
    fun highlightColorFor(key: String?): Color? = when (key) {
        "amber" -> highlightAmber
        "sage" -> highlightSage
        "sky" -> highlightSky
        "rose" -> highlightRose
        "lavender" -> highlightLavender
        else -> null
    }
}

val LightOriaColors = OriaColorTokens(
    mode = OriaThemeMode.LIGHT,
    background = Color(0xFFEDE8DF),
    surface = Color(0xFFF0ECE4),
    surfaceElevated = Color(0xFFF5F2EC),
    surfacePressed = Color(0xFFE6E0D5),
    surfaceInset = Color(0xFFE7E2D8),
    shadowLight = Color(0xFFFFFFFF),
    shadowDark = Color(0xFFC8C0B2),
    bevelLight = Color(0xB8FFFFFF),
    bevelDark = Color(0x389A9080),
    primaryAccent = Color(0xFF9C7638),       // Refined antique brass / gold
    onPrimaryAccent = Color(0xFFFFFCF7),
    primaryAccentSoft = Color(0x289C7638),
    secondaryAccent = Color(0xFF3E5663),     // Deep contemplative slate
    textPrimary = Color(0xFF23201C),
    textSecondary = Color(0xFF5E574E),
    textTertiary = Color(0xFF877F74),
    borderSubtle = Color(0x55FFFFFF),
    divider = Color(0x2A786D5C),
    success = Color(0xFF4F7A5B),
    warning = Color(0xFFB37A2E),
    error = Color(0xFFA94A44),
    errorSoft = Color(0x1FA94A44),
    highlightAmber = Color(0x4DF3C969),
    highlightSage = Color(0x4D8BB896),
    highlightSky = Color(0x4D80AFCB),
    highlightRose = Color(0x4DD6939B),
    highlightLavender = Color(0x4DA79BC9),
    scrim = Color(0x661A1714)
)

val SepiaOriaColors = OriaColorTokens(
    mode = OriaThemeMode.SEPIA,
    background = Color(0xFFEDE0C8),
    surface = Color(0xFFF2E6D0),
    surfaceElevated = Color(0xFFF7EEDA),
    surfacePressed = Color(0xFFE4D5BA),
    surfaceInset = Color(0xFFE5D7BE),
    shadowLight = Color(0xFFFCF5E6),
    shadowDark = Color(0xFFC2AF8E),
    bevelLight = Color(0xAAFFF9ED),
    bevelDark = Color(0x3D8B7048),
    primaryAccent = Color(0xFF8C5B27),       // Warm burnished umber / leather gold
    onPrimaryAccent = Color(0xFFFFFAF2),
    primaryAccentSoft = Color(0x288C5B27),
    secondaryAccent = Color(0xFF566B5E),     // Muted olive sage
    textPrimary = Color(0xFF33261A),
    textSecondary = Color(0xFF66513C),
    textTertiary = Color(0xFF8B735B),
    borderSubtle = Color(0x55FFF5E2),
    divider = Color(0x307A5F3E),
    success = Color(0xFF4C7554),
    warning = Color(0xFFA66B22),
    error = Color(0xFF9F423B),
    errorSoft = Color(0x1F9F423B),
    highlightAmber = Color(0x52E6B554),
    highlightSage = Color(0x4A7FA884),
    highlightSky = Color(0x4A709DB8),
    highlightRose = Color(0x4AC97F87),
    highlightLavender = Color(0x4A9889B8),
    scrim = Color(0x6622180E)
)

val DarkOriaColors = OriaColorTokens(
    mode = OriaThemeMode.DARK,
    background = Color(0xFF1F2227),
    surface = Color(0xFF23272D),
    surfaceElevated = Color(0xFF282D34),
    surfacePressed = Color(0xFF1B1E23),
    surfaceInset = Color(0xFF1B1E22),
    shadowLight = Color(0xFF323740),
    shadowDark = Color(0xFF121418),
    bevelLight = Color(0x38FFFFFF),
    bevelDark = Color(0x700A0B0D),
    primaryAccent = Color(0xFFCFA75E),       // Warm luminous gold
    onPrimaryAccent = Color(0xFF1E1A12),
    primaryAccentSoft = Color(0x2ECFA75E),
    secondaryAccent = Color(0xFF7CA0B2),
    textPrimary = Color(0xFFECE7DF),
    textSecondary = Color(0xFFAFA99F),
    textTertiary = Color(0xFF7D7870),
    borderSubtle = Color(0x22FFFFFF),
    divider = Color(0x26FFFFFF),
    success = Color(0xFF74A882),
    warning = Color(0xFFD99E4E),
    error = Color(0xFFDC736D),
    errorSoft = Color(0x28DC736D),
    highlightAmber = Color(0x42D6AC52),
    highlightSage = Color(0x426EA07B),
    highlightSky = Color(0x426797B5),
    highlightRose = Color(0x42C27A82),
    highlightLavender = Color(0x429182BA),
    scrim = Color(0x99000000)
)

val AmoledOriaColors = OriaColorTokens(
    mode = OriaThemeMode.AMOLED,
    background = Color(0xFF000000),
    surface = Color(0xFF0A0A0C),
    surfaceElevated = Color(0xFF111215),
    surfacePressed = Color(0xFF050506),
    surfaceInset = Color(0xFF040405),
    shadowLight = Color(0xFF23252B),
    shadowDark = Color(0xFF000000),
    bevelLight = Color(0x2CFFFFFF),
    bevelDark = Color(0xAA000000),
    primaryAccent = Color(0xFFD6B069),
    onPrimaryAccent = Color(0xFF14110B),
    primaryAccentSoft = Color(0x2CD6B069),
    secondaryAccent = Color(0xFF83A8BA),
    textPrimary = Color(0xFFF1ECE4),
    textSecondary = Color(0xFFA8A29A),
    textTertiary = Color(0xFF6F6B64),
    borderSubtle = Color(0x22FFFFFF),
    divider = Color(0x1EFFFFFF),
    success = Color(0xFF78AF87),
    warning = Color(0xFFDDA558),
    error = Color(0xFFE07C76),
    errorSoft = Color(0x28E07C76),
    highlightAmber = Color(0x3CD9B15B),
    highlightSage = Color(0x3C73A882),
    highlightSky = Color(0x3C6B9DBD),
    highlightRose = Color(0x3CC88088),
    highlightLavender = Color(0x3C9889C2),
    scrim = Color(0xBB000000)
)

@Immutable
data class OriaRadiusTokens(
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 30.dp,
    val pill: Dp = 999.dp
)

@Immutable
data class OriaSpacingTokens(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val section: Dp = 26.dp,
    val screenHorizontal: Dp = 20.dp
)

@Immutable
data class OriaShadowTokens(
    val none: Dp = 0.dp,
    val subtle: Dp = 3.dp,
    val soft: Dp = 6.dp,
    val raised: Dp = 9.dp,
    val floating: Dp = 12.dp,
    val insetDepth: Dp = 4.dp
)

@Immutable
data class OriaIconSizeTokens(
    val xs: Dp = 16.dp,
    val sm: Dp = 20.dp,
    val md: Dp = 24.dp,
    val lg: Dp = 28.dp,
    val xl: Dp = 36.dp
)

@Immutable
data class OriaAnimationTokens(
    val fastMs: Int = 130,
    val normalMs: Int = 240,
    val slowMs: Int = 380,
    val springDamping: Float = 0.78f,
    val springStiffness: Float = 420f
)

@Immutable
data class OriaDimensionTokens(
    val minTouchTarget: Dp = 48.dp,
    val buttonHeight: Dp = 52.dp,
    val compactButtonHeight: Dp = 48.dp,
    val iconButtonSize: Dp = 48.dp,
    val inputHeight: Dp = 54.dp,
    val bottomNavHeight: Dp = 74.dp,
    val railWidth: Dp = 92.dp,
    val maxContentWidth: Dp = 700.dp
)

@Immutable
data class OriaDesignTokens(
    val colors: OriaColorTokens = LightOriaColors,
    val radius: OriaRadiusTokens = OriaRadiusTokens(),
    val spacing: OriaSpacingTokens = OriaSpacingTokens(),
    val shadows: OriaShadowTokens = OriaShadowTokens(),
    val iconSizes: OriaIconSizeTokens = OriaIconSizeTokens(),
    val animation: OriaAnimationTokens = OriaAnimationTokens(),
    val dimensions: OriaDimensionTokens = OriaDimensionTokens()
)

enum class OriaElevation {
    NONE,
    SUBTLE,
    SOFT,
    RAISED,
    FLOATING
}

enum class HighlightSwatch(val key: String, val label: String) {
    AMBER("amber", "Gold"),
    SAGE("sage", "Sage"),
    SKY("sky", "Mist"),
    ROSE("rose", "Clay"),
    LAVENDER("lavender", "Iris")
}

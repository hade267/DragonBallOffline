package com.dragonball.offline.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val DragonOrange = Color(0xFFFF7A18)
val DragonAmber = Color(0xFFFFB703)
val DragonGold = Color(0xFFFFD166)
val KiCyan = Color(0xFF2EC4B6)
val NamekEmerald = Color(0xFF34D399)
val BossCrimson = Color(0xFFEF4444)
val ScouterBlue = Color(0xFF60A5FA)
val SuperViolet = Color(0xFFA78BFA)

val MidnightBg = Color(0xFF0B0F1A)
val MidnightSurface = Color(0xFF121829)
val MidnightSurfaceHigh = Color(0xFF1A2238)
val MidnightSurfaceHighest = Color(0xFF232E4A)
val MidnightBorder = Color(0xFF2A3656)

val TextPrimary = Color(0xFFF3F6FC)
val TextSecondary = Color(0xFFA4B0C8)

private val DragonBallColorScheme = darkColorScheme(
    primary = DragonOrange,
    onPrimary = Color(0xFF1B0A00),
    primaryContainer = Color(0xFF4A2000),
    onPrimaryContainer = Color(0xFFFFD7B5),
    secondary = DragonAmber,
    onSecondary = Color(0xFF261900),
    secondaryContainer = Color(0xFF3E2C00),
    onSecondaryContainer = Color(0xFFFFE6A3),
    tertiary = KiCyan,
    onTertiary = Color(0xFF00211E),
    tertiaryContainer = Color(0xFF063B36),
    onTertiaryContainer = Color(0xFF9DF0E6),
    error = BossCrimson,
    onError = Color(0xFF2A0505),
    errorContainer = Color(0xFF4D1111),
    onErrorContainer = Color(0xFFFFB4AB),
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Color(0xFF080C15),
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = Color(0xFF161D31),
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = MidnightSurfaceHighest,
    outline = MidnightBorder,
    outlineVariant = Color(0xFF1E2842),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp
    )
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun DragonBallOfflineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DragonBallColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

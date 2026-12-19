package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GirirajLightColorScheme = lightColorScheme(
    primary = EmeraldGreen,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldGreenDark,
    secondary = ChampagneGold,
    onSecondary = DeepCharcoal,
    secondaryContainer = ChampagneContainer,
    onSecondaryContainer = DeepCharcoal,
    tertiary = Terracotta,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = DeepCharcoal,
    background = WarmIvory,
    onBackground = DeepCharcoal,
    surface = PureWarmWhite,
    onSurface = DeepCharcoal,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = CharcoalMuted,
    outline = SubtleOutline,
    outlineVariant = DividerHairline,
    error = Terracotta,
    onError = Color.White,
    errorContainer = TerracottaContainer,
    onErrorContainer = DeepCharcoal
)

private val GirirajDarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = EmeraldGreenDark,
    primaryContainer = EmeraldGreen,
    onPrimaryContainer = Color.White,
    secondary = DarkGoldSecondary,
    onSecondary = DeepCharcoal,
    secondaryContainer = Color(0xFF3E3520),
    onSecondaryContainer = ChampagneGold,
    tertiary = Terracotta,
    onTertiary = Color.White,
    background = DarkSurfaceBase,
    onBackground = DarkTextPrimary,
    surface = DarkSurfaceCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF263B35),
    error = Terracotta,
    onError = Color.White
)

val GirirajShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GirirajTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GirirajDarkColorScheme else GirirajLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = GirirajShapes,
        content = content
    )
}

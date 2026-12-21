package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SouqLiveColorScheme = darkColorScheme(
    primary = CoralPrimary,
    onPrimary = TextPrimary,
    primaryContainer = ObsidianCardHigh,
    onPrimaryContainer = CoralSoft,
    secondary = GoldAccent,
    onSecondary = ObsidianBg,
    secondaryContainer = ObsidianCard,
    onSecondaryContainer = GoldAccent,
    tertiary = EmeraldVerified,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianStroke,
    error = DangerRed,
    onError = TextPrimary,
)

private val SouqLiveShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun SouqLiveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SouqLiveColorScheme,
        typography = SouqLiveTypography,
        shapes = SouqLiveShapes,
        content = content,
    )
}

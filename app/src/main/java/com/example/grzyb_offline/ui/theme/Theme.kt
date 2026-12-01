package com.example.grzyb_offline.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Grzyb.Primary,
    onPrimary = Color.White,
    secondaryContainer = Grzyb.NavIndicator,
    onSecondaryContainer = Grzyb.Primary,
    background = Grzyb.Background,
    onBackground = Grzyb.Primary,
    surface = Grzyb.Card,
    onSurface = Grzyb.Primary,
    surfaceVariant = Grzyb.InfoBox,
    onSurfaceVariant = Grzyb.TextMuted,
    outline = Grzyb.Border,
    error = Grzyb.DangerText,
)

/** Projekt w Figmie ma tylko jasny wariant, więc aplikacja zawsze używa jasnych kolorów. */
@Composable
fun GrzybyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = AppTypography, content = content)
}

package com.example.jatrenammapride.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FestivalColorScheme = lightColorScheme(
    primary = FestivalRed,
    onPrimary = FestivalWhite,
    primaryContainer = FestivalRedLight,
    secondary = FestivalYellow,
    onSecondary = FestivalBlack,
    secondaryContainer = FestivalYellowLight,
    background = FestivalWhite,
    surface = FestivalWhite,
    onBackground = FestivalBlack,
    onSurface = FestivalBlack,
    error = FestivalOrange
)

@Composable
fun JatreNammaPrideTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FestivalColorScheme,
        typography = Typography,
        content = content
    )
}
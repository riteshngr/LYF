package com.lifequest.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = LifeQuestColors.BluePrimary,
    onPrimary = LifeQuestColors.TextPrimary,
    primaryContainer = LifeQuestColors.BlueSurface,
    onPrimaryContainer = LifeQuestColors.BlueLight,
    secondary = LifeQuestColors.InfoCyan,
    onSecondary = LifeQuestColors.BgCharcoal,
    secondaryContainer = LifeQuestColors.CardSurfaceAlt,
    onSecondaryContainer = LifeQuestColors.InfoCyan,
    tertiary = LifeQuestColors.GoldPrimary,
    onTertiary = LifeQuestColors.BgCharcoal,
    background = LifeQuestColors.BgCharcoal,
    onBackground = LifeQuestColors.TextPrimary,
    surface = LifeQuestColors.CardSurface,
    onSurface = LifeQuestColors.TextPrimary,
    surfaceVariant = LifeQuestColors.CardSurfaceAlt,
    onSurfaceVariant = LifeQuestColors.TextSecondary,
    outline = LifeQuestColors.CardBorder,
    error = LifeQuestColors.DangerRed,
    onError = LifeQuestColors.TextPrimary
)

@Composable
fun LifeQuestTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = LifeQuestTypography,
        content = content
    )
}

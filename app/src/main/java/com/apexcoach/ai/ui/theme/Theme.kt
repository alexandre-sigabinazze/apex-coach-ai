package com.apexcoach.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ApexDarkGamingScheme = darkColorScheme(
    primary = VibrantPurple,
    onPrimary = PureWhite,
    primaryContainer = SoftPurple,
    onPrimaryContainer = ManaPurpleGlow,

    secondary = EnergeticOrange,
    onSecondary = PureWhite,
    secondaryContainer = SoftOrange,
    onSecondaryContainer = RankGoldOrange,

    tertiary = RankGoldOrange,
    onTertiary = SystemObsidian,
    tertiaryContainer = SystemPanelElevated,
    onTertiaryContainer = PureWhite,

    background = SystemObsidian,
    onBackground = PureWhite,
    surface = SystemSurface,
    onSurface = PureWhite,
    surfaceVariant = SystemPanelGray,
    onSurfaceVariant = SystemTextGray,
    outline = SystemPanelBorder,
    outlineVariant = SystemPanelElevated
)

@Composable
fun ApexCoachTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ApexDarkGamingScheme,
        typography = ApexTypography,
        content = content
    )
}

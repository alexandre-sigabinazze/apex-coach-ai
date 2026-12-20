package com.apexcoach.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ApexLightColorScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = PureWhite,
    primaryContainer = SoftPurple,
    onPrimaryContainer = DeepPurple,

    secondary = EnergeticOrange,
    onSecondary = PureWhite,
    secondaryContainer = SoftOrange,
    onSecondaryContainer = DeepOrange,

    tertiary = DarkGray,
    onTertiary = PureWhite,
    tertiaryContainer = SurfaceGray,
    onTertiaryContainer = CharcoalGray,

    background = PureWhite,
    onBackground = CharcoalGray,
    surface = PureWhite,
    onSurface = CharcoalGray,
    surfaceVariant = SurfaceGray,
    onSurfaceVariant = MediumGray,
    outline = BorderGray,
    outlineVariant = SurfaceGray
)

@Composable
fun ApexCoachTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ApexLightColorScheme,
        typography = ApexTypography,
        content = content
    )
}

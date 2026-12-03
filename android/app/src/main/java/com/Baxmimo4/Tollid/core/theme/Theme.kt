package com.Baxmimo4.Tollid.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val WinterColorScheme = lightColorScheme(
    primary = AccentPink,
    onPrimary = SurfaceWhite,
    primaryContainer = SnowBgMid,
    onPrimaryContainer = TextPrimary,
    secondary = AccentFrost,
    onSecondary = SurfaceWhite,
    secondaryContainer = FrostBgTop,
    onSecondaryContainer = TextPrimary,
    tertiary = TokenPlum,
    onTertiary = SurfaceWhite,
    tertiaryContainer = ResultBgDeep,
    onTertiaryContainer = TextPrimary,
    background = SnowBgTop,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceAlt,
    onSurfaceVariant = TextSecondary,
    outline = AccentPink,
    outlineVariant = PegPlain,
    error = AccentRed,
    onError = SurfaceWhite
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WinterColorScheme,
        typography = AppTypography,
        content = content
    )
}

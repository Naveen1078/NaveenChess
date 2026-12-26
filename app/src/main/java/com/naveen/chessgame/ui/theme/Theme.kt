package com.naveen.chessgame.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NaveenChessDarkScheme = darkColorScheme(
    primary = AccentGold,
    onPrimary = BackgroundDark,
    secondary = BoardDarkSquare,
    onSecondary = TextPrimary,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = CheckRed,
    onError = TextPrimary,
    errorContainer = CheckRedContainer,
    outline = BorderSubtle
)

@Composable
fun NaveenChessTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NaveenChessDarkScheme,
        typography = NaveenChessTypography,
        content = content
    )
}

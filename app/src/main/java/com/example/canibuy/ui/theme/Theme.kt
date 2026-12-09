package com.example.canibuy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CanIBuyColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = CardWhite,
    primaryContainer = GreenSoftBg,
    onPrimaryContainer = EmeraldDark,
    secondary = LimeAccent,
    onSecondary = TextPrimary,
    secondaryContainer = SurfaceStone,
    onSecondaryContainer = TextPrimary,
    background = BackgroundAlabaster,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceStone,
    onSurfaceVariant = TextSecondary,
    outline = DividerLight,
    error = RedExpense,
    onError = CardWhite,
    errorContainer = RedSoftBg,
    onErrorContainer = RedExpense
)

@Composable
fun CanIBuyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CanIBuyColorScheme,
        typography = CanIBuyTypography,
        content = content
    )
}

package com.example.canibuy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CanIBuyColorScheme = lightColorScheme(
    primary = BluePrimary,
    secondary = BlueDark,
    background = BackgroundLight,
    surface = CardWhite,
    onPrimary = CardWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun CanIBuyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CanIBuyColorScheme,
        typography = CanIBuyTypography,
        content = content
    )
}

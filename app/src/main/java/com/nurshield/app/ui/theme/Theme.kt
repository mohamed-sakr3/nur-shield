package com.nurshield.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NurColorScheme = darkColorScheme(
    background = BgDeep,
    surface = BgPanel,
    surfaceVariant = BgPanel2,
    primary = Gold,
    secondary = GoldSoft,
    tertiary = Green,
    onBackground = TextLight,
    onSurface = TextLight,
    onPrimary = Color(0xFF0B1D1A),
    outline = LineColor
)

@Composable
fun NurShieldTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NurColorScheme,
        typography = NurTypography,
        content = content
    )
}

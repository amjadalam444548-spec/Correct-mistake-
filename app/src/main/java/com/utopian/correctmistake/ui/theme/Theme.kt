package com.utopian.correctmistake.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkGreenPrimary = Color(0xFF14532D)
val GreenAccent = Color(0xFF16A34A)
val SoftGreenSurface = Color(0xFFF0FDF4)
val SlateBackground = Color(0xFFF8FAFC)
val SlateText = Color(0xFF0F172A)
val MutedText = Color(0xFF475569)
val BorderColor = Color(0xFFE2E8F0)
val ErrorRed = Color(0xFFDC2626)
val WarningAmber = Color(0xFFD97706)

private val LightColors = lightColorScheme(
    primary = DarkGreenPrimary,
    onPrimary = Color.White,
    secondary = GreenAccent,
    onSecondary = Color.White,
    primaryContainer = SoftGreenSurface,
    onPrimaryContainer = DarkGreenPrimary,
    surface = Color.White,
    background = SlateBackground,
    onSurface = SlateText,
    onBackground = SlateText,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}

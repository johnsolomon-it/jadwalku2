package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JadwalKuDarkColorScheme = darkColorScheme(
    primary = AccentAmber,
    onPrimary = TextOnAccent,
    primaryContainer = AccentAmberSoft,
    onPrimaryContainer = AccentAmberLight,
    secondary = TextZinc300,
    onSecondary = TextOnAccent,
    secondaryContainer = AndroidCard,
    onSecondaryContainer = TextPrimary,
    background = AndroidBg,
    onBackground = TextPrimary,
    surface = AndroidSurface,
    onSurface = TextPrimary,
    surfaceVariant = AndroidCard,
    onSurfaceVariant = TextZinc400,
    outline = AndroidBorder,
    outlineVariant = AndroidBorder,
    error = DangerRed,
    onError = TextOnAccent
)

private val JadwalKuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun JadwalKuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JadwalKuDarkColorScheme,
        typography = Typography,
        shapes = JadwalKuShapes,
        content = content
    )
}

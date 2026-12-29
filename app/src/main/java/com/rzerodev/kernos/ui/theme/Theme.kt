package com.rzerodev.kernos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Colori fissi: l'intestazione resta scura in entrambi i temi
val Inchiostro = Color(0xFF0C3440)
val Azzurro = Color(0xFF5CC8EE)
val Verde = Color(0xFF6FCB8E)
val Corallo = Color(0xFFF08A7A)

private val Chiaro = lightColorScheme(
    primary = Inchiostro,
    onPrimary = Color.White,
    primaryContainer = Azzurro,
    onPrimaryContainer = Inchiostro,
    secondaryContainer = Color(0xFFCFEAF3),
    onSecondaryContainer = Inchiostro,
    background = Color.White,
    onBackground = Color(0xFF13262C),
    surface = Color.White,
    onSurface = Color(0xFF13262C),
    onSurfaceVariant = Color(0xFF5A7078),
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFEFF5F7),
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFEFF5F7),
    outlineVariant = Color(0xFFDCE7EA)
)

private val Scuro = darkColorScheme(
    primary = Azzurro,
    onPrimary = Inchiostro,
    primaryContainer = Azzurro,
    onPrimaryContainer = Inchiostro,
    secondaryContainer = Color(0xFF1C4654),
    onSecondaryContainer = Color(0xFFD5F1FB),
    background = Color(0xFF0F1213),
    onBackground = Color(0xFFE8EEF0),
    surface = Color(0xFF0F1213),
    onSurface = Color(0xFFE8EEF0),
    onSurfaceVariant = Color(0xFF9AA8AD),
    surfaceContainerLow = Color(0xFF1A1F21),
    surfaceContainer = Color(0xFF1A1F21),
    surfaceContainerHigh = Color(0xFF22282B),
    surfaceContainerHighest = Color(0xFF1A1F21),
    outlineVariant = Color(0xFF2A3134)
)

@Composable
fun KernosTheme(scuro: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (scuro) Scuro else Chiaro,
        typography = Typography,
        shapes = Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(28.dp)
        ),
        content = content
    )
}
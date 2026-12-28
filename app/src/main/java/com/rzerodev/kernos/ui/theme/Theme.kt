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
    background = Color(0xFF07171D),
    onBackground = Color(0xFFE3EFF2),
    surface = Color(0xFF07171D),
    onSurface = Color(0xFFE3EFF2),
    onSurfaceVariant = Color(0xFF93ADB5),
    surfaceContainerLow = Color(0xFF0E252D),
    surfaceContainer = Color(0xFF0E252D),
    surfaceContainerHigh = Color(0xFF12303A),
    surfaceContainerHighest = Color(0xFF173945),
    outlineVariant = Color(0xFF1D3A44)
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
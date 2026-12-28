package com.rzerodev.kernos.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.rzerodev.kernos.R

@OptIn(ExperimentalTextApi::class)
private fun peso(peso: FontWeight) = Font(
    R.font.bricolage,
    weight = peso,
    variationSettings = FontVariation.Settings(FontVariation.weight(peso.weight))
)

private val Bricolage = FontFamily(
    peso(FontWeight.Normal),
    peso(FontWeight.Medium),
    peso(FontWeight.SemiBold),
    peso(FontWeight.Bold)
)

private val base = Typography()

private fun TextStyle.kernos(peso: FontWeight? = null) =
    copy(fontFamily = Bricolage, fontWeight = peso ?: fontWeight)

val Typography = Typography(
    displayMedium = base.displayMedium.kernos(FontWeight.Bold),
    headlineLarge = base.headlineLarge.kernos(FontWeight.Bold),
    headlineMedium = base.headlineMedium.kernos(FontWeight.Bold),
    headlineSmall = base.headlineSmall.kernos(FontWeight.SemiBold),
    titleLarge = base.titleLarge.kernos(FontWeight.SemiBold),
    titleMedium = base.titleMedium.kernos(FontWeight.SemiBold),
    titleSmall = base.titleSmall.kernos(),
    bodyLarge = base.bodyLarge.kernos(),
    bodyMedium = base.bodyMedium.kernos(),
    bodySmall = base.bodySmall.kernos(),
    labelLarge = base.labelLarge.kernos(),
    labelMedium = base.labelMedium.kernos(),
    labelSmall = base.labelSmall.kernos()
)
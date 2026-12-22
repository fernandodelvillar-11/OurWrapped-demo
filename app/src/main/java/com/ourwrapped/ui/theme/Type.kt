@file:OptIn(ExperimentalTextApi::class)

package com.ourwrapped.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ourwrapped.R

// Ambas fuentes son "variables": un solo archivo contiene todos los grosores.
// Aquí elegimos qué grosores usamos y con qué ajustes.

/** Bricolage Grotesque: títulos y números. "opsz" ajusta el dibujo al tamaño (96 = tamaño grande). */
val Bricolage = FontFamily(
    Font(
        R.font.bricolage_grotesque,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
            FontVariation.Setting("opsz", 36f),
        ),
    ),
    Font(
        R.font.bricolage_grotesque,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
            FontVariation.Setting("opsz", 96f),
        ),
    ),
)

/** Inter: textos de lectura y etiquetas. */
val Inter = FontFamily(
    Font(R.font.inter, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.inter, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.inter, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
)

val Typography = Typography(
    // Títulos grandes (portada, nombres de capítulo)
    displayLarge = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 72.sp, lineHeight = 66.sp, letterSpacing = (-2).sp),
    displayMedium = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 56.sp, lineHeight = 54.sp, letterSpacing = (-1.5).sp),
    displaySmall = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 44.sp, lineHeight = 44.sp, letterSpacing = (-1).sp),
    // Frases destacadas ("Este año tuvimos…")
    headlineLarge = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Medium, fontSize = 28.sp, lineHeight = 32.sp),
    // Botones y títulos de tarjetas
    titleLarge = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, lineHeight = 26.sp),
    // Lectura
    bodyLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    // Etiquetas (se escriben en MAYÚSCULAS)
    labelLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.5.sp),
    labelMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 1.sp),
)

/**
 * Número gigante de las estadísticas. Fuera de Material porque ningún estilo estándar es tan grande.
 * Interlineado y espaciado en "em" (proporcionales al tamaño): si el texto se reduce para caber,
 * se reducen con él y no quedan huecos raros.
 */
val HeroNumber = TextStyle(
    fontFamily = Bricolage,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 160.sp,
    lineHeight = 0.9.em,
    letterSpacing = (-0.04).em,
)

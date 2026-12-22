package com.ourwrapped.ui.story.chapters

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ourwrapped.R
import com.ourwrapped.ui.components.RiseIn
import com.ourwrapped.ui.theme.SlidePalette

/** Retraso entre palabra y palabra en la animación de entrada. */
private const val WORD_DELAY_MS = 70

/**
 * Capítulo 2: Introducción. Una frase grande por pantalla, que aparece palabra a palabra.
 * Las palabras con números (p. ej. "2026") se resaltan con el color de acento.
 */
@Composable
fun IntroSlide(text: String, palette: SlidePalette, showTapHint: Boolean) {
    val words = remember(text) { text.split(" ").filter { it.isNotBlank() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        // FlowRow coloca las palabras en fila y salta de línea cuando no caben (como un texto normal).
        FlowRow(
            modifier = Modifier.align(Alignment.CenterStart),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            words.forEachIndexed { i, word ->
                RiseIn(delayMillis = 200 + i * WORD_DELAY_MS, distance = 16.dp) {
                    Text(
                        word,
                        style = MaterialTheme.typography.displaySmall,
                        color = if (word.any { it.isDigit() }) palette.accent else palette.content,
                    )
                }
            }
        }

        if (showTapHint) {
            // Aparece cuando ya terminó la frase.
            RiseIn(
                modifier = Modifier.align(Alignment.BottomCenter),
                delayMillis = 400 + words.size * WORD_DELAY_MS,
                distance = 8.dp,
            ) {
                TapHint(palette)
            }
        }
    }
}

/** "Toca para continuar", latiendo suavemente para llamar la atención sin molestar. */
@Composable
private fun TapHint(palette: SlidePalette) {
    val pulse = rememberInfiniteTransition(label = "pulso")
    val alpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "alfa",
    )
    Text(
        stringResource(R.string.story_tap_hint).uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = palette.content,
        modifier = Modifier.graphicsLayer { this.alpha = alpha },
    )
}

package com.ourwrapped.ui.story.chapters

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ourwrapped.data.model.Stat
import com.ourwrapped.ui.components.AssetImage
import com.ourwrapped.ui.components.RiseIn
import com.ourwrapped.ui.theme.Claro
import com.ourwrapped.ui.theme.HeroNumber
import com.ourwrapped.ui.theme.Noche
import com.ourwrapped.ui.theme.SlidePalette
import kotlin.math.roundToInt

/** Espacio superior reservado para la barra de progreso y el nombre del capítulo. */
private val HEADER_SPACE = 64.dp

/** El conteo del número empieza tras este retraso y dura COUNT_DURATION_MS. */
private const val COUNT_DELAY_MS = 300
private const val COUNT_DURATION_MS = 1200

/**
 * Capítulo 4: una estadística = una pantalla, al estilo Wrapped.
 * "Este año tuvimos" → [número gigante] → "CITAS" → comentario → foto opcional.
 */
@Composable
fun StatSlide(stat: Stat, palette: SlidePalette) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 24.dp, end = 24.dp, top = HEADER_SPACE, bottom = 32.dp),
    ) {
        Spacer(Modifier.weight(1f))

        RiseIn(delayMillis = 100) {
            Text(stat.lead, style = MaterialTheme.typography.headlineMedium, color = palette.content)
        }
        StatValue(stat.value, palette.content)
        RiseIn(delayMillis = 500) {
            Text(stat.label.uppercase(), style = MaterialTheme.typography.displaySmall, color = palette.content)
        }

        stat.comment?.let { comment ->
            Spacer(Modifier.height(28.dp))
            RiseIn(delayMillis = COUNT_DELAY_MS + COUNT_DURATION_MS - 200) {
                Text(
                    comment,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Claro,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Noche)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                )
            }
        }

        if (stat.photo != null) {
            // Con foto: la foto ocupa el espacio de abajo, en una tarjeta inclinada.
            RiseIn(modifier = Modifier.weight(1.2f).fillMaxWidth(), delayMillis = 700, distance = 48.dp) {
                AssetImage(
                    path = stat.photo,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 28.dp, start = 8.dp, end = 8.dp)
                        .graphicsLayer { rotationZ = -3f }
                        .clip(RoundedCornerShape(20.dp)),
                )
            }
        } else {
            // Sin foto: el bloque de texto queda centrado verticalmente.
            Spacer(Modifier.weight(1f))
        }
    }
}

/**
 * El dato en grande.
 * - Si es un número entero ("12"), cuenta desde 0 hasta el valor.
 * - Si es texto ("Valparaíso", "[N]"), se muestra tal cual.
 * En ambos casos el tamaño se reduce automáticamente si no cabe (autoSize).
 */
@Composable
private fun StatValue(value: String, color: Color) {
    val target = value.trim().toIntOrNull()
    val shown = if (target != null && target > 0) {
        val progress = remember(value) { Animatable(0f) }
        LaunchedEffect(value) {
            progress.animateTo(1f, tween(COUNT_DURATION_MS, delayMillis = COUNT_DELAY_MS, easing = EaseOutCubic))
        }
        (target * progress.value).roundToInt().toString()
    } else {
        value
    }

    RiseIn(delayMillis = 250, distance = 24.dp) {
        BasicText(
            text = shown,
            style = HeroNumber.copy(color = color),
            maxLines = 2,
            autoSize = TextAutoSize.StepBased(minFontSize = 40.sp, maxFontSize = HeroNumber.fontSize, stepSize = 4.sp),
        )
    }
}

package com.ourwrapped.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Barra segmentada: un segmento por capítulo.
 * Los capítulos anteriores se ven llenos, el actual se llena según el avance
 * dentro de él, y los siguientes se ven vacíos.
 *
 * @param segmentCount número de segmentos (capítulos).
 * @param currentSegment índice del capítulo actual (0 = primero).
 * @param currentFraction cuánto del capítulo actual se ha recorrido (0f a 1f).
 */
@Composable
fun StoryProgressBar(
    segmentCount: Int,
    currentSegment: Int,
    currentFraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(segmentCount) { segment ->
            val target = when {
                segment < currentSegment -> 1f
                segment == currentSegment -> currentFraction
                else -> 0f
            }
            val fraction by animateFloatAsState(target, tween(400), label = "progreso")
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color.copy(alpha = 0.25f)),
            ) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).background(color))
            }
        }
    }
}

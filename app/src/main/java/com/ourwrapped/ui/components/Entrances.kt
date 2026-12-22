package com.ourwrapped.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/*
 * Animaciones de ENTRADA reutilizables: envuelven cualquier contenido y lo hacen
 * aparecer al mostrarse la pantalla. Con `delayMillis` se escalonan los elementos
 * (primero el título, luego la frase, luego el botón…).
 *
 * Se anima dentro de graphicsLayer { }: así solo se "repinta" el elemento,
 * sin recalcular la pantalla en cada fotograma (más fluido).
 *
 * Si el teléfono tiene las animaciones desactivadas (Accesibilidad), Compose
 * las acorta automáticamente.
 */

/**
 * Aparece subiendo suavemente desde abajo.
 * @param durationMillis más alto = más lento y tranquilo (la carta usa una entrada lenta).
 */
@Composable
fun RiseIn(
    modifier: Modifier = Modifier,
    delayMillis: Int = 0,
    distance: Dp = 32.dp,
    durationMillis: Int = 700,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = durationMillis, delayMillis = delayMillis, easing = EaseOutCubic))
    }
    val distancePx = with(LocalDensity.current) { distance.toPx() }
    Box(
        modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * distancePx
        },
    ) { content() }
}

/** Aparece "rebotando" (crece con efecto resorte). Para elementos pequeños y llamativos. */
@Composable
fun PopIn(
    modifier: Modifier = Modifier,
    delayMillis: Int = 0,
    content: @Composable () -> Unit,
) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    Box(
        modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            alpha = scale.value.coerceIn(0f, 1f)
        },
    ) { content() }
}

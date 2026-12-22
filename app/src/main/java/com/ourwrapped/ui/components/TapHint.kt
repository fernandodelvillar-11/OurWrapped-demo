package com.ourwrapped.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import com.ourwrapped.R

/** "Toca para continuar", latiendo suavemente para llamar la atención sin molestar. */
@Composable
fun TapHint(color: Color, modifier: Modifier = Modifier) {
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
        color = color,
        modifier = modifier.graphicsLayer { this.alpha = alpha },
    )
}

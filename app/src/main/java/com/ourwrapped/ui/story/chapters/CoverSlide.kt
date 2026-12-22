package com.ourwrapped.ui.story.chapters

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ourwrapped.R
import com.ourwrapped.data.model.Cover
import com.ourwrapped.ui.components.AssetImage
import com.ourwrapped.ui.components.PopIn
import com.ourwrapped.ui.components.RiseIn
import com.ourwrapped.ui.components.StoryButton
import com.ourwrapped.ui.theme.SlidePalette

/**
 * Capítulo 1: Portada.
 * Foto a pantalla completa con zoom lento, oscurecida abajo para que el texto se lea,
 * y los elementos entrando escalonados.
 */
@Composable
fun CoverSlide(cover: Cover, onStart: () -> Unit) {
    val palette = SlidePalette.VINO

    // Efecto "Ken Burns": la foto empieza un poco ampliada y se aleja muy despacio.
    val zoom = remember { Animatable(1.15f) }
    LaunchedEffect(Unit) {
        zoom.animateTo(1f, tween(durationMillis = 9000, easing = LinearOutSlowInEasing))
    }

    Box(Modifier.fillMaxSize().background(palette.background)) {
        AssetImage(
            path = cover.photo,
            contentDescription = null, // decorativa: el texto ya dice lo importante
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom.value
                    scaleY = zoom.value
                },
        )

        // Oscurecido: un poco arriba (para la etiqueta), transparente en el centro, casi sólido abajo.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to palette.background.copy(alpha = 0.6f),
                        0.22f to Color.Transparent,
                        0.42f to Color.Transparent,
                        0.75f to palette.background.copy(alpha = 0.92f),
                        1f to palette.background,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RiseIn(delayMillis = 100, distance = 12.dp) {
                    Text(
                        stringResource(R.string.cover_kicker).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent,
                    )
                }
                PopIn(delayMillis = 900) { YearPill(cover.year, palette) }
            }

            Spacer(Modifier.weight(1f))

            RiseIn(delayMillis = 300) {
                Text(cover.title.uppercase(), style = MaterialTheme.typography.displayLarge, color = palette.content)
            }
            Spacer(Modifier.height(16.dp))
            RiseIn(delayMillis = 600) {
                Text(cover.tagline, style = MaterialTheme.typography.bodyLarge, color = palette.content)
            }
            Spacer(Modifier.height(32.dp))
            RiseIn(delayMillis = 1100) {
                StoryButton(
                    text = stringResource(R.string.story_start),
                    palette = palette,
                    onClick = onStart,
                    containerColor = palette.accent,
                    contentColor = palette.background,
                )
            }
        }
    }
}

/** La "píldora" rosa con el año. */
@Composable
private fun YearPill(year: Int, palette: SlidePalette) {
    Text(
        year.toString(),
        style = MaterialTheme.typography.titleLarge,
        color = palette.background,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(palette.accent)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    )
}

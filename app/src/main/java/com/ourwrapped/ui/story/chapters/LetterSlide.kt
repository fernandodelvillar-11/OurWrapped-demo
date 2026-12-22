package com.ourwrapped.ui.story.chapters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ourwrapped.R
import com.ourwrapped.data.model.Letter
import com.ourwrapped.ui.components.AssetImage
import com.ourwrapped.ui.components.RiseIn
import com.ourwrapped.ui.components.StoryButton
import com.ourwrapped.ui.components.TapHint
import com.ourwrapped.ui.theme.SlidePalette

/*
 * Capítulo 7: la carta final y el cierre.
 * Movimiento TRANQUILO (a diferencia del resto de la app): entradas lentas,
 * sin rebotes, con poca distancia de desplazamiento.
 */

/** Entrada lenta y corta: el texto "aparece" más que "llega". */
private const val CALM_DURATION_MS = 1400
private val CALM_DISTANCE = 12.dp

/**
 * La carta. La foto ocupa toda la pantalla al principio; al desplazar hacia arriba,
 * el texto sube sobre ella y la foto se desvanece. Cada párrafo aparece suavemente
 * cuando entra en pantalla (no antes), así no se pierde ninguna animación.
 */
@Composable
fun LetterSlide(letter: Letter) {
    val palette = SlidePalette.VINO
    val listState = rememberLazyListState()

    BoxWithConstraints(Modifier.fillMaxSize().background(palette.background)) {
        val photoHeightPx = constraints.maxHeight.toFloat()

        // Foto de fondo: se desvanece a medida que se desplaza la carta.
        AssetImage(
            path = letter.photo,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scrolled = if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset / (photoHeightPx * 0.6f)
                    } else {
                        1f
                    }
                    alpha = (1f - scrolled).coerceIn(0.15f, 1f)
                },
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to palette.background.copy(alpha = 0.5f),
                        0.3f to Color.Transparent,
                        0.6f to palette.background.copy(alpha = 0.85f),
                        1f to palette.background,
                    ),
                ),
        )

        // LazyColumn: lista desplazable que solo "construye" lo que está en pantalla.
        // Por eso cada párrafo anima su entrada justo cuando se llega a él.
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(start = 28.dp, end = 28.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Hueco inicial: deja ver la foto antes de que empiece el texto.
            item { Spacer(Modifier.height(maxHeight * 0.55f)) }

            itemsIndexed(letter.paragraphs) { i, paragraph ->
                RiseIn(
                    delayMillis = if (i == 0) 600 else 150,
                    distance = CALM_DISTANCE,
                    durationMillis = CALM_DURATION_MS,
                ) {
                    Text(
                        paragraph,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 29.sp),
                        color = palette.content,
                    )
                }
            }

            item {
                RiseIn(delayMillis = 400, distance = CALM_DISTANCE, durationMillis = CALM_DURATION_MS) {
                    Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                        TapHint(color = palette.content)
                    }
                }
            }
        }

        // Franja superior: el texto se desvanece al pasar bajo la barra de progreso, en vez de chocar con ella.
        Box(
            Modifier
                .fillMaxWidth()
                .height(TOP_FADE_HEIGHT)
                .background(Brush.verticalGradient(0f to palette.background, 0.6f to palette.background, 1f to Color.Transparent)),
        )
    }
}

/** Alto de la franja superior que cubre la zona de la barra de progreso. */
private val TOP_FADE_HEIGHT = 110.dp

/**
 * La última pantalla: la frase de cierre aparece despacio y, al final,
 * "¿Volvemos a empezar?" y el acceso a explorar los recuerdos.
 */
@Composable
fun ClosingSlide(closing: String, onRestart: () -> Unit, onOpenMenu: () -> Unit) {
    val palette = SlidePalette.VINO

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 28.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        RiseIn(delayMillis = 500, distance = CALM_DISTANCE, durationMillis = 2000) {
            Text(
                closing,
                style = MaterialTheme.typography.headlineLarge,
                color = palette.content,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.weight(1f))

        // Los botones llegan cuando la frase ya se leyó.
        RiseIn(delayMillis = 2800, distance = CALM_DISTANCE, durationMillis = CALM_DURATION_MS) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                StoryButton(
                    text = stringResource(R.string.story_restart),
                    palette = palette,
                    onClick = onRestart,
                    containerColor = palette.accent,
                    contentColor = palette.background,
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onOpenMenu) {
                    Text(
                        stringResource(R.string.story_explore),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.content,
                    )
                }
            }
        }
    }
}

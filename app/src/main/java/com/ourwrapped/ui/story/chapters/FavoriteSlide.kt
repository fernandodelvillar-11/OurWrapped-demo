package com.ourwrapped.ui.story.chapters

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ourwrapped.R
import com.ourwrapped.data.model.Favorite
import com.ourwrapped.ui.components.MediaCollage
import com.ourwrapped.ui.components.PopIn
import com.ourwrapped.ui.components.RiseIn
import com.ourwrapped.ui.theme.HeroNumber
import com.ourwrapped.ui.theme.SlidePalette

/** Espacio superior reservado para la barra de progreso y el nombre del capítulo. */
private val HEADER_SPACE = 64.dp

/**
 * Retraso extra para el #1: primero aparece la frase de suspenso
 * ("Y nuestro momento favorito del año es…") y después se revela el resto.
 */
private const val TOP_REVEAL_DELAY_MS = 1400

/**
 * Capítulo 5: un momento favorito (cuenta regresiva del #5 al #1).
 * Posición en grande, título, collage y el motivo por el que es especial.
 */
@Composable
fun FavoriteSlide(favorite: Favorite, palette: SlidePalette, onOpenMedia: (index: Int) -> Unit) {
    val isTop = favorite.rank == 1
    val extraDelay = if (isTop) TOP_REVEAL_DELAY_MS else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 24.dp, end = 24.dp, top = HEADER_SPACE, bottom = 32.dp),
    ) {
        if (isTop) {
            RiseIn(delayMillis = 200) {
                Text(
                    stringResource(R.string.favorite_top_teaser),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.content,
                )
            }
        }

        PopIn(delayMillis = 150 + extraDelay) {
            Text(
                "#${favorite.rank}",
                style = HeroNumber.copy(fontSize = 136.sp),
                color = palette.accent,
            )
        }
        RiseIn(delayMillis = 350 + extraDelay) {
            // El tamaño baja solo hasta que la frase completa quepa en 2 líneas (pantallas angostas o letra grande).
            BasicText(
                text = favorite.title,
                style = MaterialTheme.typography.displaySmall.copy(color = palette.content, lineHeight = 1.05.em),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = 38.sp, stepSize = 1.sp),
            )
        }

        if (favorite.media.isNotEmpty()) {
            RiseIn(modifier = Modifier.weight(1f).fillMaxWidth(), delayMillis = 500 + extraDelay, distance = 48.dp) {
                // Tocar una foto del collage la abre a pantalla completa.
                MediaCollage(
                    media = favorite.media,
                    backdropColor = palette.accent,
                    modifier = Modifier.fillMaxSize(),
                    onTileClick = onOpenMedia,
                )
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        Spacer(Modifier.height(8.dp))
        RiseIn(delayMillis = 700 + extraDelay) {
            Text(
                favorite.reason,
                // En el #1 (fondo cereza) el motivo va en letra grande y gruesa: se lee mejor sobre ese color.
                style = if (isTop) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                color = palette.content,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

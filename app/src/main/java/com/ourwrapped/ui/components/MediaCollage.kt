package com.ourwrapped.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.ourwrapped.data.model.MediaItem
import com.ourwrapped.ui.theme.Claro

/** Máximo de miniaturas visibles; el resto se indica con "+N". */
private const val MAX_TILES = 4
private val GAP = 6.dp
private val TILE_SHAPE = RoundedCornerShape(14.dp)

/**
 * Collage inclinado (estilo C) con hasta 4 fotos/videos, sobre una tarjeta de color.
 * La distribución cambia según cuántos elementos haya:
 *
 *   1: ┌────┐   2: ┌──┬──┐   3: ┌──┬──┐   4+: ┌──┬──┐
 *      │    │      │  │  │      │  ├──┤       ├──┼──┤
 *      └────┘      └──┴──┘      └──┴──┘       └──┴+N┘
 *
 * Ocupa todo el espacio que le den (fillMaxSize), así se adapta a cualquier pantalla.
 */
@Composable
fun MediaCollage(
    media: List<MediaItem>,
    backdropColor: Color,
    modifier: Modifier = Modifier,
    onTileClick: ((index: Int) -> Unit)? = null, // null = el collage no se puede tocar
) {
    if (media.isEmpty()) return
    val tiles = media.take(MAX_TILES)
    val hiddenCount = media.size - tiles.size

    Box(modifier.padding(16.dp)) {
        // Tarjeta de color detrás, girada hacia el otro lado.
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = 3f }
                .clip(RoundedCornerShape(20.dp))
                .background(backdropColor),
        )
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = -2.5f },
        ) {
            when (tiles.size) {
                1 -> Tile(tiles[0], 0, onTileClick, Modifier.fillMaxSize())
                2 -> Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(GAP)) {
                    Tile(tiles[0], 0, onTileClick, cell())
                    Tile(tiles[1], 1, onTileClick, cell())
                }
                3 -> Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(GAP)) {
                    Tile(tiles[0], 0, onTileClick, cell())
                    Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(GAP)) {
                        Tile(tiles[1], 1, onTileClick, cell())
                        Tile(tiles[2], 2, onTileClick, cell())
                    }
                }
                else -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(GAP)) {
                    Row(Modifier.weight(1f).fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(GAP)) {
                        Tile(tiles[0], 0, onTileClick, cell())
                        Tile(tiles[1], 1, onTileClick, cell())
                    }
                    Row(Modifier.weight(1f).fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(GAP)) {
                        Tile(tiles[2], 2, onTileClick, cell())
                        Tile(tiles[3], 3, onTileClick, cell(), hiddenCount = hiddenCount)
                    }
                }
            }
        }
    }
}

// Una celda que reparte el espacio a partes iguales con sus hermanas.
private fun RowScope.cell() = Modifier.weight(1f).fillMaxSize()
private fun ColumnScope.cell() = Modifier.weight(1f).fillMaxSize()

@Composable
private fun Tile(item: MediaItem, index: Int, onClick: ((Int) -> Unit)?, modifier: Modifier, hiddenCount: Int = 0) {
    val clickable = if (onClick != null) Modifier.clickable { onClick(index) } else Modifier
    Box(modifier.clip(TILE_SHAPE).then(clickable)) {
        MediaThumbnail(item, Modifier.fillMaxSize())
        if (hiddenCount > 0) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f))) {
                Text(
                    "+$hiddenCount",
                    style = MaterialTheme.typography.displaySmall,
                    color = Claro,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}

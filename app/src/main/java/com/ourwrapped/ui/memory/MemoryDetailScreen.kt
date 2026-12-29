package com.ourwrapped.ui.memory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ourwrapped.R
import com.ourwrapped.data.model.Memory
import com.ourwrapped.ui.components.MediaCountLabel
import com.ourwrapped.ui.components.MediaThumbnail
import com.ourwrapped.ui.components.RiseIn
import com.ourwrapped.ui.components.formatLongDate
import com.ourwrapped.ui.gallery.MediaViewer
import com.ourwrapped.ui.theme.SlidePalette

private val TILE_SHAPE = RoundedCornerShape(14.dp)

/**
 * Detalle de un recuerdo: todo el texto y TODAS sus fotos y videos.
 * Cuadrícula editorial: la primera foto grande a todo el ancho, el resto en 2 columnas.
 * Tocar una miniatura la abre en el visor a pantalla completa.
 */
@Composable
fun MemoryDetailScreen(memory: Memory?, onBack: () -> Unit) {
    val palette = SlidePalette.VINO
    // Índice abierto en el visor (null = visor cerrado). Saveable: sobrevive si la app se recrea.
    var viewerIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    Box(Modifier.fillMaxSize().background(palette.background)) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // "span = maxLineSpan": este elemento ocupa toda la fila (las 2 columnas).
            item(span = { GridItemSpan(maxLineSpan) }) {
                // El Box ocupa la fila; sin él, el botón se estira a todo el ancho y la flecha queda centrada.
                Box(Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                            tint = palette.content,
                        )
                    }
                }
            }

            if (memory == null) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(stringResource(R.string.memory_not_found), style = MaterialTheme.typography.headlineMedium, color = palette.content)
                }
                return@LazyVerticalGrid
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                MemoryHeader(memory, palette)
            }

            itemsIndexed(
                items = memory.media,
                span = { index, _ -> GridItemSpan(if (index == 0) maxLineSpan else 1) },
            ) { index, item ->
                RiseIn(delayMillis = 150 + index * 60, distance = 24.dp) {
                    MediaThumbnail(
                        item = item,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (index == 0) 4f / 5f else 1f)
                            .clip(TILE_SHAPE)
                            .clickable { viewerIndex = index },
                    )
                }
            }
        }

        // El visor se dibuja ENCIMA de todo cuando hay una foto seleccionada.
        val openIndex = viewerIndex
        if (memory != null && openIndex != null) {
            MediaViewer(media = memory.media, startIndex = openIndex, onClose = { viewerIndex = null })
        }
    }
}

@Composable
private fun MemoryHeader(memory: Memory, palette: SlidePalette) {
    RiseIn(distance = 16.dp) {
        Column(Modifier.padding(top = 8.dp, bottom = 16.dp)) {
            val dateAndPlace = listOfNotNull(formatLongDate(memory.date), memory.location).joinToString(" · ")
            Text(dateAndPlace.uppercase(), style = MaterialTheme.typography.labelMedium, color = palette.accent)
            Spacer(Modifier.height(8.dp))
            Text(memory.title, style = MaterialTheme.typography.displaySmall, color = palette.content)
            Spacer(Modifier.height(16.dp))
            // Aquí la descripción va COMPLETA (en la historia se corta a 3 líneas).
            Text(memory.description, style = MaterialTheme.typography.bodyLarge, color = palette.content)
            Spacer(Modifier.height(16.dp))
            MediaCountLabel(memory.media, palette.content)
        }
    }
}

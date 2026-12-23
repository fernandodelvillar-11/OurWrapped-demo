package com.ourwrapped.ui.gallery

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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ourwrapped.R
import com.ourwrapped.data.model.MediaItem
import com.ourwrapped.data.model.StoryContent
import com.ourwrapped.ui.components.MediaCountLabel
import com.ourwrapped.ui.components.MediaThumbnail
import com.ourwrapped.ui.components.formatLongDate
import com.ourwrapped.ui.theme.SlidePalette

private val TILE_SHAPE = RoundedCornerShape(6.dp)

/**
 * Un bloque del archivo: un recuerdo, un favorito o las fotos sueltas de "archive".
 * [offset] es la posición de su primera foto dentro de la lista completa, para que el visor
 * pueda recorrer TODO el archivo deslizando, no solo el bloque tocado.
 */
private data class ArchiveSection(
    val kind: Kind,
    val title: String?,
    val date: String? = null,
    val rank: Int? = null,
    val memoryId: String? = null,
    val media: List<MediaItem>,
    val offset: Int,
) {
    enum class Kind { MEMORY, FAVORITE, EXTRA }
}

/** Recuerdos (por fecha), luego favoritos (#1 primero), luego las fotos sueltas. Los bloques vacíos se omiten. */
private fun buildSections(content: StoryContent): List<ArchiveSection> {
    val sections = mutableListOf<ArchiveSection>()
    var offset = 0
    fun add(section: (Int) -> ArchiveSection) {
        val s = section(offset)
        if (s.media.isNotEmpty()) {
            sections += s
            offset += s.media.size
        }
    }
    content.memories.sortedBy { it.date }.forEach { m ->
        add { ArchiveSection(ArchiveSection.Kind.MEMORY, m.title, date = m.date, memoryId = m.id, media = m.media, offset = it) }
    }
    content.favorites.sortedBy { it.rank }.forEach { f ->
        add { ArchiveSection(ArchiveSection.Kind.FAVORITE, f.title, rank = f.rank, media = f.media, offset = it) }
    }
    add { ArchiveSection(ArchiveSection.Kind.EXTRA, title = null, media = content.archive, offset = it) }
    return sections
}

/**
 * Archivo: TODAS las fotos y videos, agrupados por recuerdo, en una cuadrícula de 3 columnas.
 * Tocar una miniatura abre el visor; desde ahí se puede deslizar por todo el archivo.
 * Tocar el título de un recuerdo abre su detalle.
 */
@Composable
fun ArchiveScreen(content: StoryContent, onBack: () -> Unit, onOpenMemory: (String) -> Unit) {
    val palette = SlidePalette.NOCHE
    val sections = remember(content) { buildSections(content) }
    val allMedia = remember(sections) { sections.flatMap { it.media } }
    var viewerIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    Box(Modifier.fillMaxSize().background(palette.background)) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                            tint = palette.content,
                        )
                    }
                    Text(
                        stringResource(R.string.archive_title).uppercase(),
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.content,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    MediaCountLabel(allMedia, palette.accent)
                    Spacer(Modifier.height(12.dp))
                }
            }

            sections.forEach { section ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeader(section, palette, onOpenMemory)
                }
                itemsIndexed(section.media) { i, item ->
                    MediaThumbnail(
                        item = item,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(TILE_SHAPE)
                            .clickable { viewerIndex = section.offset + i },
                    )
                }
            }
        }

        val openIndex = viewerIndex
        if (openIndex != null && allMedia.isNotEmpty()) {
            MediaViewer(media = allMedia, startIndex = openIndex, onClose = { viewerIndex = null })
        }
    }
}

@Composable
private fun SectionHeader(section: ArchiveSection, palette: SlidePalette, onOpenMemory: (String) -> Unit) {
    val kicker = when (section.kind) {
        ArchiveSection.Kind.MEMORY -> section.date?.let { formatLongDate(it) }.orEmpty()
        ArchiveSection.Kind.FAVORITE -> stringResource(R.string.archive_favorite_kicker, section.rank ?: 0)
        ArchiveSection.Kind.EXTRA -> stringResource(R.string.archive_more_kicker)
    }
    val title = section.title ?: stringResource(R.string.archive_more_title)
    val memoryId = section.memoryId

    Column(
        Modifier
            .fillMaxWidth()
            .then(if (memoryId != null) Modifier.clickable { onOpenMemory(memoryId) } else Modifier)
            .padding(top = 24.dp, bottom = 10.dp),
    ) {
        Text(kicker.uppercase(), style = MaterialTheme.typography.labelMedium, color = palette.accent)
        Spacer(Modifier.height(4.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = palette.content)
    }
}

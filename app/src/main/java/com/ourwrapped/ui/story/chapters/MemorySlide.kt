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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ourwrapped.R
import com.ourwrapped.data.model.MediaItem
import com.ourwrapped.data.model.Memory
import com.ourwrapped.ui.components.MediaCollage
import com.ourwrapped.ui.components.RiseIn
import com.ourwrapped.ui.components.StoryButton
import com.ourwrapped.ui.components.formatLongDate
import com.ourwrapped.ui.theme.SlidePalette

/** Espacio superior reservado para la barra de progreso y el nombre del capítulo. */
private val HEADER_SPACE = 64.dp

/**
 * Capítulo 3: un recuerdo dentro de la historia.
 * Fecha y lugar, título, collage de fotos, descripción breve y botón para ver el recuerdo completo.
 */
@Composable
fun MemorySlide(memory: Memory, palette: SlidePalette, onOpenMemory: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 24.dp, end = 24.dp, top = HEADER_SPACE, bottom = 32.dp),
    ) {
        RiseIn(delayMillis = 100, distance = 12.dp) {
            val dateAndPlace = listOfNotNull(formatLongDate(memory.date), memory.location).joinToString(" · ")
            Text(dateAndPlace.uppercase(), style = MaterialTheme.typography.labelMedium, color = palette.content)
        }
        Spacer(Modifier.height(8.dp))
        RiseIn(delayMillis = 200) {
            Text(
                memory.title,
                style = MaterialTheme.typography.displaySmall,
                color = palette.content,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // El collage ocupa todo el espacio sobrante (weight = 1): en pantallas altas es más grande.
        if (memory.media.isNotEmpty()) {
            RiseIn(modifier = Modifier.weight(1f).fillMaxWidth(), delayMillis = 350, distance = 48.dp) {
                MediaCollage(
                    media = memory.media,
                    backdropColor = palette.accent,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        RiseIn(delayMillis = 500) {
            Text(
                memory.description,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.content,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(20.dp))
        RiseIn(delayMillis = 650, distance = 16.dp) {
            Column {
                MediaCountLabel(memory.media, palette)
                Spacer(Modifier.height(8.dp))
                StoryButton(stringResource(R.string.story_view_memory), palette, onClick = onOpenMemory)
            }
        }
    }
}

/** "6 FOTOS · 1 VIDEO" (en singular o plural según corresponda). */
@Composable
private fun MediaCountLabel(media: List<MediaItem>, palette: SlidePalette) {
    val photos = media.count { it is MediaItem.Photo }
    val videos = media.count { it is MediaItem.Video }
    val parts = listOfNotNull(
        if (photos > 0) pluralStringResource(R.plurals.media_photos, photos, photos) else null,
        if (videos > 0) pluralStringResource(R.plurals.media_videos, videos, videos) else null,
    )
    if (parts.isNotEmpty()) {
        Text(
            parts.joinToString(" · ").uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = palette.content.copy(alpha = 0.8f),
        )
    }
}

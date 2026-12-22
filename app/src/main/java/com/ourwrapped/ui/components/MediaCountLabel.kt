package com.ourwrapped.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import com.ourwrapped.R
import com.ourwrapped.data.model.MediaItem

/** "6 FOTOS · 1 VIDEO" (en singular o plural según corresponda). No muestra nada si no hay elementos. */
@Composable
fun MediaCountLabel(media: List<MediaItem>, color: Color, modifier: Modifier = Modifier) {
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
            color = color.copy(alpha = 0.8f),
            modifier = modifier,
        )
    }
}

package com.ourwrapped.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.ourwrapped.R
import com.ourwrapped.data.model.MediaItem
import com.ourwrapped.ui.theme.Noche

/**
 * Miniatura de una foto o un video.
 * Los videos muestran su imagen de portada ("poster"), o su primer fotograma si no tienen,
 * con un botón de reproducir encima.
 */
@Composable
fun MediaThumbnail(item: MediaItem, modifier: Modifier = Modifier) {
    Box(modifier.background(Noche)) {
        when (item) {
            is MediaItem.Photo -> AssetImage(item.path, contentDescription = item.caption, modifier = Modifier.fillMaxSize())
            is MediaItem.Video -> {
                // Con portada: la portada. Sin portada: el primer fotograma del propio video.
                val poster = item.poster
                if (poster != null) {
                    AssetImage(poster, contentDescription = item.caption, modifier = Modifier.fillMaxSize())
                } else {
                    VideoFirstFrame(item.path, Modifier.fillMaxSize())
                }
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_play),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.align(Alignment.Center).padding(10.dp),
                    )
                }
            }
        }
    }
}

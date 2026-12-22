package com.ourwrapped.ui.story.chapters

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.ourwrapped.R
import com.ourwrapped.data.model.Song
import com.ourwrapped.ui.components.AssetImage
import com.ourwrapped.ui.components.PopIn
import com.ourwrapped.ui.components.RiseIn
import com.ourwrapped.ui.components.StoryButton
import com.ourwrapped.ui.theme.SlidePalette
import com.ourwrapped.util.openExternalLink

/** Espacio superior reservado para la barra de progreso y el nombre del capítulo. */
private val HEADER_SPACE = 64.dp

/**
 * Capítulo 6: nuestra canción.
 * Fondo: la portada del disco ampliada y desenfocada. Encima: la portada nítida e inclinada,
 * título, artista, descripción y el botón que abre Spotify.
 *
 * Va justo antes de la carta: la idea es poner la canción y volver para leer con música.
 */
@Composable
fun SongSlide(song: Song) {
    val palette = SlidePalette.NOCHE
    val context = LocalContext.current
    val openError = stringResource(R.string.link_open_error)

    Box(Modifier.fillMaxSize().background(palette.background)) {
        // Fondo desenfocado (blur funciona desde Android 12; en versiones anteriores se ve sin desenfoque).
        AssetImage(
            path = song.cover,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().blur(40.dp),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to palette.background.copy(alpha = 0.7f),
                        0.55f to palette.background.copy(alpha = 0.8f),
                        1f to palette.background,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 24.dp, end = 24.dp, top = HEADER_SPACE, bottom = 32.dp),
        ) {
            // La portada ocupa el espacio sobrante, siempre cuadrada y sin salirse.
            BoxWithConstraints(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val side = min(maxWidth * 0.8f, maxHeight * 0.85f)
                PopIn(delayMillis = 150) {
                    Box(Modifier.size(side)) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = 5f }
                                .clip(RoundedCornerShape(20.dp))
                                .background(palette.accent),
                        )
                        AssetImage(
                            path = song.cover,
                            contentDescription = song.title,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = -3f }
                                .clip(RoundedCornerShape(20.dp)),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            RiseIn(delayMillis = 400) {
                Text(
                    song.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.content,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            RiseIn(delayMillis = 500) {
                Text(song.artist, style = MaterialTheme.typography.headlineMedium, color = palette.accent)
            }
            Spacer(Modifier.height(12.dp))
            RiseIn(delayMillis = 650) {
                Text(
                    song.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.content,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(24.dp))
            RiseIn(delayMillis = 850, distance = 16.dp) {
                Column {
                    StoryButton(
                        text = stringResource(R.string.song_listen_spotify),
                        palette = palette,
                        onClick = {
                            if (!openExternalLink(context, song.spotifyUrl)) {
                                Toast.makeText(context, openError, Toast.LENGTH_SHORT).show()
                            }
                        },
                        containerColor = palette.accent,
                        contentColor = palette.background,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.song_listen_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.content.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

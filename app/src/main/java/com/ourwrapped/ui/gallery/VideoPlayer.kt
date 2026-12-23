package com.ourwrapped.ui.gallery

import android.graphics.Color as AndroidColor
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.media3.common.AudioAttributes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.ourwrapped.R
import com.ourwrapped.data.model.MediaItem
import com.ourwrapped.ui.components.AssetImage
import com.ourwrapped.ui.components.VideoFirstFrame
import com.ourwrapped.ui.theme.Claro
import com.ourwrapped.ui.theme.Rosa
import kotlinx.coroutines.delay
import androidx.media3.common.MediaItem as ExoMediaItem

/** Cada cuánto se actualiza la barra de progreso mientras el video avanza. */
private const val PROGRESS_REFRESH_MS = 200L

/**
 * Una página de video dentro del visor.
 * Solo crea el reproductor cuando la página está ACTIVA (visible): las páginas vecinas que el
 * visor precarga muestran solo la portada, así nunca hay varios reproductores consumiendo memoria.
 */
@Composable
fun VideoPage(video: MediaItem.Video, isActive: Boolean) {
    if (isActive) {
        ActiveVideo(video)
    } else {
        Box(Modifier.fillMaxSize()) {
            VideoPoster(video)
            CenterIcon(R.drawable.ic_play, contentDescription = null)
        }
    }
}

@OptIn(UnstableApi::class) // algunas opciones de PlayerView están marcadas como "API inestable" en Media3
@Composable
private fun ActiveVideo(video: MediaItem.Video) {
    val context = LocalContext.current

    // ExoPlayer: el motor de reproducción. "asset:///" le indica que el archivo está en assets/.
    val player = remember(video.path) {
        ExoPlayer.Builder(context).build().apply {
            // handleAudioFocus = true: si suena otra app (p. ej. Spotify), se pausa mientras dura el video.
            setAudioAttributes(AudioAttributes.DEFAULT, true)
            setMediaItem(ExoMediaItem.fromUri("asset:///${video.path}"))
            prepare()
            playWhenReady = true // se reproduce solo al abrirlo
        }
    }

    var isPlaying by remember { mutableStateOf(false) }
    var firstFrameShown by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    var hasEnded by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    // Escuchamos los eventos del reproductor y liberamos sus recursos al salir de la página.
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onRenderedFirstFrame() {
                firstFrameShown = true
            }
            override fun onPlayerError(error: PlaybackException) {
                hasError = true
            }
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) durationMs = player.duration.coerceAtLeast(0L)
                hasEnded = state == Player.STATE_ENDED
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    // Si la app pasa a segundo plano (p. ej. llega una llamada), el video se pausa.
    LifecycleResumeEffect(player) {
        onPauseOrDispose { player.pause() }
    }

    // Mientras se reproduce, actualizamos la posición para la barra de progreso.
    LaunchedEffect(player, isPlaying) {
        while (isPlaying) {
            positionMs = player.currentPosition
            delay(PROGRESS_REFRESH_MS)
        }
        positionMs = player.currentPosition
    }

    val togglePlay = {
        when {
            hasError -> Unit
            isPlaying -> player.pause()
            else -> {
                if (hasEnded) player.seekTo(0)
                player.play()
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { togglePlay() },
    ) {
        // AndroidView: inserta una vista "clásica" de Android (PlayerView) dentro de Compose.
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false // usamos nuestros propios controles en Compose
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setShutterBackgroundColor(AndroidColor.TRANSPARENT)
                    this.player = player
                }
            },
            onRelease = { view -> view.player = null },
            modifier = Modifier.fillMaxSize(),
        )

        // La portada cubre el video hasta que aparece el primer fotograma (o si hay error).
        if (!firstFrameShown || hasError) VideoPoster(video)

        when {
            hasError -> VideoError()
            !isPlaying -> CenterIcon(R.drawable.ic_play, stringResource(R.string.action_play))
        }

        if (!hasError && durationMs > 0) {
            VideoProgress(
                positionMs = positionMs,
                durationMs = durationMs,
                onSeek = { target ->
                    player.seekTo(target)
                    positionMs = target
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

/** Portada del video: su imagen "poster" si la tiene, o su primer fotograma. */
@Composable
private fun VideoPoster(video: MediaItem.Video) {
    val poster = video.poster
    if (poster != null) {
        AssetImage(poster, video.caption, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
    } else {
        VideoFirstFrame(video.path, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
    }
}

@Composable
private fun CenterIcon(iconRes: Int, contentDescription: String?) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(iconRes), contentDescription = contentDescription, tint = Claro, modifier = Modifier.size(36.dp))
        }
    }
}

@Composable
private fun VideoError() {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            stringResource(R.string.video_error),
            style = MaterialTheme.typography.titleLarge,
            color = Claro,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .clip(MaterialTheme.shapes.large)
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}

/**
 * Barra de progreso arrastrable con los tiempos ("0:12 / 0:30").
 * Va un poco por encima del borde inferior para no chocar con el pie de foto del visor.
 */
@Composable
private fun VideoProgress(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Mientras se arrastra la barra, mostramos la posición del dedo (no la del reproductor).
    var dragValue by remember { mutableFloatStateOf(-1f) }
    val shown = if (dragValue >= 0f) dragValue else positionMs.toFloat()

    Column(
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 20.dp, end = 20.dp, bottom = 88.dp),
    ) {
        Slider(
            value = shown.coerceIn(0f, durationMs.toFloat()),
            onValueChange = { dragValue = it },
            onValueChangeFinished = {
                onSeek(dragValue.toLong())
                dragValue = -1f
            },
            valueRange = 0f..durationMs.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = Claro,
                activeTrackColor = Rosa,
                inactiveTrackColor = Claro.copy(alpha = 0.3f),
            ),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(shown.toLong()), style = MaterialTheme.typography.labelMedium, color = Claro)
            Text(formatTime(durationMs), style = MaterialTheme.typography.labelMedium, color = Claro)
        }
    }
}

/** 75000 ms → "1:15". */
private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

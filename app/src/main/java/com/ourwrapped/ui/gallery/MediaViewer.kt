package com.ourwrapped.ui.gallery

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ourwrapped.R
import com.ourwrapped.data.model.MediaItem
import com.ourwrapped.ui.components.AssetImage
import com.ourwrapped.ui.components.ImmersiveMode
import com.ourwrapped.ui.theme.Claro
import com.ourwrapped.ui.theme.Noche

/**
 * Visor a pantalla completa: se desliza entre fotos/videos con el dedo.
 * Un toque oculta o muestra los controles (contador, cerrar, pie de foto).
 * El gesto "atrás" lo cierra.
 *
 * Se usa como capa encima de otra pantalla (detalle de recuerdo, archivo…),
 * no como ruta de navegación: así no hay que codificar listas de fotos en la ruta.
 */
@Composable
fun MediaViewer(media: List<MediaItem>, startIndex: Int, onClose: () -> Unit) {
    val pagerState = rememberPagerState(initialPage = startIndex.coerceIn(0, media.lastIndex)) { media.size }
    var controlsVisible by remember { mutableStateOf(true) }

    ImmersiveMode()
    BackHandler(onBack = onClose)

    Box(Modifier.fillMaxSize().background(Noche)) {
        // HorizontalPager: páginas que se deslizan horizontalmente (como un carrusel).
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1, // precarga la foto siguiente y la anterior
        ) { page ->
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { controlsVisible = !controlsVisible },
            ) {
                ViewerPage(media[page])
            }
        }

        AnimatedVisibility(visible = controlsVisible, enter = fadeIn(), exit = fadeOut()) {
            ViewerControls(
                position = pagerState.currentPage + 1,
                total = media.size,
                caption = media[pagerState.currentPage].caption,
                onClose = onClose,
            )
        }
    }
}

/** Una página del visor: la foto completa (sin recortar) o el video. */
@Composable
private fun ViewerPage(item: MediaItem) {
    when (item) {
        // ContentScale.Fit: la foto entera, sin recortar (pueden quedar bandas a los lados).
        is MediaItem.Photo -> AssetImage(
            path = item.path,
            contentDescription = item.caption,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
        // PROVISIONAL (hito 3.9): la reproducción con Media3 llega en el hito 3.10.
        is MediaItem.Video -> Box(Modifier.fillMaxSize()) {
            item.poster?.let {
                AssetImage(it, item.caption, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            }
            Box(
                Modifier
                    .align(Alignment.Center)
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)),
            ) {
                Icon(
                    painterResource(R.drawable.ic_play),
                    contentDescription = null,
                    tint = Claro,
                    modifier = Modifier.align(Alignment.Center).size(36.dp),
                )
            }
        }
    }
}

@Composable
private fun ViewerControls(position: Int, total: Int, caption: String?, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        // Degradados arriba y abajo para que los controles se lean sobre cualquier foto.
        Box(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 0.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                "$position / $total",
                style = MaterialTheme.typography.labelLarge,
                color = Claro,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            IconButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterEnd)) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.action_close), tint = Claro)
            }
        }

        if (caption != null) {
            Text(
                caption,
                style = MaterialTheme.typography.bodyLarge,
                color = Claro,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            )
        }
    }
}

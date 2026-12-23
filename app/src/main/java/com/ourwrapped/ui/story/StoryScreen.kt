package com.ourwrapped.ui.story

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ourwrapped.data.model.StoryContent
import com.ourwrapped.ui.components.ImmersiveMode
import com.ourwrapped.ui.components.StoryProgressBar
import com.ourwrapped.ui.gallery.MediaViewer
import com.ourwrapped.ui.story.chapters.CoverSlide
import com.ourwrapped.ui.story.chapters.IntroSlide
import com.ourwrapped.ui.story.chapters.MemorySlide
import com.ourwrapped.ui.story.chapters.StatSlide
import com.ourwrapped.ui.story.chapters.FavoriteSlide
import com.ourwrapped.ui.story.chapters.SongSlide
import com.ourwrapped.ui.story.chapters.LetterSlide
import com.ourwrapped.ui.story.chapters.ClosingSlide

/** Fracción izquierda de la pantalla que retrocede al tocarla (el resto avanza). */
private const val BACK_TAP_ZONE = 0.3f

/**
 * El motor de la historia: muestra una slide a la vez, avanza/retrocede con toques,
 * dibuja la barra de progreso y anima el cambio de color entre pantallas.
 *
 * @param onOpenMemory abrir el detalle de un recuerdo (la historia se conserva en su posición).
 * @param onFinished se llama al llegar a la última pantalla (para guardar "completada").
 * @param onOpenMenu ir al menú de exploración.
 * @param startChapter capítulo en el que empezar (desde el menú "Capítulos"); null = la portada.
 */
@Composable
fun StoryScreen(
    content: StoryContent,
    onOpenMemory: (memoryId: String) -> Unit,
    onFinished: () -> Unit,
    onOpenMenu: () -> Unit,
    startChapter: Chapter? = null,
) {
    val slides = remember(content) { buildSlides(content) }
    // rememberSaveable: la posición sobrevive al ir a un recuerdo y volver.
    // El valor inicial (la primera slide del capítulo pedido) solo se usa la primera vez.
    var index by rememberSaveable {
        mutableIntStateOf(slides.indexOfFirst { it.chapter == startChapter }.coerceAtLeast(0))
    }
    val current = index.coerceIn(0, slides.lastIndex)
    val slide = slides[current]
    // Foto del favorito abierta en el visor (null = visor cerrado).
    var viewerIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    ImmersiveMode()

    // Gesto/botón "atrás" del sistema = slide anterior (en la primera, comportamiento normal).
    BackHandler(enabled = current > 0) { index = current - 1 }

    if (current == slides.lastIndex) {
        LaunchedEffect(Unit) { onFinished() }
    }

    val background by animateColorAsState(slide.palette.background, tween(500), label = "fondo")
    val contentColor by animateColorAsState(slide.palette.content, tween(500), label = "texto")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .pointerInput(slides.size) {
                detectTapGestures { offset ->
                    if (offset.x < size.width * BACK_TAP_ZONE) {
                        if (index > 0) index -= 1
                    } else if (index < slides.lastIndex) {
                        index += 1
                    }
                }
            },
    ) {
        AnimatedContent(
            targetState = current,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (fadeIn(tween(450)) + slideInHorizontally(tween(450)) { w -> direction * w / 6 }) togetherWith
                    (fadeOut(tween(250)) + slideOutHorizontally(tween(450)) { w -> -direction * w / 6 })
            },
            label = "slide",
        ) { slideIndex ->
            SlideContent(
                slide = slides[slideIndex],
                onStart = { index = 1 },
                onOpenMemory = onOpenMemory,
                onOpenMedia = { viewerIndex = it },
                onRestart = { index = 0 },
                onOpenMenu = onOpenMenu,
            )
        }

        if (slide.chapter != Chapter.COVER) {
            ChapterHeader(slides = slides, current = current, color = contentColor)
        }

        // El visor va al final del Box para dibujarse ENCIMA de todo (también de la barra de progreso).
        // Mientras está abierto, sus toques no llegan a la historia: no se avanza por accidente.
        val viewerMedia = (slide as? StorySlide.FavoriteSlide)?.favorite?.media
        val openIndex = viewerIndex
        if (viewerMedia != null && openIndex != null) {
            MediaViewer(media = viewerMedia, startIndex = openIndex, onClose = { viewerIndex = null }, immersive = false)
        }
    }
}

/** Barra de progreso + nombre del capítulo actual. La portada no la muestra. */
@Composable
private fun ChapterHeader(slides: List<StorySlide>, current: Int, color: Color) {
    val slide = slides[current]
    // Capítulos presentes (sin la portada). Si no hay favoritos, por ejemplo, no aparece su segmento.
    val chapters = remember(slides) { slides.map { it.chapter }.distinct().filter { it != Chapter.COVER } }
    val slidesInChapter = slides.count { it.chapter == slide.chapter }
    val positionInChapter = slides.take(current + 1).count { it.chapter == slide.chapter }

    Column(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StoryProgressBar(
            segmentCount = chapters.size,
            currentSegment = chapters.indexOf(slide.chapter),
            currentFraction = positionInChapter.toFloat() / slidesInChapter,
            color = color,
        )
        Text(
            stringResource(slide.chapter.titleRes).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = color,
        )
    }
}

/**
 * Dibuja UNA slide según su tipo. Cada capítulo tiene su pantalla en ui/story/chapters/.
 * Como StorySlide es "sealed", si algún día se añade un tipo nuevo y se olvida aquí,
 * el proyecto no compila: es imposible dejar una pantalla sin dibujar por error.
 */
@Composable
private fun SlideContent(
    slide: StorySlide,
    onStart: () -> Unit,
    onOpenMemory: (String) -> Unit,
    onOpenMedia: (Int) -> Unit,
    onRestart: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    when (slide) {
        is StorySlide.CoverSlide -> CoverSlide(cover = slide.cover, onStart = onStart)
        is StorySlide.IntroSlide -> IntroSlide(text = slide.text, palette = slide.palette, showTapHint = slide.showTapHint)
        is StorySlide.MemorySlide -> MemorySlide(
            memory = slide.memory,
            palette = slide.palette,
            onOpenMemory = { onOpenMemory(slide.memory.id) },
        )
        is StorySlide.StatSlide -> StatSlide(stat = slide.stat, palette = slide.palette)
        is StorySlide.FavoriteSlide -> FavoriteSlide(favorite = slide.favorite, palette = slide.palette, onOpenMedia = onOpenMedia)
        is StorySlide.SongSlide -> SongSlide(song = slide.song)
        is StorySlide.LetterSlide -> LetterSlide(letter = slide.letter)
        is StorySlide.ClosingSlide -> ClosingSlide(closing = slide.closing, onRestart = onRestart, onOpenMenu = onOpenMenu)
    }
}

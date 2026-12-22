package com.ourwrapped.ui.story

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ourwrapped.R
import com.ourwrapped.data.model.StoryContent
import com.ourwrapped.ui.components.StoryButton
import com.ourwrapped.ui.components.StoryProgressBar
import com.ourwrapped.ui.story.chapters.CoverSlide
import com.ourwrapped.ui.story.chapters.IntroSlide
import com.ourwrapped.ui.theme.HeroNumber

/** Fracción izquierda de la pantalla que retrocede al tocarla (el resto avanza). */
private const val BACK_TAP_ZONE = 0.3f

/**
 * El motor de la historia: muestra una slide a la vez, avanza/retrocede con toques,
 * dibuja la barra de progreso y anima el cambio de color entre pantallas.
 *
 * @param onOpenMemory abrir el detalle de un recuerdo (la historia se conserva en su posición).
 * @param onFinished se llama al llegar a la última pantalla (para guardar "completada").
 * @param onOpenMenu ir al menú de exploración.
 */
@Composable
fun StoryScreen(
    content: StoryContent,
    onOpenMemory: (memoryId: String) -> Unit,
    onFinished: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    val slides = remember(content) { buildSlides(content) }
    // rememberSaveable: la posición sobrevive al ir a un recuerdo y volver.
    var index by rememberSaveable { mutableIntStateOf(0) }
    val current = index.coerceIn(0, slides.lastIndex)
    val slide = slides[current]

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
                onRestart = { index = 0 },
                onOpenMenu = onOpenMenu,
            )
        }

        if (slide.chapter != Chapter.COVER) {
            ChapterHeader(slides = slides, current = current, color = contentColor)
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
 * Dibuja UNA slide según su tipo.
 * PROVISIONAL (hito 3.1): cada rama muestra un contenido básico; en los
 * próximos hitos cada una se reemplaza por la pantalla real de su capítulo.
 */
@Composable
private fun SlideContent(
    slide: StorySlide,
    onStart: () -> Unit,
    onOpenMemory: (String) -> Unit,
    onRestart: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    // Pantallas reales (cada una ocupa toda la pantalla y gestiona sus propios márgenes).
    when (slide) {
        is StorySlide.CoverSlide -> {
            CoverSlide(cover = slide.cover, onStart = onStart)
            return
        }
        is StorySlide.IntroSlide -> {
            IntroSlide(text = slide.text, palette = slide.palette, showTapHint = slide.showTapHint)
            return
        }
        else -> Unit
    }

    // PROVISIONAL: el resto de capítulos, hasta que tengan su pantalla real.
    val palette = slide.palette
    val color = palette.content
    val type = MaterialTheme.typography

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, androidx.compose.ui.Alignment.CenterVertically),
    ) {
        when (slide) {
            is StorySlide.CoverSlide, is StorySlide.IntroSlide -> Unit // ya se dibujaron arriba
            is StorySlide.MemorySlide -> {
                Text(slide.memory.date, style = type.labelMedium, color = color)
                Text(slide.memory.title, style = type.displaySmall, color = color)
                Text(slide.memory.description, style = type.bodyLarge, color = color)
                Spacer(Modifier.height(24.dp))
                StoryButton(stringResource(R.string.story_view_memory), palette, onClick = { onOpenMemory(slide.memory.id) })
            }
            is StorySlide.StatSlide -> {
                Text(slide.stat.lead, style = type.headlineMedium, color = color)
                Text(slide.stat.value, style = type.displayMedium, color = color)
                Text(slide.stat.label.uppercase(), style = type.displaySmall, color = color)
            }
            is StorySlide.FavoriteSlide -> {
                Text("#${slide.favorite.rank}", style = HeroNumber, color = palette.accent)
                Text(slide.favorite.title, style = type.displaySmall, color = color)
                Text(slide.favorite.reason, style = type.bodyLarge, color = color)
            }
            is StorySlide.SongSlide -> {
                Text(slide.song.title, style = type.displaySmall, color = color)
                Text(slide.song.artist, style = type.headlineMedium, color = palette.accent)
            }
            is StorySlide.LetterSlide -> slide.letter.paragraphs.forEach {
                Text(it, style = type.bodyLarge, color = color)
            }
            is StorySlide.ClosingSlide -> {
                Text(slide.closing, style = type.headlineLarge, color = color)
                Spacer(Modifier.height(24.dp))
                StoryButton(stringResource(R.string.story_restart), palette, onClick = onRestart)
                TextButton(onClick = onOpenMenu) {
                    Text(stringResource(R.string.story_explore), style = type.labelLarge, color = color)
                }
            }
        }
    }
}

/**
 * Oculta las barras del sistema mientras la historia está en pantalla.
 * Deslizar desde el borde las muestra un momento. Al salir de la historia se restauran.
 */
@Composable
private fun ImmersiveMode() {
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity) {
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose { controller.show(WindowInsetsCompat.Type.systemBars()) }
    }
}

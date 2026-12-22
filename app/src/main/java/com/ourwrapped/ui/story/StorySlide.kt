package com.ourwrapped.ui.story

import androidx.annotation.StringRes
import com.ourwrapped.R
import com.ourwrapped.data.model.Cover
import com.ourwrapped.data.model.Favorite
import com.ourwrapped.data.model.Letter
import com.ourwrapped.data.model.Memory
import com.ourwrapped.data.model.Song
import com.ourwrapped.data.model.Stat
import com.ourwrapped.data.model.StoryContent
import com.ourwrapped.ui.theme.SlidePalette

/** Los capítulos, en orden. El orden de este enum es el orden de la barra de progreso. */
enum class Chapter(@StringRes val titleRes: Int) {
    COVER(R.string.chapter_cover),
    INTRO(R.string.chapter_intro),
    TIMELINE(R.string.chapter_timeline),
    STATS(R.string.chapter_stats),
    FAVORITES(R.string.chapter_favorites),
    SONG(R.string.chapter_song),
    LETTER(R.string.chapter_letter),
}

/**
 * Una "pantalla" de la historia. Toda la historia es una lista plana de slides;
 * avanzar = pasar a la siguiente posición de la lista.
 * Cada slide sabe a qué capítulo pertenece y qué paleta de color usa.
 */
sealed interface StorySlide {
    val chapter: Chapter
    val palette: SlidePalette

    data class CoverSlide(val cover: Cover) : StorySlide {
        override val chapter = Chapter.COVER
        override val palette = SlidePalette.VINO
    }

    /** @param showTapHint muestra "Toca para continuar" (solo en la primera, para enseñar el gesto). */
    data class IntroSlide(
        val text: String,
        override val palette: SlidePalette,
        val showTapHint: Boolean,
    ) : StorySlide {
        override val chapter = Chapter.INTRO
    }

    data class MemorySlide(val memory: Memory, override val palette: SlidePalette) : StorySlide {
        override val chapter = Chapter.TIMELINE
    }

    data class StatSlide(val stat: Stat, override val palette: SlidePalette) : StorySlide {
        override val chapter = Chapter.STATS
    }

    data class FavoriteSlide(val favorite: Favorite, override val palette: SlidePalette) : StorySlide {
        override val chapter = Chapter.FAVORITES
    }

    data class SongSlide(val song: Song) : StorySlide {
        override val chapter = Chapter.SONG
        override val palette = SlidePalette.NOCHE
    }

    data class LetterSlide(val letter: Letter) : StorySlide {
        override val chapter = Chapter.LETTER
        override val palette = SlidePalette.VINO
    }

    /** Última pantalla: frase de cierre + "¿Volvemos a empezar?". */
    data class ClosingSlide(val closing: String) : StorySlide {
        override val chapter = Chapter.LETTER
        override val palette = SlidePalette.VINO
    }
}

/**
 * Convierte el contenido en la secuencia de slides.
 * Aquí se decide el ORDEN de la historia y el COLOR de cada pantalla.
 */
fun buildSlides(content: StoryContent): List<StorySlide> = buildList {
    add(StorySlide.CoverSlide(content.cover))

    content.intro.paragraphs.forEachIndexed { i, text ->
        add(StorySlide.IntroSlide(text, alternate(i, SlidePalette.NOCHE, SlidePalette.VINO), showTapHint = i == 0))
    }

    // Los recuerdos se ordenan por fecha, aunque en el JSON estén desordenados.
    content.memories.sortedBy { it.date }.forEachIndexed { i, memory ->
        add(StorySlide.MemorySlide(memory, alternate(i, SlidePalette.ROSA, SlidePalette.VINO)))
    }

    val statPalettes = listOf(SlidePalette.ROSA, SlidePalette.CEREZA, SlidePalette.VINO)
    content.stats.forEachIndexed { i, stat ->
        add(StorySlide.StatSlide(stat, statPalettes[i % statPalettes.size]))
    }

    // Cuenta regresiva estilo Wrapped: del #5 al #1. El #1 (el clímax) siempre en cereza.
    content.favorites.sortedByDescending { it.rank }.forEachIndexed { i, favorite ->
        val palette = if (favorite.rank == 1) SlidePalette.CEREZA else alternate(i, SlidePalette.NOCHE, SlidePalette.ROSA)
        add(StorySlide.FavoriteSlide(favorite, palette))
    }

    add(StorySlide.SongSlide(content.song))
    add(StorySlide.LetterSlide(content.letter))
    add(StorySlide.ClosingSlide(content.letter.closing))
}

private fun alternate(index: Int, even: SlidePalette, odd: SlidePalette) =
    if (index % 2 == 0) even else odd

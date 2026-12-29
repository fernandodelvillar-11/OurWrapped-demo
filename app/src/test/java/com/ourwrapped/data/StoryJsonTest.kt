package com.ourwrapped.data

import com.ourwrapped.data.model.MediaItem
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Valida assets/story.json sin necesidad de emulador.
 * Ejecútalo cada vez que edites el contenido: Gradle > app > verification > test
 * (o en terminal: gradlew test).
 */
class StoryJsonTest {

    // Los tests unitarios se ejecutan con la carpeta "app/" como directorio de trabajo.
    private val content = ContentRepository.parse(File("src/main/assets/story.json").readText())

    @Test
    fun `los ids de recuerdos no se repiten`() {
        val ids = content.memories.map { it.id }
        assertEquals("Hay ids de recuerdos repetidos: $ids", ids.size, ids.toSet().size)
    }

    @Test
    fun `cada recuerdo respeta el maximo de 12 fotos y 3 videos`() {
        content.memories.forEach { memory ->
            val photos = memory.media.count { it is MediaItem.Photo }
            val videos = memory.media.count { it is MediaItem.Video }
            assertTrue("'${memory.id}' tiene $photos fotos (máx. 12)", photos <= 12)
            assertTrue("'${memory.id}' tiene $videos videos (máx. 3)", videos <= 3)
        }
    }

    @Test
    fun `las fechas tienen formato AAAA-MM-DD`() {
        content.memories.forEach { memory ->
            // LocalDate.parse lanza una excepción si la fecha no es válida (p. ej. "2026-02-30").
            java.time.LocalDate.parse(memory.date)
        }
    }

    @Test
    fun `el top de favoritos no tiene mas de 5 ni posiciones repetidas`() {
        val ranks = content.favorites.map { it.rank }
        assertTrue("Hay más de 5 favoritos", ranks.size <= 5)
        assertEquals("Hay posiciones repetidas: $ranks", ranks.size, ranks.toSet().size)
    }
}

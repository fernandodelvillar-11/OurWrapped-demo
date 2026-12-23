package com.ourwrapped.data

import com.ourwrapped.data.model.MediaItem
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprueba que story.json y la carpeta assets/media/ coinciden EXACTAMENTE.
 * Es la verificación final antes de generar el APK de entrega: si pasa, en el teléfono
 * no aparecerá ninguna foto faltante.
 *
 * Mientras el contenido está a medias, es normal que falle: el mensaje dice qué falta.
 */
class MediaFilesTest {

    private val assets = File("src/main/assets")
    private val content = ContentRepository.parse(File(assets, "story.json").readText())

    /** Todas las rutas que story.json menciona, sin repetir. */
    private val referenced: Set<String> = buildSet {
        fun addMedia(items: List<MediaItem>) = items.forEach { item ->
            add(item.path)
            if (item is MediaItem.Video) item.poster?.let(::add)
        }
        add(content.cover.photo)
        content.stats.forEach { it.photo?.let(::add) }
        content.memories.forEach { addMedia(it.media) }
        content.favorites.forEach { addMedia(it.media) }
        add(content.song.cover)
        add(content.letter.photo)
        addMedia(content.archive)
    }

    /** Todos los archivos que hay en assets/media/, como rutas "media/...". */
    private val present: Set<String> = File(assets, "media").walkTopDown()
        .filter { it.isFile }
        .map { it.relativeTo(assets).invariantSeparatorsPath }
        .toSet()

    @Test
    fun `cada archivo de story json existe con el nombre exacto`() {
        // Comparación EXACTA (mayúsculas incluidas): Windows considera iguales "Foto.JPG" y "foto.jpg",
        // pero Android no. Sin esta comprobación, algo que se ve bien en el PC fallaría en el teléfono.
        val missing = referenced.filterNot { it in present }.sorted()
        assertTrue(
            "Faltan ${missing.size} archivo(s) en assets/ (revisa nombre, carpeta, mayúsculas y extensión):\n" +
                missing.joinToString("\n") { "  - $it" },
            missing.isEmpty(),
        )
    }

    @Test
    fun `no hay archivos sobrantes en media`() {
        // Un archivo que story.json no usa engorda el APK y viaja en él sin que nadie lo vea
        // (por ejemplo, una foto privada copiada por error).
        val unused = present.filterNot { it in referenced }.sorted()
        assertTrue(
            "Hay ${unused.size} archivo(s) en assets/media que story.json no usa (bórralos o añádelos al JSON):\n" +
                unused.joinToString("\n") { "  - $it" },
            unused.isEmpty(),
        )
    }

    @Test
    fun `los archivos tienen un peso razonable`() {
        // Señal de que un archivo no pasó por el script de optimización (tools/optimize_media.py).
        val tooHeavy = present.mapNotNull { path ->
            val file = File(assets, path)
            val limitMb = if (path.endsWith(".mp4")) MAX_VIDEO_MB else MAX_PHOTO_MB
            val sizeMb = file.length() / 1_048_576.0
            if (sizeMb > limitMb) "  - $path: %.1f MB (máx. $limitMb MB)".format(sizeMb) else null
        }.sorted()
        assertTrue(
            "Archivos demasiado pesados (pásalos por tools/optimize_media.py):\n" + tooHeavy.joinToString("\n"),
            tooHeavy.isEmpty(),
        )
    }

    private companion object {
        const val MAX_PHOTO_MB = 2
        const val MAX_VIDEO_MB = 40
    }
}

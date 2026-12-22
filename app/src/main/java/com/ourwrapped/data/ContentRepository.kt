package com.ourwrapped.data

import android.content.Context
import com.ourwrapped.data.model.StoryContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Único lugar de la app que sabe DE DÓNDE sale el contenido.
 * Hoy lo lee de assets/story.json; si algún día cambia la fuente,
 * solo se modifica esta clase.
 */
class ContentRepository(private val context: Context) {

    /**
     * "suspend" = función que puede pausarse sin bloquear la pantalla (como async/await).
     * Dispatchers.IO = se ejecuta en un hilo pensado para leer archivos.
     *
     * Lanza IOException si falta el archivo o SerializationException si el JSON es inválido.
     */
    suspend fun loadStory(): StoryContent = withContext(Dispatchers.IO) {
        val text = context.assets.open(STORY_FILE).bufferedReader().use { it.readText() }
        parse(text)
    }

    companion object {
        private const val STORY_FILE = "story.json"

        /** ignoreUnknownKeys: si el JSON tiene claves extra (p. ej. notas tuyas), no falla. */
        private val json = Json { ignoreUnknownKeys = true }

        /** Convierte el texto del JSON en objetos Kotlin. Separado para poder probarlo sin un teléfono. */
        internal fun parse(text: String): StoryContent = json.decodeFromString<StoryContent>(text)
    }
}

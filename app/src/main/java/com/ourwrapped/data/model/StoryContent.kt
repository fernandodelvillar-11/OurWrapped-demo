package com.ourwrapped.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Modelo de datos: la "forma" exacta de assets/story.json.
 *
 * @Serializable le dice a kotlinx.serialization que puede convertir esta clase
 * desde/hacia JSON. Los nombres de las propiedades deben coincidir con las claves
 * del JSON. Un "?" significa que el campo es opcional (puede faltar o ser null);
 * "= emptyList()" da un valor por defecto si la clave no aparece.
 *
 * Las rutas de fotos/videos son relativas a la carpeta assets/ (p. ej. "media/portada.jpg").
 */

/** Todo el contenido de la app. */
@Serializable
data class StoryContent(
    val cover: Cover,
    val intro: Intro,
    val memories: List<Memory> = emptyList(),
    val stats: List<Stat> = emptyList(),
    val favorites: List<Favorite> = emptyList(),
    val song: Song,
    val letter: Letter,
    /** Fotos/videos extra que solo aparecen en el Archivo. */
    val archive: List<MediaItem> = emptyList(),
)

/** Capítulo 1: Portada. */
@Serializable
data class Cover(
    val title: String,
    val year: Int,
    val tagline: String,
    val photo: String,
)

/** Capítulo 2: Introducción. Cada párrafo puede mostrarse en su propia pantalla. */
@Serializable
data class Intro(
    val paragraphs: List<String>,
)

/** Capítulo 3: un recuerdo de la línea de tiempo. */
@Serializable
data class Memory(
    /** Identificador único y estable (p. ej. "2026-03-viaje"). Se usa para navegar al detalle. */
    val id: String,
    /** Fecha en formato ISO: "AAAA-MM-DD". */
    val date: String,
    val title: String,
    val description: String,
    val location: String? = null,
    /** Hasta 12 fotos y 3 videos. */
    val media: List<MediaItem> = emptyList(),
)

/** Capítulo 4: una estadística = una pantalla. Ej.: "Este año tuvimos" · "12" · "citas". */
@Serializable
data class Stat(
    val id: String,
    /** Frase que introduce el dato ("Este año tuvimos"). */
    val lead: String,
    /** El dato en sí. Es texto para admitir números ("12") o palabras ("Valparaíso"). */
    val value: String,
    /** Lo que se cuenta ("citas"). */
    val label: String,
    val comment: String? = null,
    val photo: String? = null,
)

/** Capítulo 5: uno de los momentos favoritos (TOP 5). */
@Serializable
data class Favorite(
    /** Posición en el TOP (1 = el favorito). */
    val rank: Int,
    val title: String,
    val reason: String,
    val media: List<MediaItem> = emptyList(),
)

/** Capítulo 6: nuestra canción. El botón abre el enlace de Spotify (app o navegador). */
@Serializable
data class Song(
    val title: String,
    val artist: String,
    val cover: String,
    val description: String,
    /** Enlace de la canción, p. ej. "https://open.spotify.com/track/…" (Compartir → Copiar enlace en Spotify). */
    val spotifyUrl: String,
)

/** Capítulo 7: la carta final. */
@Serializable
data class Letter(
    val photo: String,
    val paragraphs: List<String>,
    /** Frase de cierre antes del botón "¿Volvemos a empezar?". */
    val closing: String,
)

/**
 * Una foto o un video.
 *
 * "sealed" significa que solo existen estos dos tipos: el compilador lo sabe y
 * nos obliga a tratar ambos casos al usar `when`. En el JSON se distinguen por
 * la clave "type": {"type": "photo", ...} o {"type": "video", ...}.
 */
@Serializable
sealed interface MediaItem {
    val path: String
    val caption: String?

    @Serializable
    @SerialName("photo")
    data class Photo(
        override val path: String,
        override val caption: String? = null,
    ) : MediaItem

    @Serializable
    @SerialName("video")
    data class Video(
        override val path: String,
        /** Imagen que se muestra antes de reproducir (o si el video falla). */
        val poster: String? = null,
        override val caption: String? = null,
    ) : MediaItem
}

# Our Wrapped

App Android que cuenta un año de recuerdos al estilo de los resúmenes anuales de música: una historia a pantalla completa con fotos, videos, estadísticas, un top de momentos favoritos, una canción y una carta final.

La hice como regalo personal. Este repositorio es una **versión de demostración**: los textos son ficticios y las imágenes son ilustraciones generadas.

<p>
  <img src="docs/portada.jpg" width="160" alt="Portada">
  <img src="docs/recuerdo.jpg" width="160" alt="Un recuerdo con su collage de fotos">
  <img src="docs/estadistica.jpg" width="160" alt="Una estadística en grande">
  <img src="docs/favorito.jpg" width="160" alt="El momento favorito número 1">
  <img src="docs/cancion.jpg" width="160" alt="La canción del año">
  <img src="docs/carta.jpg" width="160" alt="La carta final">
</p>

## Qué incluye

- Historia por capítulos: se avanza y retrocede tocando la pantalla.
- Collages que se adaptan a la cantidad de fotos y visor a pantalla completa.
- Reproducción de video con controles propios.
- Cuenta regresiva de favoritos y estadísticas con números animados.
- Menú de capítulos y un archivo con todas las fotos y videos.
- Funciona sin conexión; solo el botón de Spotify abre un enlace externo.

## Tecnología

- Kotlin y Jetpack Compose (Material 3)
- Navigation Compose y ViewModel
- kotlinx.serialization para leer el contenido
- Coil para imágenes y Media3 (ExoPlayer) para video
- Android 8.0 (API 26) o superior

## Cómo ejecutarla

1. Clona el repositorio y ábrelo en Android Studio.
2. Espera a que Gradle sincronice y pulsa **Run**.

Pruebas, desde la terminal: `./gradlew :app:testDebugUnitTest`

## Cómo poner tu propio contenido

Todo el contenido está en [`app/src/main/assets/story.json`](app/src/main/assets/story.json); no hace falta tocar el código.

1. Copia tus originales en `media-originales/`, con subcarpetas como `recuerdo-01/`.
2. Ejecuta `python tools/optimize_media.py` (necesita Pillow; ffmpeg es opcional, para comprimir los videos). Reduce las fotos y les quita los metadatos, como la ubicación.
3. Edita `story.json` con tus textos y las rutas de los archivos.
4. Ejecuta las pruebas: avisan si falta un archivo, sobra alguno o pesa demasiado.

> **Privacidad:** si usas fotos reales, descomenta la línea de `assets/media/` en `.gitignore` y no publiques tu `story.json`.

## APK firmado

Crea un `keystore.properties` en la raíz con `storeFile`, `storePassword`, `keyAlias` y `keyPassword`, y ejecuta `./gradlew :app:assembleRelease`. Ese archivo y la clave están excluidos de Git.

## Créditos

Tipografías [Bricolage Grotesque](https://github.com/ateliertriay/bricolage) e [Inter](https://github.com/rsms/inter), con licencia SIL Open Font License (ver [`licenses/`](licenses)).

Proyecto personal, sin relación con Spotify.

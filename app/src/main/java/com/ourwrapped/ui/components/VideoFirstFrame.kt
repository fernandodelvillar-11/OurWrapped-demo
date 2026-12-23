package com.ourwrapped.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Tamaño máximo del fotograma extraído: suficiente para miniaturas y para el visor. */
private const val MAX_FRAME_SIDE = 1080

/**
 * Muestra el PRIMER FOTOGRAMA de un video de assets/.
 * Se usa cuando el video no tiene imagen de portada ("poster") en el JSON.
 * Mientras se extrae (unos milisegundos) no muestra nada; si falla, tampoco (queda el fondo).
 */
@Composable
fun VideoFirstFrame(
    path: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    // produceState: lanza una tarea en segundo plano y guarda su resultado como estado.
    val frame by produceState<ImageBitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) { extractFirstFrame(context, path)?.asImageBitmap() }
    }
    frame?.let { Image(bitmap = it, contentDescription = null, contentScale = contentScale, modifier = modifier) }
}

private fun extractFirstFrame(context: Context, path: String): Bitmap? = try {
    context.assets.openFd(path).use { file ->
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(file.fileDescriptor, file.startOffset, file.length)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                retriever.getScaledFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, MAX_FRAME_SIDE, MAX_FRAME_SIDE)
            } else {
                retriever.getFrameAtTime(0)
            }
        } finally {
            retriever.release()
        }
    }
} catch (e: IOException) {
    null // el archivo no existe
} catch (e: RuntimeException) {
    null // el archivo no es un video válido
}

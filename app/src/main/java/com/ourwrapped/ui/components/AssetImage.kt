package com.ourwrapped.ui.components

import android.content.pm.ApplicationInfo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

/**
 * Muestra una imagen guardada en assets/ (p. ej. "media/portada.jpg").
 *
 * Coil la carga en segundo plano y la reduce al tamaño de pantalla, así una foto
 * grande no consume memoria de más. Si el archivo no existe, no se rompe nada:
 * queda el fondo, y en builds de desarrollo aparece un aviso con la ruta que falta.
 */
@Composable
fun AssetImage(
    path: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    var failed by remember(path) { mutableStateOf(false) }
    val isDebugBuild = isDebugBuild()

    Box(modifier) {
        AsyncImage(
            model = "file:///android_asset/$path",
            contentDescription = contentDescription,
            contentScale = contentScale,
            onError = { failed = true },
            modifier = Modifier.fillMaxSize(),
        )
        if (failed && isDebugBuild) {
            Text(
                "Falta: $path",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
            )
        }
    }
}

/** true en el APK de desarrollo (Run ▶), false en el APK final. */
@Composable
private fun isDebugBuild(): Boolean {
    val flags = LocalContext.current.applicationInfo.flags
    return flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
}

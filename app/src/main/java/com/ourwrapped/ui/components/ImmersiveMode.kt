package com.ourwrapped.ui.components

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

/**
 * Oculta las barras del sistema mientras la pantalla que lo llama está visible
 * (la historia, el visor de fotos). Deslizar desde el borde las muestra un momento.
 * Al salir de esa pantalla se restauran.
 *
 * Se vuelven a ocultar cada vez que la app regresa al frente (onResume): por ejemplo,
 * al volver de Spotify, que de otro modo podría dejarlas visibles.
 */
@Composable
fun ImmersiveMode() {
    val activity = LocalActivity.current ?: return
    val controller = remember(activity) {
        WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
    LifecycleResumeEffect(controller) {
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onPauseOrDispose { controller.show(WindowInsetsCompat.Type.systemBars()) }
    }
}

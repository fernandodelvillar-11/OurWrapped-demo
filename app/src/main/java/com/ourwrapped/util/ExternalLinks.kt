package com.ourwrapped.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/**
 * Abre un enlace fuera de la app con un Intent ACTION_VIEW.
 *
 * Android decide quién lo abre: si el enlace es de Spotify y la app está instalada,
 * se abre en Spotify; si no, en el navegador. No hace falta ningún SDK.
 *
 * Devuelve false si ninguna app puede abrirlo (muy raro: haría falta no tener ni navegador).
 * Nota: no se comprueba antes con resolveActivity() porque desde Android 11 da falsos
 * negativos sin permisos especiales; es más fiable intentarlo y capturar el error.
 */
fun openExternalLink(context: Context, url: String): Boolean = try {
    context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    true
} catch (e: ActivityNotFoundException) {
    false
}

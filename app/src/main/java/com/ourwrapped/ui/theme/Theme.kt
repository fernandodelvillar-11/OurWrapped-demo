package com.ourwrapped.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * Esquema de colores de Material 3 con nuestra paleta.
 * Solo existe una versión: la app siempre se ve igual, sin importar
 * el modo claro/oscuro ni el fondo de pantalla del teléfono.
 */
private val WrappedColorScheme = darkColorScheme(
    primary = Rosa,
    onPrimary = Vino,
    secondary = Cereza,
    onSecondary = Claro,
    background = Vino,
    onBackground = Claro,
    surface = Noche,
    onSurface = Claro,
    surfaceVariant = Noche,
    onSurfaceVariant = Rosa,
    error = Cereza,
    onError = Claro,
)

@Composable
fun OurWrappedTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WrappedColorScheme,
        typography = Typography,
        content = content,
    )
}

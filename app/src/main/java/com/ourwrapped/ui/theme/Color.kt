package com.ourwrapped.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta "Wrapped moderno" (dirección C)
val Vino = Color(0xFF4A0F22)
val Rosa = Color(0xFFF4B6C2)
val Claro = Color(0xFFFFF1F3)
val Noche = Color(0xFF1C0810)
val Cereza = Color(0xFFE23E57)

/**
 * Combinaciones de fondo + texto que puede usar cada pantalla de la historia.
 * Las pantallas eligen una paleta en vez de colores sueltos, así el contraste
 * siempre es correcto y el cambio de color entre pantallas es coherente.
 *
 * Nota: CEREZA tiene un contraste medio; úsala para números y títulos grandes,
 * no para párrafos largos.
 */
enum class SlidePalette(val background: Color, val content: Color, val accent: Color) {
    VINO(background = Vino, content = Claro, accent = Rosa),
    ROSA(background = Rosa, content = Vino, accent = Cereza),
    NOCHE(background = Noche, content = Claro, accent = Rosa),
    CEREZA(background = Cereza, content = Claro, accent = Noche),
}

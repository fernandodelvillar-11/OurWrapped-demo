package com.ourwrapped.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ourwrapped.ui.theme.SlidePalette

/**
 * Botón principal de la app (tipo "píldora", como en el diseño C).
 * Se adapta a la paleta de la pantalla: fondo = color del texto, texto = color del fondo,
 * así siempre contrasta, sea cual sea el color de la slide.
 * Se pueden indicar otros colores (p. ej. la portada usa el acento rosa).
 */
@Composable
fun StoryButton(
    text: String,
    palette: SlidePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = palette.content,
    contentColor: Color = palette.background,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}

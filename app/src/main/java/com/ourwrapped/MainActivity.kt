package com.ourwrapped

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ourwrapped.ui.theme.HeroNumber
import com.ourwrapped.ui.theme.OurWrappedTheme
import com.ourwrapped.ui.theme.SlidePalette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dibujamos detrás de las barras del sistema, con iconos claros (nuestros fondos son oscuros o intensos).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            OurWrappedTheme {
                ThemeShowcase()
            }
        }
    }
}

/**
 * TEMPORAL (hito 2.1): comprueba colores, tipografías y áreas seguras.
 * Se reemplaza por la navegación real en el hito 2.2.
 */
@Composable
private fun ThemeShowcase() {
    var index by remember { mutableIntStateOf(0) }
    val palette = SlidePalette.entries[index]
    val background by animateColorAsState(palette.background, tween(600), label = "fondo")
    val content by animateColorAsState(palette.content, tween(600), label = "texto")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null, // sin el "destello" gris de Material al tocar
            ) { index = (index + 1) % SlidePalette.entries.size }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PALETA ${palette.name}", style = MaterialTheme.typography.labelMedium, color = content)
            Text("OUR\nWRAPPED", style = MaterialTheme.typography.displayLarge, color = content)
        }

        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Text("Este año tuvimos", style = MaterialTheme.typography.headlineMedium, color = content)
            Text("[N]", style = HeroNumber, color = content)
            Text("CITAS", style = MaterialTheme.typography.displaySmall, color = content)
        }

        Text(
            "Toca la pantalla para cambiar de paleta",
            style = MaterialTheme.typography.bodyLarge,
            color = content,
            modifier = Modifier.align(Alignment.BottomStart),
        )
    }
}

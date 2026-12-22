package com.ourwrapped

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ourwrapped.ui.theme.OurWrappedTheme

/** Punto de entrada de la app: configura la ventana y arranca Compose. Nada más. */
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
                OurWrappedApp()
            }
        }
    }
}

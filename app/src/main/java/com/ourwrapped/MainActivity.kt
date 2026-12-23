package com.ourwrapped

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ourwrapped.ui.story.StoryUiState
import com.ourwrapped.ui.story.StoryViewModel
import com.ourwrapped.ui.theme.OurWrappedTheme

/** Punto de entrada de la app: configura la ventana y arranca Compose. Nada más. */
class MainActivity : ComponentActivity() {

    // El mismo ViewModel que usa OurWrappedApp (Compose lo obtiene de esta misma Activity).
    private val storyViewModel: StoryViewModel by viewModels { StoryViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Debe llamarse ANTES de super.onCreate: muestra el splash del tema Theme.OurWrapped.Starting.
        // El splash sigue visible mientras se lee story.json, así no se ve un fondo vacío.
        installSplashScreen().setKeepOnScreenCondition { storyViewModel.uiState.value is StoryUiState.Loading }
        super.onCreate(savedInstanceState)
        // Dibujamos detrás de las barras del sistema, con iconos claros (nuestros fondos son oscuros o intensos).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            OurWrappedTheme {
                OurWrappedApp(viewModel = storyViewModel)
            }
        }
    }
}

package com.ourwrapped

import androidx.compose.foundation.background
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ourwrapped.navigation.AppNavHost
import com.ourwrapped.ui.story.StoryUiState
import com.ourwrapped.ui.story.StoryViewModel
import com.ourwrapped.ui.theme.SlidePalette

/**
 * Composable raíz: carga el contenido y, cuando está listo, muestra la navegación.
 * Las pantallas reciben el contenido como parámetro, así no dependen del ViewModel
 * y son fáciles de previsualizar y probar.
 */
@Composable
fun OurWrappedApp(
    viewModel: StoryViewModel = viewModel(factory = StoryViewModel.Factory),
) {
    // collectAsStateWithLifecycle: convierte el StateFlow en estado de Compose
    // y deja de escuchar cuando la app pasa a segundo plano.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        // La lectura dura milisegundos: mostramos solo el fondo para no "parpadear".
        StoryUiState.Loading -> Box(Modifier.fillMaxSize().background(SlidePalette.VINO.background))
        is StoryUiState.Error -> ContentErrorScreen(state.message)
        is StoryUiState.Ready -> AppNavHost(
            content = state.content,
            storyCompleted = state.storyCompleted,
            onStoryFinished = viewModel::markStoryCompleted,
        )
    }
}

/** Se muestra si story.json falta o tiene un error. Útil mientras editamos el contenido. */
@Composable
private fun ContentErrorScreen(message: String) {
    val palette = SlidePalette.NOCHE
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Algo falló al cargar el contenido", style = MaterialTheme.typography.headlineLarge, color = palette.accent)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = palette.content)
    }
}

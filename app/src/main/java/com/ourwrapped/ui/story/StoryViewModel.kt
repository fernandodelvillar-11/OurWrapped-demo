package com.ourwrapped.ui.story

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ourwrapped.data.ContentRepository
import com.ourwrapped.data.StoryProgressStore
import com.ourwrapped.data.model.StoryContent
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

/** Los tres estados posibles de la app mientras carga el contenido. */
sealed interface StoryUiState {
    data object Loading : StoryUiState
    /** @param storyCompleted si la historia ya se terminó antes (decide si arrancamos en el menú). */
    data class Ready(val content: StoryContent, val storyCompleted: Boolean) : StoryUiState
    data class Error(val message: String) : StoryUiState
}

/**
 * Carga el contenido UNA vez y lo expone a la interfaz.
 * El ViewModel sobrevive a cambios de configuración (p. ej. cambio de idioma
 * o de tamaño de letra), así que no se vuelve a leer el JSON innecesariamente.
 */
class StoryViewModel(
    private val repository: ContentRepository,
    private val progress: StoryProgressStore,
) : ViewModel() {

    // Patrón habitual: una versión modificable privada y una pública de solo lectura.
    private val _uiState = MutableStateFlow<StoryUiState>(StoryUiState.Loading)
    val uiState: StateFlow<StoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = try {
                StoryUiState.Ready(repository.loadStory(), storyCompleted = progress.isCompleted)
            } catch (e: SerializationException) {
                StoryUiState.Error("story.json tiene un error de formato:\n${e.message}")
            } catch (e: IOException) {
                StoryUiState.Error("No se pudo leer story.json:\n${e.message}")
            }
        }
    }

    /**
     * Guarda que la historia se completó. A propósito NO cambia uiState:
     * así la navegación actual no se reinicia; el menú aparecerá al abrir la app la próxima vez.
     */
    fun markStoryCompleted() {
        progress.markCompleted()
    }

    companion object {
        /** Indica a Android cómo construir este ViewModel (con sus dependencias). */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                StoryViewModel(ContentRepository(app), StoryProgressStore(app))
            }
        }
    }
}

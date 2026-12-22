package com.ourwrapped.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ourwrapped.data.model.StoryContent
import com.ourwrapped.ui.story.StoryScreen
import com.ourwrapped.ui.theme.SlidePalette
import kotlinx.serialization.Serializable

// ── Rutas ───────────────────────────────────────────────────────────────
// Cada pantalla es un objeto/clase @Serializable. Navigation las usa como
// "direcciones" con tipos: si una ruta necesita datos (como el id del
// recuerdo), se declaran como propiedades y el compilador verifica que se pasen.

/** El recorrido guiado (todos los capítulos en secuencia). */
@Serializable data object StoryRoute

/** Menú que aparece cuando la historia ya se completó una vez. */
@Serializable data object MenuRoute

/** Detalle de un recuerdo de la línea de tiempo. */
@Serializable data class MemoryRoute(val memoryId: String)

/** Archivo: galería explorable de todas las fotos y videos. */
@Serializable data object ArchiveRoute

// ── Grafo de navegación ─────────────────────────────────────────────────

@Composable
fun AppNavHost(
    content: StoryContent,
    storyCompleted: Boolean,
    onStoryFinished: () -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    // Primera vez: la historia completa. Después: el menú.
    // (startDestination solo se lee al crear el grafo; cambios posteriores no reinician la navegación.)
    val startDestination: Any = if (storyCompleted) MenuRoute else StoryRoute

    NavHost(navController = navController, startDestination = startDestination) {

        composable<StoryRoute> {
            StoryScreen(
                content = content,
                onOpenMemory = { id -> navController.navigate(MemoryRoute(id)) },
                onFinished = onStoryFinished,
                onOpenMenu = {
                    // Si venimos del menú, volvemos a él; si no, lo abrimos quitando la historia de la pila.
                    if (!navController.popBackStack(MenuRoute, inclusive = false)) {
                        navController.navigate(MenuRoute) {
                            popUpTo<StoryRoute> { inclusive = true }
                        }
                    }
                },
            )
        }

        composable<MemoryRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<MemoryRoute>()
            val memory = content.memories.find { it.id == route.memoryId }
            PlaceholderScreen(
                title = memory?.title ?: "Recuerdo no encontrado",
                lines = listOfNotNull(
                    memory?.date,
                    memory?.location,
                    "Fotos y videos: ${memory?.media?.size ?: 0}",
                ),
            ) {
                PlaceholderButton("Volver") { navController.popBackStack() }
            }
        }

        composable<ArchiveRoute> {
            val total = content.archive.size +
                content.memories.sumOf { it.media.size } +
                content.favorites.sumOf { it.media.size }
            PlaceholderScreen(title = "Archivo", lines = listOf("Elementos en total: $total")) {
                PlaceholderButton("Volver") { navController.popBackStack() }
            }
        }

        composable<MenuRoute> {
            PlaceholderScreen(title = "Menú", lines = listOf("Aquí irán: repetir historia, capítulos y archivo.")) {
                PlaceholderButton("Ver la historia otra vez") { navController.navigate(StoryRoute) }
                PlaceholderButton("Abrir archivo") { navController.navigate(ArchiveRoute) }
            }
        }
    }
}

// ── TEMPORAL (hito 2.2) ─────────────────────────────────────────────────
// Pantallas provisionales para probar la navegación. Se irán reemplazando
// por las pantallas reales en la Etapa 3.

@Composable
private fun PlaceholderScreen(
    title: String,
    lines: List<String>,
    actions: @Composable ColumnScope.() -> Unit,
) {
    val palette = SlidePalette.NOCHE
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.displaySmall, color = palette.content)
        lines.forEach { Text(it, style = MaterialTheme.typography.bodyLarge, color = palette.content) }
        Spacer(Modifier.height(12.dp))
        actions()
    }
}

@Composable
private fun PlaceholderButton(label: String, onClick: () -> Unit) {
    Button(onClick = onClick) { Text(label) }
}

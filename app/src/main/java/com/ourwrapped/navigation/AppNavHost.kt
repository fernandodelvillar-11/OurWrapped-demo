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
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = StoryRoute) {

        composable<StoryRoute> {
            PlaceholderScreen(
                title = "Historia",
                lines = listOf(
                    "${content.cover.title} ${content.cover.year}",
                    "Recuerdos: ${content.memories.size}",
                    "Estadísticas: ${content.stats.size}",
                    "Favoritos: ${content.favorites.size}",
                    "Canción: ${content.song.title}",
                ),
            ) {
                content.memories.firstOrNull()?.let { first ->
                    PlaceholderButton("Abrir primer recuerdo") {
                        navController.navigate(MemoryRoute(first.id))
                    }
                }
                PlaceholderButton("Abrir archivo") { navController.navigate(ArchiveRoute) }
                PlaceholderButton("Ir al menú") { navController.navigate(MenuRoute) }
            }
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
                PlaceholderButton("Volver") { navController.popBackStack() }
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

package com.ourwrapped.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ourwrapped.data.model.StoryContent
import com.ourwrapped.ui.gallery.ArchiveScreen
import com.ourwrapped.ui.memory.MemoryDetailScreen
import com.ourwrapped.ui.menu.MenuScreen
import com.ourwrapped.ui.story.Chapter
import com.ourwrapped.ui.story.StoryScreen
import kotlinx.serialization.Serializable

// ── Rutas ───────────────────────────────────────────────────────────────
// Cada pantalla es un objeto/clase @Serializable. Navigation las usa como
// "direcciones" con tipos: si una ruta necesita datos (como el id del
// recuerdo), se declaran como propiedades y el compilador verifica que se pasen.

/**
 * El recorrido guiado (todos los capítulos en secuencia).
 * [startChapter]: nombre del capítulo en el que empezar (p. ej. "LETTER"); null = desde la portada.
 * Se guarda como texto porque las rutas solo admiten tipos simples.
 */
@Serializable data class StoryRoute(val startChapter: String? = null)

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
    val startDestination: Any = if (storyCompleted) MenuRoute else StoryRoute()

    NavHost(navController = navController, startDestination = startDestination) {

        composable<StoryRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<StoryRoute>()
            StoryScreen(
                content = content,
                startChapter = route.startChapter?.let { name -> Chapter.entries.find { it.name == name } },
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
            MemoryDetailScreen(
                memory = content.memories.find { it.id == route.memoryId },
                onBack = { navController.popBackStack() },
            )
        }

        composable<ArchiveRoute> {
            ArchiveScreen(
                content = content,
                onBack = { navController.popBackStack() },
                onOpenMemory = { id -> navController.navigate(MemoryRoute(id)) },
            )
        }

        composable<MenuRoute> {
            MenuScreen(
                content = content,
                onReplay = { navController.navigate(StoryRoute()) },
                onOpenChapter = { chapter -> navController.navigate(StoryRoute(startChapter = chapter.name)) },
                onOpenArchive = { navController.navigate(ArchiveRoute) },
            )
        }
    }
}

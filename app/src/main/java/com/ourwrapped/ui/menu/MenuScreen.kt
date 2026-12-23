package com.ourwrapped.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ourwrapped.R
import com.ourwrapped.data.model.StoryContent
import com.ourwrapped.ui.components.AssetImage
import com.ourwrapped.ui.components.RiseIn
import com.ourwrapped.ui.components.StoryButton
import com.ourwrapped.ui.story.Chapter
import com.ourwrapped.ui.story.buildSlides
import com.ourwrapped.ui.theme.Noche
import com.ourwrapped.ui.theme.SlidePalette

/**
 * Menú: lo que se ve al abrir la app después de haber terminado la historia una vez.
 * Repetir la historia completa, saltar a un capítulo o abrir el archivo.
 */
@Composable
fun MenuScreen(
    content: StoryContent,
    onReplay: () -> Unit,
    onOpenChapter: (Chapter) -> Unit,
    onOpenArchive: () -> Unit,
) {
    val palette = SlidePalette.VINO
    // Solo los capítulos que existen en el contenido (si no hay favoritos, no aparece ese capítulo).
    val chapters = remember(content) {
        buildSlides(content).map { it.chapter }.distinct().filter { it != Chapter.COVER }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        MenuHero(content, palette)

        Column(Modifier.padding(horizontal = 24.dp)) {
            RiseIn(delayMillis = 200) {
                StoryButton(
                    text = stringResource(R.string.menu_replay),
                    palette = palette,
                    onClick = onReplay,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = palette.accent,
                    contentColor = palette.background,
                )
            }

            Spacer(Modifier.height(36.dp))
            Text(
                stringResource(R.string.menu_chapters).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = palette.accent,
            )
            Spacer(Modifier.height(8.dp))
            chapters.forEachIndexed { i, chapter ->
                RiseIn(delayMillis = 300 + i * 60, distance = 16.dp) {
                    ChapterRow(number = i + 1, title = stringResource(chapter.titleRes), color = palette.content) {
                        onOpenChapter(chapter)
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            RiseIn(delayMillis = 300 + chapters.size * 60, distance = 16.dp) {
                ArchiveCard(color = palette.content, accent = palette.accent, onClick = onOpenArchive)
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

/** La foto de portada arriba, fundiéndose con el fondo, con el título encima. */
@Composable
private fun MenuHero(content: StoryContent, palette: SlidePalette) {
    Box(Modifier.fillMaxWidth().height(360.dp)) {
        AssetImage(content.cover.photo, contentDescription = null, modifier = Modifier.fillMaxSize())
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to palette.background.copy(alpha = 0.35f),
                        0.4f to Color.Transparent,
                        1f to palette.background,
                    ),
                ),
        )
        Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 24.dp, vertical = 20.dp)) {
            Text(
                "${stringResource(R.string.cover_kicker)} · ${content.cover.year}".uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = palette.accent,
            )
            Spacer(Modifier.height(6.dp))
            Text(content.cover.title.uppercase(), style = MaterialTheme.typography.displaySmall, color = palette.content)
        }
    }
}

/** "01   Introducción   →" */
@Composable
private fun ChapterRow(number: Int, title: String, color: Color, onClick: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "%02d".format(number),
                style = MaterialTheme.typography.labelLarge,
                color = color.copy(alpha = 0.6f),
                modifier = Modifier.width(44.dp),
            )
            Text(title, style = MaterialTheme.typography.titleLarge, color = color, modifier = Modifier.weight(1f))
            ForwardArrow(color.copy(alpha = 0.7f))
        }
        HorizontalDivider(color = color.copy(alpha = 0.15f))
    }
}

@Composable
private fun ArchiveCard(color: Color, accent: Color, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Noche)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.archive_title), style = MaterialTheme.typography.headlineMedium, color = color)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.menu_archive_hint), style = MaterialTheme.typography.bodyMedium, color = color.copy(alpha = 0.75f))
        }
        ForwardArrow(accent)
    }
}

/** La flecha "volver" reflejada horizontalmente: así no hace falta otro icono. */
@Composable
private fun ForwardArrow(color: Color) {
    Icon(
        painterResource(R.drawable.ic_arrow_back),
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(20.dp).graphicsLayer { scaleX = -1f },
    )
}

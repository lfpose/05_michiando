package cl.pose.michiando.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.pose.michiando.MichiApp
import cl.pose.michiando.ui.screens.AlbumScreen
import cl.pose.michiando.ui.screens.CameraScreen
import cl.pose.michiando.ui.screens.CatScreen
import cl.pose.michiando.ui.screens.CatchScreen
import cl.pose.michiando.ui.screens.GardenScreen
import cl.pose.michiando.ui.screens.MapScreen
import cl.pose.michiando.ui.screens.PhotosScreen
import cl.pose.michiando.ui.screens.ScanScreen

/** Space screens leave at the bottom for the floating tab bar. */
val BottomBarSpace = 98.dp

@Composable
fun MichiRoot(app: MichiApp) {
    val nav = remember { Nav() }
    val repo = app.repo
    val current = nav.current

    BackHandler(enabled = nav.stack.size > 1 || current !is Screen.Garden) { nav.pop() }

    Box(Modifier.fillMaxSize().background(Pal.paper).paperGrain()) {
        AnimatedContent(
            targetState = current,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
            contentKey = { it::class },
            label = "screens",
        ) { s ->
            when (s) {
                is Screen.Garden -> GardenScreen(repo, nav, s.highlight)
                Screen.Album -> AlbumScreen(repo, nav)
                Screen.Map -> MapScreen(repo, nav)
                is Screen.Camera -> CameraScreen(nav, s.targetCatId)
                Screen.Catch -> CatchScreen(repo, nav)
                is Screen.CatProfile -> CatScreen(repo, nav, s.id)
                is Screen.Photos -> PhotosScreen(repo, nav, s.catId, s.index)
                is Screen.Scan -> ScanScreen(repo, nav, s.catId, s.toGarden)
            }
        }

        AnimatedVisibility(
            visible = current.isTab,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            BottomBar(
                selected = when (current) {
                    Screen.Album -> 1
                    Screen.Map -> 2
                    else -> 0
                },
                onTab = { i ->
                    nav.tab(
                        when (i) {
                            1 -> Screen.Album
                            2 -> Screen.Map
                            else -> Screen.Garden()
                        },
                    )
                },
                onCatch = { nav.push(Screen.Camera()) },
            )
        }
    }
}

private val barShape = InkShape(30.dp, seed = 21, wobble = 0.6.dp)
private val fabShape = InkShape(null, seed = 23, wobble = 0.7.dp)

/** Floating hand-inked tab bar: paper pill, ink active tab, ink camera stamp. */
@Composable
private fun BottomBar(selected: Int, onTab: (Int) -> Unit, onCatch: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .inkSurface(barShape, shadowX = 2.dp, shadowY = 2.dp, shadowAlpha = 0.16f)
                .padding(start = 7.dp, end = 7.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SegmentedTabs(listOf("jardín", "álbum", "mapa"), selected, onTab)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(58.dp)
                    .tactile(onCatch, fabShape, fill = Pal.ink),
                contentAlignment = Alignment.Center,
            ) {
                InkIcon(Ic.CAMERA, color = Pal.card, size = 27.dp)
            }
        }
    }
}

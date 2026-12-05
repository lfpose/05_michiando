package cl.pose.michiando.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.pose.michiando.data.CatRepository
import cl.pose.michiando.data.rememberFileBitmap
import cl.pose.michiando.ui.Ic
import cl.pose.michiando.ui.InkIcon
import cl.pose.michiando.ui.Nav
import cl.pose.michiando.ui.Pal
import cl.pose.michiando.ui.RoundIconButton
import cl.pose.michiando.ui.Type
import kotlinx.coroutines.launch

@Composable
fun PhotosScreen(repo: CatRepository, nav: Nav, catId: String, index: Int) {
    val cats by repo.cats.collectAsState()
    val cat = cats.firstOrNull { it.id == catId }
    val photos = cat?.photos?.sortedByDescending { it.takenAt }.orEmpty()
    if (cat == null || photos.isEmpty()) {
        LaunchedEffect(Unit) { nav.pop() }
        return
    }
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(initialPage = index.coerceIn(0, photos.lastIndex)) { photos.size }
    var confirm by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Pal.paper)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(Ic.BACK, { nav.pop() })
            Spacer(Modifier.weight(1f))
            Text("${pager.currentPage + 1} / ${photos.size}", style = Type.mono)
            Spacer(Modifier.weight(1f))
            RoundIconButton(Ic.TRASH, { confirm = true })
        }
        Text(
            cat.name,
            style = Type.hand,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        )
        HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { page ->
            val p = photos[page]
            val img = rememberFileBitmap(repo.file(p.file), 1600)
            Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                Column(
                    Modifier
                        .wrapContentSize()
                        .rotate(if (page % 2 == 0) -1.2f else 1f)
                        .shadow(8.dp, RoundedCornerShape(4.dp))
                        .background(Pal.card)
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (img != null) {
                        Image(img, null, Modifier.weight(1f, fill = false), contentScale = ContentScale.Fit)
                    } else {
                        Spacer(Modifier.weight(1f, fill = false))
                    }
                    Text(
                        "${shortDate(p.takenAt)} · ${timeOfDay(p.takenAt)}",
                        style = Type.handSmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InkIcon(Ic.PIN, size = 14.dp, color = Pal.muted)
                        Spacer(Modifier.width(4.dp))
                        Text(p.place ?: if (p.lat != null) "%.4f, %.4f".format(p.lat, p.lng) else "sin ubicación", style = Type.monoSmall)
                    }
                }
            }
        }
    }

    if (confirm) {
        ConfirmDialog(
            title = "¿borrar esta foto?",
            body = "el michi sigue en tu jardín, solo se va esta foto.",
            confirm = "borrar",
            onDismiss = { confirm = false },
            onConfirm = {
                confirm = false
                val p = photos.getOrNull(pager.currentPage)
                if (p != null) scope.launch { repo.deletePhoto(catId, p.id) }
            },
        )
    }
}

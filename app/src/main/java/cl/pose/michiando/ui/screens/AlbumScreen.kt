package cl.pose.michiando.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.pose.michiando.R
import cl.pose.michiando.art.StickerStyle
import cl.pose.michiando.data.Cat
import cl.pose.michiando.data.CatRepository
import cl.pose.michiando.data.rememberFileBitmap
import cl.pose.michiando.data.rememberSticker
import cl.pose.michiando.ui.BottomBarSpace
import cl.pose.michiando.ui.Card
import cl.pose.michiando.ui.Ic
import cl.pose.michiando.ui.InkIcon
import cl.pose.michiando.ui.Nav
import cl.pose.michiando.ui.Pal
import cl.pose.michiando.ui.Polaroid
import cl.pose.michiando.ui.Screen
import cl.pose.michiando.ui.Type
import cl.pose.michiando.ui.press
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val esCL: Locale = Locale.Builder().setLanguage("es").setRegion("CL").build()

fun shortDate(ms: Long): String {
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    cal.timeInMillis = ms
    val pattern = if (cal.get(Calendar.YEAR) == year) "d MMM" else "d MMM yyyy"
    return SimpleDateFormat(pattern, esCL).format(ms).lowercase().replace(".", "")
}

fun timeOfDay(ms: Long): String = SimpleDateFormat("H:mm", esCL).format(ms)

fun relativeDay(ms: Long): String {
    val days = ((System.currentTimeMillis() - ms) / 86_400_000L).toInt()
    return when {
        days <= 0 -> "hoy"
        days == 1 -> "ayer"
        days < 7 -> "hace $days días"
        else -> shortDate(ms)
    }
}

@Composable
fun AlbumScreen(repo: CatRepository, nav: Nav) {
    val cats by repo.cats.collectAsState()
    val loaded by repo.loaded.collectAsState()
    val sorted = cats.sortedByDescending { it.lastSeen }
    val photoCount = cats.sumOf { it.photos.size }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = BottomBarSpace + 40.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(top = 12.dp, start = 4.dp)) {
                Text("álbum", style = Type.handBig)
                Text(
                    "tu librería de michis callejeros · ${cats.size} ${if (cats.size == 1) "gato" else "gatos"} · $photoCount fotos",
                    style = Type.monoSmall,
                )
            }
        }
        if (loaded && cats.isEmpty()) {
            item { EmptyAlbum() }
        }
        itemsIndexed(sorted, key = { _, c -> c.id }) { i, cat ->
            CatCard(repo, cat, tilt = if (i % 2 == 0) -0.8f else 0.7f) { nav.push(Screen.CatProfile(cat.id)) }
        }
    }
}

@Composable
private fun EmptyAlbum() {
    Column(
        Modifier.fillMaxWidth().padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(painterResource(R.drawable.draw_pol1), null, Modifier.size(64.dp, 82.dp).rotate(-4f))
            Image(painterResource(R.drawable.draw_pol2), null, Modifier.size(64.dp, 82.dp).rotate(3f))
            Image(painterResource(R.drawable.draw_pol4), null, Modifier.size(64.dp, 82.dp).rotate(-2f))
        }
        Spacer(Modifier.height(16.dp))
        Text("aún no hay fotos", style = Type.hand)
        Text("cada gato que atrapes tendrá su ficha aquí", style = Type.monoSmall, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CatCard(repo: CatRepository, cat: Cat, tilt: Float, onClick: () -> Unit) {
    val sticker = rememberSticker(repo, cat, StickerStyle.RISO, 300)
    Box(Modifier.fillMaxWidth().rotate(tilt).press(onClick)) {
        Card(Modifier.fillMaxWidth().padding(top = 18.dp)) {
            Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 18.dp)) {
                Text(shortDate(cat.firstSeen), style = Type.monoSmall)
                Text(
                    cat.name,
                    style = Type.hand.copy(fontSize = 28.sp, lineHeight = 30.sp),
                    modifier = Modifier.padding(end = 92.dp),
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp, end = 92.dp)) {
                    InkIcon(Ic.PIN, size = 14.dp, color = Pal.muted)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        (cat.place ?: "sin ubicación") + " · " + relativeDay(cat.lastSeen),
                        style = Type.monoSmall,
                        maxLines = 1,
                    )
                }
                if (cat.notes.isNotBlank()) {
                    Text(
                        cat.notes,
                        style = Type.mono.copy(fontSize = 13.sp),
                        maxLines = 2,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                if (cat.photos.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        val recent = cat.photos.sortedByDescending { it.takenAt }
                        recent.take(3).forEachIndexed { i, p ->
                            val img = rememberFileBitmap(repo.file(p.file), 360)
                            Polaroid(
                                img,
                                Modifier.width(78.dp),
                                tilt = listOf(-3f, 2f, -1.5f)[i],
                            )
                        }
                        if (recent.size > 3) {
                            Text("+${recent.size - 3}", style = Type.monoBold.copy(color = Pal.muted))
                        }
                    }
                }
            }
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 6.dp, y = 0.dp)
                .size(108.dp)
                .rotate(8f),
        ) {
            if (sticker != null) Image(sticker, null, Modifier.fillMaxSize())
        }
    }
}

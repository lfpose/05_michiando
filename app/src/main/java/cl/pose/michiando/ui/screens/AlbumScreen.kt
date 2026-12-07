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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = BottomBarSpace + 28.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(top = 6.dp, start = 4.dp, bottom = 2.dp)) {
                Text("álbum", style = Type.handBig)
                Text(
                    "tu libreta de michis callejeros · ${cats.size} ${if (cats.size == 1) "gato" else "gatos"} · $photoCount ${if (photoCount == 1) "foto" else "fotos"}",
                    style = Type.monoSmall,
                )
            }
        }
        if (loaded && cats.isEmpty()) {
            item { EmptyAlbum() }
        }
        itemsIndexed(sorted, key = { _, c -> c.id }) { i, cat ->
            CatCard(repo, cat, i) { nav.push(Screen.CatProfile(cat.id)) }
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

/** Compact split card: tilted polaroid left, name + facts right, riso stamp tucked in the corner. */
@Composable
private fun CatCard(repo: CatRepository, cat: Cat, index: Int, onClick: () -> Unit) {
    val sticker = rememberSticker(repo, cat, StickerStyle.RISO, 220)
    val cover = cat.cover
    val photo = cover?.let { rememberFileBitmap(repo.file(it.file), 360) }
    val n = cat.photos.size
    Box(Modifier.fillMaxWidth().press(onClick)) {
        Card(Modifier.fillMaxWidth().padding(top = 8.dp, end = 4.dp)) {
            Row(
                Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Polaroid(
                    photo ?: sticker,
                    Modifier.width(88.dp),
                    tilt = if (index % 2 == 0) -2f else 1.5f,
                    pad = 5.dp,
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        shortDate(cat.firstSeen) + " · $n ${if (n == 1) "foto" else "fotos"}",
                        style = Type.monoSmall,
                        modifier = Modifier.padding(end = 50.dp),
                    )
                    Text(
                        cat.name,
                        style = Type.catName,
                        maxLines = 2,
                        modifier = Modifier.padding(end = 50.dp, top = 1.dp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                        InkIcon(Ic.PIN, size = 13.dp, color = Pal.muted)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            (cat.place ?: "sin ubicación") + " · " + relativeDay(cat.lastSeen),
                            style = Type.monoSmall,
                            maxLines = 1,
                        )
                    }
                    if (cat.notes.isNotBlank()) {
                        Text(
                            cat.notes.lineSequence().joinToString(" ").trim(),
                            style = Type.row,
                            maxLines = 2,
                            modifier = Modifier.padding(top = 5.dp),
                        )
                    }
                }
            }
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(64.dp)
                .rotate(9f),
        ) {
            if (sticker != null) Image(sticker, null, Modifier.fillMaxSize())
        }
    }
}

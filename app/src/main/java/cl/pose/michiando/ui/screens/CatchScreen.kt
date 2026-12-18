package cl.pose.michiando.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.pose.michiando.CatchSession
import cl.pose.michiando.art.Poses
import cl.pose.michiando.art.Riso
import cl.pose.michiando.art.StickerArt
import cl.pose.michiando.art.StickerStyle
import cl.pose.michiando.data.Cat
import cl.pose.michiando.data.CatPhoto
import cl.pose.michiando.data.CatRepository
import cl.pose.michiando.data.Names
import cl.pose.michiando.data.Places
import cl.pose.michiando.data.distanceMeters
import cl.pose.michiando.data.rememberSticker
import cl.pose.michiando.ui.Highlight
import cl.pose.michiando.ui.Ic
import cl.pose.michiando.ui.Ink
import cl.pose.michiando.ui.InkIcon
import cl.pose.michiando.ui.tactile
import cl.pose.michiando.ui.Nav
import cl.pose.michiando.ui.Pal
import cl.pose.michiando.ui.PillButton
import cl.pose.michiando.ui.RoundIconButton
import cl.pose.michiando.ui.Screen
import cl.pose.michiando.ui.SegmentedTabs
import cl.pose.michiando.ui.Type
import cl.pose.michiando.ui.press
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

@Composable
fun CatchScreen(repo: CatRepository, nav: Nav) {
    val pending = remember { CatchSession.pending }
    if (pending == null) {
        LaunchedEffect(Unit) { nav.pop() }
        return
    }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val pose = remember { Poses.byId(pending.poseId) }
    val cats by repo.cats.collectAsState()
    val target = pending.targetCatId?.let { id -> cats.firstOrNull { it.id == id } }

    val newId = remember { CatRepository.newId() }
    var palette by remember { mutableIntStateOf(Random.nextInt(Riso.palettes.size)) }
    var source by remember { mutableStateOf<Bitmap?>(null) }
    var riso by remember { mutableStateOf<Bitmap?>(null) }
    var photoSticker by remember { mutableStateOf<Bitmap?>(null) }
    var showPhoto by remember { mutableStateOf(false) }

    var lat by remember { mutableStateOf(pending.lat) }
    var lng by remember { mutableStateOf(pending.lng) }
    var place by remember { mutableStateOf<String?>(null) }
    var street by remember { mutableStateOf<String?>(null) }
    var locating by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf(Names.generate()) }
    var nameTouched by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf(pending.targetCatId) }
    var saving by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    val develop = remember { Animatable(0f) }

    DisposableEffect(Unit) {
        onDispose { if (!saved) CatchSession.pending = null }
    }

    LaunchedEffect(Unit) {
        val src = withContext(Dispatchers.Default) { StickerArt.extractSource(pending.photo, pending.box, pose) }
        source = src
        photoSticker = withContext(Dispatchers.Default) {
            StickerArt.render(src, pose, StickerStyle.PHOTO, Riso.of(palette), 900)
        }
    }
    LaunchedEffect(source, palette) {
        val src = source ?: return@LaunchedEffect
        riso = withContext(Dispatchers.Default) { StickerArt.render(src, pose, StickerStyle.RISO, Riso.of(palette), 900) }
        if (develop.value == 0f) develop.animateTo(1f, tween(1100))
    }
    LaunchedEffect(Unit) {
        var la = lat
        var ln = lng
        if ((la == null || ln == null) && pending.live) {
            Places.current(ctx)?.let { la = it.lat; ln = it.lng }
        }
        lat = la
        lng = ln
        val a = la
        val b = ln
        if (a != null && b != null) {
            val pn = Places.reverse(ctx, a, b)
            place = pn?.label
            street = pn?.street ?: pn?.area
            if (!nameTouched) name = Names.generate(street = street)
        }
        locating = false
    }

    val candidates = remember(cats, lat, lng) {
        val a = lat
        val b = lng
        if (a != null && b != null) {
            cats.mapNotNull { c ->
                val h = c.home ?: return@mapNotNull null
                val dist = distanceMeters(a, b, h.lat!!, h.lng!!)
                if (dist < 600) c to dist else null
            }.sortedBy { it.second }.map { it.first }
        } else {
            cats.sortedByDescending { it.lastSeen }.take(12)
        }
    }

    fun save(thenScan: Boolean = false) {
        if (saving) return
        saving = true
        scope.launch {
            val photoRel = repo.savePhoto(pending.photo)
            val photo = CatPhoto(
                id = CatRepository.newId(),
                file = photoRel,
                takenAt = pending.takenAt,
                lat = lat,
                lng = lng,
                place = place,
            )
            saved = true
            CatchSession.pending = null
            val existing = chosen
            if (existing != null) {
                repo.update(existing) { it.copy(photos = it.photos + photo) }
                nav.finishCatch(Screen.CatProfile(existing))
                if (thenScan) nav.push(Screen.Scan(existing))
            } else {
                val src = source ?: withContext(Dispatchers.Default) { StickerArt.extractSource(pending.photo, pending.box, pose) }
                val srcRel = repo.saveSource(newId, src)
                repo.upsert(
                    Cat(
                        id = newId,
                        name = name.trim().ifEmpty { Names.generate(street = street) },
                        createdAt = System.currentTimeMillis(),
                        palette = palette,
                        pose = pose.id,
                        source = srcRel,
                        photos = listOf(photo),
                    ),
                )
                if (thenScan) nav.finishCatch(Screen.Scan(newId, toGarden = true))
                else nav.finishCatch(Screen.Garden(highlight = newId))
            }
        }
    }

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
            RoundIconButton(Ic.CLOSE, { nav.pop() })
            Spacer(Modifier.weight(1f))
            Text(
                when {
                    target != null -> "nueva foto"
                    pending.catSeen -> "¡atrapado!"
                    else -> "¿es un michi?"
                },
                style = Type.handBig,
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!pending.catSeen && target == null) {
                Text(
                    "no vi un gato en la foto, pero tú sabes más que yo",
                    style = Type.monoSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp),
                )
            }
            Spacer(Modifier.height(8.dp))

            val shown = if (showPhoto) photoSticker else riso
            Box(
                Modifier
                    .size(290.dp)
                    .press({ if (!showPhoto) palette = (palette + 1) % Riso.palettes.size }),
                contentAlignment = Alignment.Center,
            ) {
                if (shown != null) {
                    Image(
                        shown.asImageBitmap(),
                        null,
                        Modifier
                            .fillMaxSize()
                            .alpha(develop.value)
                            .scale(0.82f + 0.18f * develop.value)
                            .rotate(-4f * develop.value),
                    )
                } else {
                    Text("revelando…", style = Type.hand.copy(color = Pal.muted))
                }
            }
            SegmentedTabs(listOf("riso", "foto"), if (showPhoto) 1 else 0, { showPhoto = it == 1 })
            if (!showPhoto) {
                Text("toca el sticker para cambiar la tinta", style = Type.monoSmall, modifier = Modifier.padding(top = 4.dp))
            }

            Spacer(Modifier.height(18.dp))

            if (chosen == null) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicTextField(
                        value = name,
                        onValueChange = { name = it.lowercase(); nameTouched = true },
                        textStyle = Type.handBig.copy(fontSize = 36.sp, textAlign = TextAlign.Center),
                        cursorBrush = SolidColor(Pal.ink),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    RoundIconButton(Ic.DICE, {
                        name = Names.generate(street = street)
                        nameTouched = false
                    })
                }
            } else {
                val c = cats.firstOrNull { it.id == chosen }
                Text(c?.name ?: "", style = Type.handBig, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp))
            }

            Row(
                Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InkIcon(Ic.PIN, size = 18.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    when {
                        place != null -> place!!
                        lat != null -> "%.4f, %.4f".format(lat, lng)
                        locating -> "ubicando…"
                        else -> "sin ubicación"
                    },
                    style = Type.mono.copy(fontSize = 14.sp),
                )
            }

            if (target == null && candidates.isNotEmpty()) {
                Spacer(Modifier.height(22.dp))
                Text(
                    if (lat != null) "¿ya lo conocías? estos viven cerca" else "¿ya lo conocías?",
                    style = Type.mono.copy(fontSize = 14.sp, color = Pal.muted),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(candidates, key = { it.id }) { c ->
                        KnownCat(repo, c, selected = chosen == c.id) {
                            chosen = if (chosen == c.id) null else c.id
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        Text(
            "guardar y sacar más fotos de este michi →",
            style = Type.mono.copy(fontSize = 14.sp),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 6.dp)
                .tactile({ save(thenScan = true) }, Ink.pill, fill = Pal.card, enabled = !saving && source != null, shadowX = 1.5.dp, shadowY = 1.5.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PillButton("otra vez", { nav.replace(Screen.Camera(pending.targetCatId)) }, filled = false)
            Spacer(Modifier.width(10.dp))
            val c = chosen?.let { id -> cats.firstOrNull { it.id == id } }
            PillButton(
                if (c != null) "agregar a ${c.name.substringBefore(" de ").take(14)}" else "al jardín",
                { save() },
                modifier = Modifier.weight(1f),
                enabled = !saving && source != null,
            )
        }
    }
}

@Composable
private fun KnownCat(repo: CatRepository, cat: Cat, selected: Boolean, onClick: () -> Unit) {
    val sticker = rememberSticker(repo, cat, StickerStyle.RISO, 240)
    Column(
        Modifier
            .width(96.dp)
            .tactile(onClick, Ink.card, fill = if (selected) Pal.lime else Pal.card, shadowX = 2.dp, shadowY = 2.dp, shadowAlpha = Ink.CARD_SHADOW)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(72.dp)) {
            if (sticker != null) Image(sticker, null, Modifier.fillMaxSize())
        }
        Text(cat.name, style = Type.mono.copy(fontSize = 11.sp), maxLines = 2, textAlign = TextAlign.Center)
        if (selected) Highlight("es este", Type.monoSmall.copy(color = Pal.ink), color = Pal.card)
    }
}

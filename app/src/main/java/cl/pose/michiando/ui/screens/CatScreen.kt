package cl.pose.michiando.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import cl.pose.michiando.art.Poses
import cl.pose.michiando.art.Riso
import cl.pose.michiando.art.StickerStyle
import cl.pose.michiando.data.CatPhoto
import cl.pose.michiando.data.CatRepository
import cl.pose.michiando.data.Images
import cl.pose.michiando.data.Names
import cl.pose.michiando.data.Places
import cl.pose.michiando.data.rememberFileBitmap
import cl.pose.michiando.data.rememberSticker
import cl.pose.michiando.ui.Card
import cl.pose.michiando.ui.DottedRule
import cl.pose.michiando.ui.Ink
import cl.pose.michiando.ui.inkSurface
import cl.pose.michiando.ui.Ic
import cl.pose.michiando.ui.Nav
import cl.pose.michiando.ui.Pal
import cl.pose.michiando.ui.InkIcon
import cl.pose.michiando.ui.tactile
import cl.pose.michiando.ui.PillButton
import cl.pose.michiando.ui.Polaroid
import cl.pose.michiando.ui.RoundIconButton
import cl.pose.michiando.ui.Screen
import cl.pose.michiando.ui.SegmentedTabs
import cl.pose.michiando.ui.Type
import cl.pose.michiando.ui.press
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CatScreen(repo: CatRepository, nav: Nav, id: String) {
    val cats by repo.cats.collectAsState()
    val cat = cats.firstOrNull { it.id == id }
    if (cat == null) {
        LaunchedEffect(Unit) { nav.pop() }
        return
    }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var style by remember { mutableStateOf(StickerStyle.RISO) }
    val sticker = rememberSticker(repo, cat, style, 820)
    var editing by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var notes by remember(id) { mutableStateOf(cat.notes) }

    LaunchedEffect(notes) {
        delay(600)
        if (notes != repo.cat(id)?.notes) repo.update(id) { it.copy(notes = notes) }
    }

    val upload = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(30)) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            importing = true
            val added = mutableListOf<CatPhoto>()
            for (u in uris) {
                val img = Images.decodeUri(ctx, u, 2048) ?: continue
                val rel = repo.savePhoto(img.bitmap)
                val a = img.lat
                val b = img.lng
                val place = if (a != null && b != null) Places.reverse(ctx, a, b)?.label else null
                added += CatPhoto(
                    id = CatRepository.newId(),
                    file = rel,
                    takenAt = img.takenAt ?: System.currentTimeMillis(),
                    lat = a,
                    lng = b,
                    place = place,
                )
            }
            if (added.isNotEmpty()) repo.update(id) { it.copy(photos = it.photos + added) }
            importing = false
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Pal.paper)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(bottom = 28.dp),
    ) {
        // sticker avatar with the nav buttons tucked into the top corners
        Box(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 6.dp)) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .size(212.dp)
                    .press({
                        if (style == StickerStyle.RISO) scope.launch { repo.update(id) { it.copy(palette = it.palette + 1) } }
                    }),
                contentAlignment = Alignment.Center,
            ) {
                if (sticker != null) Image(sticker, null, Modifier.fillMaxSize())
            }
            RoundIconButton(Ic.BACK, { nav.pop() }, Modifier.align(Alignment.TopStart))
            RoundIconButton(Ic.TRASH, { confirmDelete = true }, Modifier.align(Alignment.TopEnd))
        }
        Row(Modifier.align(Alignment.CenterHorizontally)) {
            SegmentedTabs(listOf("riso", "foto"), if (style == StickerStyle.PHOTO) 1 else 0, {
                style = if (it == 1) StickerStyle.PHOTO else StickerStyle.RISO
            })
        }

        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(cat.name, style = Type.catName.copy(fontSize = 28.sp, lineHeight = 30.8.sp), modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            RoundIconButton(Ic.PENCIL, { editing = true }, size = 40.dp)
        }

        // id card
        Card(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp)) {
            Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 8.dp)) {
                Text("carnet de michi", style = Type.cardTitle)
                Spacer(Modifier.height(6.dp))
                val facts = listOf(
                    "visto en" to (cat.place ?: "—"),
                    "desde" to shortDate(cat.firstSeen),
                    "última vez" to relativeDay(cat.lastSeen),
                    "avistamientos" to "${cat.photos.size}",
                    "pose" to Poses.byId(cat.pose).label,
                    "tinta" to Riso.of(cat.palette).name,
                )
                facts.forEachIndexed { i, (k, v) ->
                    if (i > 0) DottedRule()
                    Fact(k, v)
                }
            }
        }

        // notes
        Card(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp)) {
            Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp)) {
                Text("notas", style = Type.cardTitle)
                Spacer(Modifier.height(6.dp))
                Box {
                    if (notes.isEmpty()) {
                        Text("le gusta el atún, duerme sobre el auto azul…", style = Type.rowKey)
                    }
                    BasicTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        textStyle = Type.row,
                        cursorBrush = SolidColor(Pal.ink),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 38.dp),
                    )
                }
            }
        }

        // photos
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("fotos", style = Type.hand, modifier = Modifier.weight(1f))
            if (importing) Text("subiendo…", style = Type.monoSmall, modifier = Modifier.padding(end = 8.dp))
            RoundIconButton(Ic.GALLERY, {
                upload.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }, size = 42.dp)
            Spacer(Modifier.width(10.dp))
            RoundIconButton(Ic.CAMERA, { nav.push(Screen.Camera(targetCatId = id)) }, size = 42.dp, filled = true)
        }
        val photos = cat.photos.sortedByDescending { it.takenAt }
        if (photos.isEmpty()) {
            Text(
                "sin fotos todavía",
                style = Type.monoSmall,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        photos.chunked(3).forEachIndexed { row, chunk ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                chunk.forEachIndexed { col, p ->
                    val idx = row * 3 + col
                    val img = rememberFileBitmap(repo.file(p.file), 420)
                    Polaroid(
                        img,
                        Modifier
                            .weight(1f)
                            .press({ nav.push(Screen.Photos(id, idx)) }),
                        caption = shortDate(p.takenAt),
                        tilt = listOf(-2f, 1.5f, -1f, 2.2f)[(idx * 7) % 4],
                    )
                }
                repeat(3 - chunk.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        // extra reference shots for the future 3d model / texture
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp)
                .tactile({ nav.push(Screen.Scan(id)) }, Ink.card, fill = Pal.card, shadowX = 2.dp, shadowY = 2.dp, shadowAlpha = Ink.CARD_SHADOW)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("para el modelo 3d", style = Type.cardTitle)
                Text(
                    if (cat.scans.isEmpty()) "sin fotos extra · saca varias desde distintos ángulos"
                    else "${cat.scans.size} fotos extra guardadas",
                    style = Type.monoSmall,
                )
            }
            InkIcon(Ic.PLUS, size = 22.dp)
        }

        if (cat.located.isNotEmpty()) {
            Text(
                "dónde vive",
                style = Type.hand,
                modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 8.dp),
            )
            // pasted into the notebook: ink frame + hard shadow
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 18.dp)
                    .height(200.dp)
                    .inkSurface(Ink.card, fill = Pal.line)
                    .clip(Ink.card),
            ) {
                OsmMap(
                    pins = cat.located.map { MapPin(it.id, it.lat!!, it.lng!!, null) },
                    modifier = Modifier.fillMaxSize(),
                    interactive = false,
                )
                // let the page scroll over the mini map instead of panning it
                Box(Modifier.fillMaxSize().pointerInput(Unit) {})
            }
        }
    }

    if (editing) {
        NameDialog(
            initial = cat.name,
            street = cat.place,
            onDismiss = { editing = false },
            onSave = { n ->
                editing = false
                scope.launch { repo.update(id) { it.copy(name = n) } }
            },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = "¿soltar a ${cat.name}?",
            body = "se borran su sticker y sus fotos de la app. no hay vuelta atrás.",
            confirm = "soltar",
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                nav.pop()
                scope.launch { repo.deleteCat(id) }
            },
        )
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Text(label, style = Type.rowKey, modifier = Modifier.width(112.dp))
        Text(value, style = Type.row, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun NameDialog(initial: String, street: String?, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    Dialog(onDismissRequest = onDismiss) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(22.dp)) {
                Text("¿cómo se llama?", style = Type.cardTitle)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it.lowercase() },
                        textStyle = Type.handBig.copy(fontSize = 32.sp),
                        cursorBrush = SolidColor(Pal.ink),
                        modifier = Modifier
                            .weight(1f)
                            .inkSurface(Ink.card, fill = Pal.paper, borderWidth = 1.dp, shadowAlpha = 0f)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    RoundIconButton(Ic.DICE, { text = Names.generate(street = street?.substringBefore(",")) }, size = 44.dp)
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton("cancelar", onDismiss, filled = false, height = 48.dp)
                    PillButton("listo", { if (text.isNotBlank()) onSave(text.trim()) }, modifier = Modifier.weight(1f), height = 48.dp)
                }
            }
        }
    }
}

@Composable
fun ConfirmDialog(title: String, body: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(22.dp)) {
                Text(title, style = Type.hand)
                Spacer(Modifier.height(8.dp))
                Text(body, style = Type.mono.copy(fontSize = 14.sp))
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton("no", onDismiss, filled = false, height = 48.dp)
                    PillButton(confirm, onConfirm, modifier = Modifier.weight(1f), height = 48.dp)
                }
            }
        }
    }
}

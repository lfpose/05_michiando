package cl.pose.michiando.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas as ACanvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.res.ResourcesCompat
import cl.pose.michiando.BuildConfig
import cl.pose.michiando.R
import cl.pose.michiando.art.GardenArt
import cl.pose.michiando.art.GardenLayout
import cl.pose.michiando.art.StickerStyle
import cl.pose.michiando.data.CatRepository
import cl.pose.michiando.data.Images
import cl.pose.michiando.ui.BottomBarSpace
import cl.pose.michiando.ui.Card
import cl.pose.michiando.ui.Highlight
import cl.pose.michiando.ui.Nav
import cl.pose.michiando.ui.Pal
import cl.pose.michiando.ui.PillButton
import cl.pose.michiando.ui.Screen
import cl.pose.michiando.ui.SegmentedTabs
import cl.pose.michiando.ui.Type
import cl.pose.michiando.ui.press
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GardenScreen(repo: CatRepository, nav: Nav, highlight: String?) {
    val cats by repo.cats.collectAsState()
    val loaded by repo.loaded.collectAsState()
    val styleName by repo.gardenStyle.collectAsState()
    val style = if (styleName == "foto") StickerStyle.PHOTO else StickerStyle.RISO
    // the 3d garden falls back to the drawn one if the 3d engine can't start on this phone
    var failed3d by remember { mutableStateOf(false) }
    val use3d = styleName == "3d" && !failed3d
    val ctx = LocalContext.current
    val dens = LocalDensity.current
    val d = dens.density
    val scope = rememberCoroutineScope()

    var size by remember { mutableStateOf(IntSize.Zero) }
    var layout by remember { mutableStateOf<GardenLayout?>(null) }
    var bg by remember { mutableStateOf<ImageBitmap?>(null) }
    var about by remember { mutableStateOf(false) }

    val statusTop = WindowInsets.statusBars.getTop(dens).toFloat()
    val navBottom = WindowInsets.navigationBars.getBottom(dens).toFloat()

    LaunchedEffect(size, use3d) {
        if (use3d || size.width <= 0 || size.height <= 0) return@LaunchedEffect
        val fenceTop = statusTop + 58 * d
        val l = GardenArt.layout(size.width, size.height, d, fenceTop, navBottom + BottomBarSpace.value * d + 6 * d)
        layout = l
        bg = withContext(Dispatchers.Default) { GardenArt.render(l, d, fenceTop).asImageBitmap() }
    }

    val spritePx = ((if (cats.size > 14) 78f else if (cats.size > 8) 88f else 100f) * d).toInt()
    val sprites = remember { mutableStateMapOf<String, Bitmap>() }
    LaunchedEffect(cats, style, spritePx, use3d) {
        if (use3d) return@LaunchedEffect
        val ids = cats.map { it.id }.toSet()
        sprites.keys.retainAll(ids)
        for (c in cats) {
            Images.sticker(repo, c, style, spritePx)?.let { sprites[c.id] = it }
        }
    }

    val sim = remember { GardenSim() }
    val currentCats by rememberUpdatedState(cats)
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(layout, use3d) {
        if (use3d) return@LaunchedEffect
        val l = layout ?: return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { t ->
                val dt = if (last == 0L) 0f else min(0.05f, (t - last) / 1e9f)
                last = t
                sim.sync(currentCats.map { it.id }, l, spritePx.toFloat(), highlight)
                sim.step(dt, l, spritePx.toFloat(), d)
                tick = t
            }
        }
    }

    val labelFont = remember { ResourcesCompat.getFont(ctx, R.font.courier_prime_bold) ?: Typeface.MONOSPACE }
    val handFont = remember { ResourcesCompat.getFont(ctx, R.font.covered_by_your_grace) ?: Typeface.DEFAULT }

    Box(Modifier.fillMaxSize()) {
        if (use3d) {
            Garden3D(
                repo = repo,
                cats = cats,
                highlight = highlight,
                topInsetPx = statusTop + 58 * d,
                bottomInsetPx = navBottom + BottomBarSpace.value * d,
                onOpen = { id ->
                    scope.launch {
                        delay(450)
                        nav.push(Screen.CatProfile(id))
                    }
                },
                onFail = { failed3d = true },
            )
        } else Canvas(
            Modifier
                .fillMaxSize()
                .onSizeChanged { size = it }
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val id = sim.hit(pos.x, pos.y, spritePx.toFloat())
                        if (id != null) {
                            sim.poke(id)
                            scope.launch {
                                delay(420)
                                nav.push(Screen.CatProfile(id))
                            }
                        }
                    }
                },
        ) {
            val t = tick
            bg?.let { drawImage(it) }
            val names = currentCats.associate { it.id to it.name }
            drawIntoCanvas { c ->
                sim.draw(c.nativeCanvas, sprites, names, spritePx.toFloat(), density, labelFont, handFont, t)
            }
        }

        // header
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("michiando", style = Type.handBig, modifier = Modifier.press({ about = true }))
            Spacer(Modifier.weight(1f))
            if (cats.isNotEmpty()) {
                Highlight(
                    "${cats.size} ${if (cats.size == 1) "michi" else "michis"}",
                    style = Type.monoBold.copy(fontSize = 18.sp),
                )
            }
        }

        if (loaded && cats.isEmpty()) {
            EmptyGarden(onCatch = { nav.push(Screen.Camera()) })
        }

        if (about) {
            AboutDialog(
                style = styleName,
                onStyle = { repo.setGardenStyle(it) },
                onDismiss = { about = false },
            )
        }
    }
}

@Composable
private fun EmptyGarden(onCatch: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 32.dp, end = 32.dp, bottom = BottomBarSpace),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painterResource(R.drawable.draw_wave), null, Modifier.size(150.dp))
        Spacer(Modifier.height(12.dp))
        Text("tu jardín está vacío", style = Type.hand, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "sal a caminar, encuentra un gato y alinéalo con la silueta para atraparlo.",
            style = Type.mono.copy(color = Pal.muted),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        PillButton("atrapar un michi", onCatch)
    }
}

@Composable
private fun AboutDialog(style: String, onStyle: (String) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("michiando", style = Type.handBig)
                Text("v${BuildConfig.VERSION_NAME}", style = Type.monoSmall)
                Spacer(Modifier.height(18.dp))
                Image(painterResource(R.drawable.draw_quote), null, Modifier.fillMaxWidth())
                Spacer(Modifier.height(20.dp))
                Text("el jardín se ve en", style = Type.mono.copy(fontSize = 14.sp))
                Spacer(Modifier.height(8.dp))
                val looks = listOf("3d", "riso", "foto")
                SegmentedTabs(looks, looks.indexOf(style).coerceAtLeast(0), { onStyle(looks[it]) })
                Spacer(Modifier.height(20.dp))
                Text(
                    "una librería de gatos callejeros. todo queda en tu teléfono.",
                    style = Type.monoSmall,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                PillButton("listo", onDismiss, filled = false, height = 48.dp)
            }
        }
    }
}

// --- simulation ------------------------------------------------------------

private class Walker(val id: String, var x: Float, var y: Float) {
    var tx = x
    var ty = y
    var state = 0 // 0 idle, 1 walking, 2 napping
    var timer = 0f
    var facing = 1f
    var phase = 0f
    var speed = 36f
    var poke = 0f
    var fresh = 0f
}

private class GardenSim {
    private val walkers = LinkedHashMap<String, Walker>()
    private val rnd = Random(System.nanoTime())
    private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x221A1A18 }
    private val dst = RectF()

    fun sync(ids: List<String>, l: GardenLayout, size: Float, highlight: String?) {
        if (walkers.size == ids.size && ids.all { walkers.containsKey(it) }) return
        val keep = ids.toSet()
        walkers.keys.retainAll(keep)
        for (id in ids) {
            if (walkers.containsKey(id)) continue
            val w = if (id == highlight) {
                Walker(id, l.w / 2f, l.walkBottom + size).also {
                    it.fresh = 6f
                    it.state = 1
                    it.tx = l.w / 2f
                    it.ty = l.walkTop + (l.walkBottom - l.walkTop) * 0.45f
                    it.speed = 60f
                }
            } else {
                Walker(id, 0f, 0f).also {
                    pick(it, l, size)
                    it.x = it.tx
                    it.y = it.ty
                    it.timer = rnd.nextFloat() * 4f
                    it.facing = if (rnd.nextBoolean()) 1f else -1f
                }
            }
            walkers[id] = w
        }
    }

    private fun pick(w: Walker, l: GardenLayout, size: Float) {
        val m = size * 0.5f
        repeat(16) {
            val x = m + rnd.nextFloat() * (l.w - 2 * m)
            val y = l.walkTop + size * 0.9f + rnd.nextFloat() * max(1f, l.walkBottom - l.walkTop - size * 0.9f)
            if (l.walkable(x, y, size * 0.45f)) {
                w.tx = x; w.ty = y
                return
            }
        }
        w.tx = l.w / 2f
        w.ty = (l.walkTop + l.walkBottom) / 2f
    }

    fun step(dt: Float, l: GardenLayout, size: Float, density: Float) {
        for (w in walkers.values) {
            w.poke = max(0f, w.poke - dt)
            w.fresh = max(0f, w.fresh - dt)
            if (w.poke > 0f) continue
            when (w.state) {
                1 -> {
                    val dx = w.tx - w.x
                    val dy = w.ty - w.y
                    val dist = hypot(dx, dy)
                    if (dist < 2f) {
                        val nap = rnd.nextFloat() < 0.22f
                        w.state = if (nap) 2 else 0
                        w.timer = if (nap) 7f + rnd.nextFloat() * 10f else 1.5f + rnd.nextFloat() * 4.5f
                    } else {
                        val s = min(dist, w.speed * density * dt)
                        w.x += dx / dist * s
                        w.y += dy / dist * s
                        w.phase += dt * 10f
                        if (abs(dx) > 1f) w.facing = if (dx > 0) 1f else -1f
                    }
                }
                else -> {
                    w.timer -= dt
                    if (w.timer <= 0f) {
                        pick(w, l, size)
                        w.state = 1
                        w.speed = 18f + rnd.nextFloat() * 30f
                    }
                }
            }
        }
    }

    fun poke(id: String) {
        walkers[id]?.let { it.poke = 0.6f; it.state = 0; it.timer = 2f }
    }

    fun hit(x: Float, y: Float, size: Float): String? =
        walkers.values.sortedByDescending { it.y }.firstOrNull {
            val s = size * depth(it)
            abs(x - it.x) < s * 0.45f && y < it.y + s * 0.12f && y > it.y - s * 0.95f
        }?.id

    private fun depth(w: Walker): Float = 0.85f + 0.25f * (w.y / 2400f).coerceIn(0f, 1f)

    fun draw(
        c: ACanvas,
        sprites: Map<String, Bitmap>,
        names: Map<String, String>,
        size: Float,
        density: Float,
        labelFont: Typeface,
        handFont: Typeface,
        t: Long,
    ) {
        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = labelFont; textSize = 11f * density; color = 0xFF1A1A18.toInt(); textAlign = Paint.Align.CENTER
        }
        val halo = Paint(label).apply {
            style = Paint.Style.STROKE; strokeWidth = 4f * density; color = 0xFFF3EFE4.toInt(); strokeJoin = Paint.Join.ROUND
        }
        val hand = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = handFont; textSize = 20f * density; color = 0xFF1A1A18.toInt(); textAlign = Paint.Align.CENTER
        }
        val handHalo = Paint(hand).apply {
            style = Paint.Style.STROKE; strokeWidth = 5f * density; color = 0xFFF3EFE4.toInt(); strokeJoin = Paint.Join.ROUND
        }
        val secs = t / 1e9

        for (w in walkers.values.sortedBy { it.y }) {
            val bmp = sprites[w.id] ?: continue
            val s = size * depth(w)
            val walking = w.state == 1 && w.poke <= 0f
            val hop = when {
                w.poke > 0f -> (sin((0.6f - w.poke) / 0.6f * Math.PI).toFloat()) * 18f * density
                walking -> abs(sin(w.phase)) * 5f * density
                else -> 0f
            }
            val breathe = if (w.state == 2) 1f + 0.025f * sin(secs * 2.2 + w.x).toFloat() else 1f

            c.drawOval(w.x - s * 0.3f, w.y - s * 0.05f, w.x + s * 0.3f, w.y + s * 0.05f, shadow)

            c.save()
            c.translate(w.x, w.y - hop)
            if (walking) c.rotate(sin(w.phase * 0.5f) * 4f)
            c.scale(w.facing, breathe)
            dst.set(-s / 2f, -s * 0.97f, s / 2f, s * 0.03f)
            c.drawBitmap(bmp, null, dst, spritePaint)
            c.restore()

            val name = names[w.id]
            if (name != null) {
                val shown = if (name.length > 22) name.take(21) + "…" else name
                val ly = w.y + 15f * density
                c.drawText(shown, w.x, ly, halo)
                c.drawText(shown, w.x, ly, label)
            }
            val bubble = when {
                w.poke > 0f -> "¡miau!"
                w.fresh > 0f -> "¡nuevo!"
                w.state == 2 -> if ((secs * 0.8 + w.x).toInt() % 2 == 0) "z z" else "z"
                else -> null
            }
            if (bubble != null) {
                val by = w.y - s * 0.98f - hop
                c.drawText(bubble, w.x + s * 0.18f, by, handHalo)
                c.drawText(bubble, w.x + s * 0.18f, by, hand)
            }
        }
    }
}

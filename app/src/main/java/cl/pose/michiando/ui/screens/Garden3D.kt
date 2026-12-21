package cl.pose.michiando.ui.screens

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import android.util.Log
import android.view.TextureView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import cl.pose.michiando.R
import cl.pose.michiando.art.FurPalette
import cl.pose.michiando.data.Cat
import cl.pose.michiando.data.CatRepository
import cl.pose.michiando.data.Images
import cl.pose.michiando.garden3d.CatOnScreen
import cl.pose.michiando.garden3d.GardenScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.min

/** Fur textures survive leaving and re-entering the garden. */
private object FurCache {
    val map = HashMap<String, Bitmap>()
    fun key(c: Cat) = "${c.id}|${c.source}"
}

/**
 * The 3d garden: low-poly diorama with one rigged cat per caught cat, fur coloured from its photo.
 * Drag sideways to turn the garden, pinch to get closer, tap a cat to open it.
 * Calls [onFail] if the 3d engine can't start on this phone, so the caller can fall back to the 2d garden.
 */
@Composable
fun Garden3D(
    repo: CatRepository,
    cats: List<Cat>,
    highlight: String?,
    topInsetPx: Float,
    bottomInsetPx: Float,
    onOpen: (String) -> Unit,
    onFail: () -> Unit,
) {
    val ctx = LocalContext.current
    val d = LocalDensity.current.density
    var scene by remember { mutableStateOf<GardenScene?>(null) }
    var onScreen by remember { mutableStateOf<List<CatOnScreen>>(emptyList()) }
    var viewH by remember { mutableStateOf(1) }
    val currentOnOpen by rememberUpdatedState(onOpen)

    DisposableEffect(Unit) {
        onDispose {
            scene?.destroy()
            scene = null
        }
    }

    // render loop (Choreographer-driven, main thread, which is where Filament wants to be called from)
    LaunchedEffect(scene) {
        val s = scene ?: return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { t ->
                val dt = if (last == 0L) 0f else min(0.05f, (t - last) / 1e9f)
                last = t
                s.topInset = topInsetPx / viewH
                s.bottomInset = bottomInsetPx / viewH
                onScreen = try {
                    s.frame(t, dt)
                } catch (e: Exception) {
                    Log.e("michiando", "::garden3d frame failed", e)
                    emptyList()
                }
            }
        }
    }

    // keep the garden's cats in sync with the collection
    LaunchedEffect(scene, cats) {
        val s = scene ?: return@LaunchedEffect
        val ids = cats.map { it.id }.toSet()
        for (id in s.catIds.toList()) if (id !in ids) s.removeCat(id)
        for (c in cats) {
            if (c.id in s.catIds) continue
            val key = FurCache.key(c)
            val fur = FurCache.map[key] ?: withContext(Dispatchers.Default) {
                try {
                    val src = c.source?.let { Images.file(repo.file(it), 512) }
                    val pal = src?.let { FurPalette.fromSource(it) }
                    pal?.recolor(s.catTemplate)
                } catch (e: Exception) {
                    Log.e("michiando", "::fur failed for ${c.id}", e)
                    null
                }
            }?.also { FurCache.map[key] = it }
            if (scene !== s) return@LaunchedEffect
            try {
                s.addCat(c.id, fur, fresh = c.id == highlight)
            } catch (e: Exception) {
                Log.e("michiando", "::add cat failed", e)
            }
        }
    }

    val labelFont = remember { ResourcesCompat.getFont(ctx, R.font.courier_prime_bold) ?: Typeface.MONOSPACE }
    val handFont = remember { ResourcesCompat.getFont(ctx, R.font.covered_by_your_grace) ?: Typeface.DEFAULT }
    val label = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = labelFont; textSize = 11f * d; color = 0xFF1A1A18.toInt(); textAlign = Paint.Align.CENTER
        }
    }
    val halo = remember {
        Paint(label).apply { style = Paint.Style.STROKE; strokeWidth = 4f * d; color = 0xFFF3EFE4.toInt(); strokeJoin = Paint.Join.ROUND }
    }
    val hand = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = handFont; textSize = 20f * d; color = 0xFF1A1A18.toInt(); textAlign = Paint.Align.CENTER
        }
    }
    val handHalo = remember {
        Paint(hand).apply { style = Paint.Style.STROKE; strokeWidth = 5f * d; color = 0xFFF3EFE4.toInt(); strokeJoin = Paint.Join.ROUND }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { c ->
                TextureView(c).also { tv ->
                    try {
                        val s = GardenScene(c)
                        s.attach(tv)
                        scene = s
                    } catch (e: Throwable) {
                        Log.e("michiando", "::garden3d init failed", e)
                        onFail()
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        val names = remember(cats) { cats.associate { it.id to it.name } }
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scene?.let {
                            it.yaw -= pan.x * 0.22f
                            if (zoom != 1f) it.zoom = it.zoom / zoom
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val hit = onScreen
                            .filter {
                                abs(pos.x - it.x) < 34 * d &&
                                    pos.y < it.y + 14 * d &&
                                    pos.y > min(it.headY, it.y - 30 * d) - 14 * d
                            }
                            .maxByOrNull { it.y }
                        if (hit != null) {
                            scene?.poke(hit.id)
                            currentOnOpen(hit.id)
                        }
                    }
                },
        ) {
            viewH = size.height.toInt().coerceAtLeast(1)
            drawIntoCanvas { cv ->
                val nc = cv.nativeCanvas
                for (o in onScreen.sortedBy { it.y }) {
                    val name = names[o.id] ?: continue
                    val shown = if (name.length > 22) name.take(21) + "…" else name
                    val ly = o.y + 16f * d
                    nc.drawText(shown, o.x, ly, halo)
                    nc.drawText(shown, o.x, ly, label)
                    o.bubble?.let { b ->
                        val by = o.headY - 6f * d
                        nc.drawText(b, o.x + 18f * d, by, handHalo)
                        nc.drawText(b, o.x + 18f * d, by, hand)
                    }
                }
            }
        }
    }
}

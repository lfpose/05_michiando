package cl.pose.michiando.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import cl.pose.michiando.art.Sketch
import cl.pose.michiando.art.StickerStyle
import cl.pose.michiando.data.CatRepository
import cl.pose.michiando.data.Images
import cl.pose.michiando.data.Places
import cl.pose.michiando.ui.BottomBarSpace
import cl.pose.michiando.ui.Card
import cl.pose.michiando.ui.Ic
import cl.pose.michiando.ui.Nav
import cl.pose.michiando.ui.RoundIconButton
import cl.pose.michiando.ui.Screen
import cl.pose.michiando.ui.Type
import kotlinx.coroutines.launch
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

data class MapPin(val id: String, val lat: Double, val lng: Double, val icon: Bitmap?)

private val SANTIAGO = GeoPoint(-33.4489, -70.6693)

@Composable
fun MapScreen(repo: CatRepository, nav: Nav) {
    val cats by repo.cats.collectAsState()
    val ctx = LocalContext.current
    val d = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val icons = remember { mutableStateMapOf<String, Bitmap>() }
    var me by remember { mutableStateOf<GeoPoint?>(null) }
    var recenter by remember { mutableStateOf(0) }

    LaunchedEffect(cats) {
        for (c in cats) {
            if (c.home == null) continue
            Images.sticker(repo, c, StickerStyle.RISO, (64 * d).toInt())?.let { icons[c.id] = it }
        }
    }

    val pins = cats.mapNotNull { c ->
        val h = c.home ?: return@mapNotNull null
        MapPin(c.id, h.lat!!, h.lng!!, icons[c.id])
    }
    val located = pins.size

    Box(Modifier.fillMaxSize()) {
        OsmMap(
            pins = pins,
            modifier = Modifier.fillMaxSize(),
            interactive = true,
            me = me,
            recenter = recenter,
            onPin = { nav.push(Screen.CatProfile(it)) },
        )

        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(radius = 26.dp) {
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                        Text("mapa de michis", style = Type.hand.copy(fontSize = 26.sp))
                        Text(
                            when {
                                cats.isEmpty() -> "todavía no atrapas ninguno"
                                located == 0 -> "ningún michi tiene ubicación"
                                else -> "$located ${if (located == 1) "michi ubicado" else "michis ubicados"}"
                            },
                            style = Type.monoSmall,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                RoundIconButton(Ic.TARGET, {
                    scope.launch {
                        Places.current(ctx)?.let { me = GeoPoint(it.lat, it.lng) }
                        recenter++
                    }
                })
            }
        }

        Text(
            "© openstreetmap contributors",
            style = Type.monoSmall.copy(fontSize = 10.sp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 12.dp, bottom = BottomBarSpace),
        )
    }
}

/** OpenStreetMap with warm, faded tiles so it sits on the paper palette. */
@Composable
fun OsmMap(
    pins: List<MapPin>,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    me: GeoPoint? = null,
    recenter: Int = 0,
    onPin: (String) -> Unit = {},
) {
    val ctx = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val d = LocalDensity.current.density
    val map = remember {
        MapView(ctx).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            isTilesScaledToDpi = true
            minZoomLevel = 4.0
            maxZoomLevel = 20.0
            overlayManager.tilesOverlay.setColorFilter(paperFilter())
            overlayManager.tilesOverlay.setLoadingBackgroundColor(0xFFF3EFE4.toInt())
            overlayManager.tilesOverlay.setLoadingLineColor(0xFFE6DECF.toInt())
            controller.setZoom(14.0)
            controller.setCenter(SANTIAGO)
        }
    }
    var framed by remember { mutableStateOf(false) }

    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_RESUME -> map.onResume()
                Lifecycle.Event.ON_PAUSE -> map.onPause()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(obs)
        onDispose {
            owner.lifecycle.removeObserver(obs)
            map.onPause()
            map.onDetach()
        }
    }

    // frame the pins once they arrive
    LaunchedEffect(pins.size, recenter) {
        if (recenter > 0 && me != null) {
            map.controller.animateTo(me, 16.5, 600L)
            return@LaunchedEffect
        }
        if (framed && recenter == 0) return@LaunchedEffect
        when {
            pins.size == 1 -> {
                map.controller.setZoom(16.5)
                map.controller.setCenter(GeoPoint(pins[0].lat, pins[0].lng))
                framed = true
            }
            pins.size > 1 -> {
                val box = BoundingBox.fromGeoPoints(pins.map { GeoPoint(it.lat, it.lng) })
                map.post {
                    try {
                        map.zoomToBoundingBox(box.increaseByScale(1.35f), false, (48 * d).toInt())
                    } catch (_: Exception) {
                    }
                }
                framed = true
            }
        }
    }

    AndroidView(
        factory = { map },
        modifier = modifier,
        update = { mv ->
            mv.setMultiTouchControls(interactive)
            mv.overlays.removeAll { it is Marker }
            pins.forEach { pin ->
                val m = Marker(mv).apply {
                    position = GeoPoint(pin.lat, pin.lng)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = BitmapDrawable(mv.resources, pin.icon ?: dot(d))
                    setOnMarkerClickListener { _, _ ->
                        onPin(pin.id)
                        true
                    }
                }
                mv.overlays.add(m)
            }
            me?.let { p ->
                val m = Marker(mv).apply {
                    position = p
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = BitmapDrawable(mv.resources, meDot(d))
                }
                mv.overlays.add(m)
            }
            mv.invalidate()
        },
    )
}

private fun paperFilter(): ColorMatrixColorFilter {
    // desaturate, then tint toward warm paper
    val gray = ColorMatrix().apply { setSaturation(0.12f) }
    val warm = ColorMatrix(
        floatArrayOf(
            0.86f, 0f, 0f, 0f, 34f,
            0f, 0.83f, 0f, 0f, 30f,
            0f, 0f, 0.76f, 0f, 24f,
            0f, 0f, 0f, 1f, 0f,
        ),
    )
    gray.postConcat(warm)
    return ColorMatrixColorFilter(gray)
}

private fun dot(d: Float): Bitmap {
    val s = (26 * d).toInt()
    val b = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
    val c = Canvas(b)
    c.drawCircle(s / 2f, s / 2f, s * 0.36f, Sketch.fill(0xFFD9E88C.toInt()))
    c.drawCircle(s / 2f, s / 2f, s * 0.36f, Sketch.ink(0xFF1A1A18.toInt(), 2f * d))
    return b
}

private fun meDot(d: Float): Bitmap {
    val s = (22 * d).toInt()
    val b = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
    val c = Canvas(b)
    c.drawCircle(s / 2f, s / 2f, s * 0.4f, Sketch.fill(0xFFD85A6A.toInt()))
    c.drawCircle(s / 2f, s / 2f, s * 0.4f, Sketch.ink(0xFFFAF7F0.toInt(), 2.5f * d))
    return b
}


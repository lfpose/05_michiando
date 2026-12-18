package cl.pose.michiando.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.os.SystemClock
import android.util.Log
import android.util.Size
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import cl.pose.michiando.CatchSession
import cl.pose.michiando.PendingCatch
import cl.pose.michiando.art.Pose
import cl.pose.michiando.art.Poses
import cl.pose.michiando.art.Sketch
import cl.pose.michiando.data.Images
import cl.pose.michiando.data.PickedImage
import cl.pose.michiando.data.Places
import cl.pose.michiando.data.Spot
import cl.pose.michiando.ui.Highlight
import cl.pose.michiando.ui.Ic
import cl.pose.michiando.ui.Ink
import cl.pose.michiando.ui.InkIcon
import cl.pose.michiando.ui.InkShape
import cl.pose.michiando.ui.inkSurface
import cl.pose.michiando.ui.tactile
import cl.pose.michiando.ui.Nav
import cl.pose.michiando.ui.Pal
import cl.pose.michiando.ui.RoundIconButton
import cl.pose.michiando.ui.Screen
import cl.pose.michiando.ui.Type
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import kotlin.math.max
import kotlin.math.min

private val shutterShape = InkShape(null, seed = 41, wobble = 0.8.dp)
private val shutterInner = InkShape(null, seed = 43, wobble = 0.6.dp)
private val chipShape = InkShape(null, seed = 45, wobble = 0.6.dp)

/** Last silhouette picked, so the next catch starts on it. */
private var lastPoseIdx = 0

private val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }

@Composable
fun CameraScreen(nav: Nav, targetCatId: String?) {
    val ctx = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    fun has(p: String) = ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED

    var camGranted by remember { mutableStateOf(has(Manifest.permission.CAMERA)) }
    var asked by remember { mutableStateOf(false) }
    var locTick by remember { mutableIntStateOf(0) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        camGranted = has(Manifest.permission.CAMERA)
        asked = true
        locTick++
    }
    LaunchedEffect(Unit) {
        val need = listOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            .filterNot { has(it) }
        if (need.isNotEmpty()) permLauncher.launch(need.toTypedArray()) else asked = true
    }

    // warm up location while the user frames the cat
    var spot by remember { mutableStateOf<Spot?>(null) }
    var locating by remember { mutableStateOf(false) }
    LaunchedEffect(locTick) {
        if (Places.hasLocationPermission(ctx)) {
            locating = true
            spot = Places.current(ctx) ?: spot
            locating = false
        }
    }

    var poseIdx by rememberSaveable { mutableIntStateOf(lastPoseIdx) }
    val pose = Poses.all[poseIdx.coerceIn(0, Poses.all.lastIndex)]
    // camera zoom (pinch). the silhouette keeps its size; you zoom the world instead.
    var zoom by remember { mutableFloatStateOf(1f) }
    var center by remember { mutableStateOf(Offset(0.5f, 0.52f)) }
    var scaleFrac by remember { mutableFloatStateOf(0.74f) }
    var variant by remember { mutableIntStateOf(0) }
    var nowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var seenAt by remember { mutableLongStateOf(0L) }
    val catVisible = nowMs - seenAt < 1500

    // hand-drawn "line boil" + clock for detection fade
    LaunchedEffect(Unit) {
        while (true) {
            delay(240)
            variant = (variant + 1) % 3
            nowMs = SystemClock.elapsedRealtime()
        }
    }

    var picked by remember { mutableStateOf<PickedImage?>(null) }
    var busy by remember { mutableStateOf(false) }
    var frameSize by remember { mutableStateOf(IntSize.Zero) }
    val flash = remember { Animatable(0f) }

    val labeler = remember {
        ImageLabeling.getClient(ImageLabelerOptions.Builder().setConfidenceThreshold(0.4f).build())
    }
    fun isCat(labels: List<com.google.mlkit.vision.label.ImageLabel>): Boolean =
        labels.any { it.text.equals("Cat", ignoreCase = true) && it.confidence >= 0.5f }

    val pickLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val img = Images.decodeUri(ctx, uri, 2048)
                if (img == null) {
                    Toast.makeText(ctx, "no pude abrir esa foto", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                picked = img
                seenAt = 0L
                labeler.process(InputImage.fromBitmap(img.bitmap, 0))
                    .addOnSuccessListener { labels -> if (isCat(labels)) seenAt = Long.MAX_VALUE / 2 }
            }
        }
    }

    val camController = remember {
        LifecycleCameraController(ctx).apply {
            setCameraSelector(CameraSelector.DEFAULT_BACK_CAMERA)
            setEnabledUseCases(CameraController.IMAGE_CAPTURE or CameraController.IMAGE_ANALYSIS)
            val ratio = AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY
            setPreviewResolutionSelector(ResolutionSelector.Builder().setAspectRatioStrategy(ratio).build())
            setImageCaptureResolutionSelector(
                ResolutionSelector.Builder()
                    .setAspectRatioStrategy(ratio)
                    .setResolutionStrategy(ResolutionStrategy(Size(2048, 1536), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
                    .build(),
            )
            setImageAnalysisResolutionSelector(
                ResolutionSelector.Builder()
                    .setAspectRatioStrategy(ratio)
                    .setResolutionStrategy(ResolutionStrategy(Size(640, 480), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
                    .build(),
            )
            setImageAnalysisBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            setImageCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            setPinchToZoomEnabled(false)
        }
    }

    fun setZoom(z: Float) {
        val st = camController.zoomState.value
        val lo = st?.minZoomRatio ?: 1f
        val hi = min(st?.maxZoomRatio ?: 1f, 10f)
        val next = z.coerceIn(lo, max(lo, hi))
        zoom = next
        camController.setZoomRatio(next)
    }

    DisposableEffect(camGranted, owner) {
        if (camGranted) {
            try {
                camController.bindToLifecycle(owner)
            } catch (e: Exception) {
                Log.e("michiando", "::camera bind failed", e)
            }
        }
        onDispose { camController.unbind() }
    }

    DisposableEffect(Unit) {
        val executor = Executors.newSingleThreadExecutor()
        var last = 0L
        camController.setImageAnalysisAnalyzer(executor) { proxy: ImageProxy ->
            val now = SystemClock.elapsedRealtime()
            val media = proxy.image
            if (now - last < 400 || media == null) {
                proxy.close()
            } else {
                last = now
                val input = InputImage.fromMediaImage(media, proxy.imageInfo.rotationDegrees)
                labeler.process(input)
                    .addOnSuccessListener { labels -> if (isCat(labels)) seenAt = SystemClock.elapsedRealtime() }
                    .addOnCompleteListener { proxy.close() }
            }
        }
        onDispose {
            camController.clearImageAnalysisAnalyzer()
            executor.shutdown()
            labeler.close()
        }
    }

    fun boxInFrame(): RectF {
        val w = frameSize.width.toFloat()
        val h = frameSize.height.toFloat()
        val side = scaleFrac * w
        val cx = center.x * w
        val cy = center.y * h
        return RectF(cx - side / 2f, cy - side / 2f, cx + side / 2f, cy + side / 2f)
    }

    fun finish(photo: Bitmap, takenAt: Long, lat: Double?, lng: Double?, live: Boolean) {
        val box = mapFillCenter(boxInFrame(), frameSize, photo.width, photo.height)
        CatchSession.pending = PendingCatch(
            photo = photo,
            box = box,
            poseId = pose.id,
            takenAt = takenAt,
            lat = lat,
            lng = lng,
            catSeen = catVisible,
            targetCatId = targetCatId,
            live = live,
        )
        nav.replace(Screen.Catch)
    }

    fun shoot() {
        if (busy || frameSize.width == 0) return
        val p = picked
        if (p != null) {
            busy = true
            finish(p.bitmap, p.takenAt ?: System.currentTimeMillis(), p.lat, p.lng, live = false)
            return
        }
        if (!camGranted) {
            permLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            return
        }
        busy = true
        scope.launch {
            flash.snapTo(1f)
            flash.animateTo(0f, tween(380))
        }
        camController.takePicture(
            ContextCompat.getMainExecutor(ctx),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    scope.launch {
                        val bmp = withContext(Dispatchers.Default) {
                            try {
                                proxyToBitmap(image)
                            } catch (e: Exception) {
                                Log.e("michiando", "::capture decode failed", e)
                                null
                            } finally {
                                image.close()
                            }
                        }
                        if (bmp == null) {
                            busy = false
                            Toast.makeText(ctx, "la foto salió mal, intenta otra vez", Toast.LENGTH_SHORT).show()
                        } else {
                            finish(bmp, System.currentTimeMillis(), spot?.lat, spot?.lng, live = true)
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e("michiando", "::capture failed", exception)
                    busy = false
                    Toast.makeText(ctx, "no pude sacar la foto", Toast.LENGTH_SHORT).show()
                }
            },
        )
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
            Text(if (targetCatId != null) "otra foto" else "atrapa un michi", style = Type.hand)
            Spacer(Modifier.weight(1f))
            RoundIconButton(if (picked != null) Ic.CAMERA else Ic.GALLERY, {
                if (picked != null) {
                    picked = null
                    seenAt = 0L
                } else {
                    pickLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            })
        }

        // shape picker lives up here, far from the shutter, so aiming thumbs can't hit it
        val poseList = rememberLazyListState(initialFirstVisibleItemIndex = max(0, poseIdx - 1))
        LazyRow(
            Modifier.fillMaxWidth().padding(bottom = 8.dp),
            state = poseList,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(Poses.all) { i, p ->
                PoseChip(p, selected = i == poseIdx, onClick = { poseIdx = i; lastPoseIdx = i })
            }
        }

        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            val captionH = 46.dp
            val pad = 12.dp
            val fw = min(maxWidth.value - pad.value * 2, (maxHeight.value - captionH.value - pad.value * 2) * 3f / 4f).dp
            val fh = fw * (4f / 3f)
            Column(
                Modifier
                    .inkSurface(Ink.photo, shadowX = 2.dp, shadowY = 3.dp, shadowAlpha = Ink.PRESS_SHADOW)
                    .padding(start = pad, end = pad, top = pad),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(fw, fh)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Pal.ink)
                        .onSizeChanged { frameSize = it },
                ) {
                    val pk = picked
                    when {
                        pk != null -> Image(pk.bitmap.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        camGranted -> AndroidView(
                            factory = { c ->
                                PreviewView(c).apply {
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                    this.controller = camController
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                        asked -> Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "necesito la cámara para atrapar michis",
                                style = Type.mono.copy(color = Pal.card),
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                "dar permiso",
                                style = Type.monoBold.copy(color = Pal.ink),
                                modifier = Modifier
                                    .tactile({ permLauncher.launch(arrayOf(Manifest.permission.CAMERA)) }, Ink.pill, fill = Pal.lime)
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                            )
                        }
                    }

                    Canvas(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, pinch, _ ->
                                    val w = size.width.toFloat()
                                    val h = size.height.toFloat()
                                    if (pinch != 1f) {
                                        // live camera: pinch zooms the lens. gallery photo: no lens, so pinch sizes the silhouette.
                                        if (picked == null && camGranted) setZoom(zoom * pinch)
                                        else scaleFrac = (scaleFrac * pinch).coerceIn(0.25f, 1.15f)
                                    }
                                    center = Offset(
                                        (center.x + pan.x / w).coerceIn(0.08f, 0.92f),
                                        (center.y + pan.y / h).coerceIn(0.08f, 0.92f),
                                    )
                                }
                            },
                    ) {
                        val w = size.width
                        val h = size.height
                        val side = scaleFrac * w
                        val box = RectF(center.x * w - side / 2f, center.y * h - side / 2f, center.x * w + side / 2f, center.y * h + side / 2f)
                        val (fillN, strokeN, detN) = pose.sketch(variant)
                        val fill = Pose.transformed(fillN, box)
                        val stroke = Pose.transformed(strokeN, box)
                        val det = Pose.transformed(detN, box)
                        val line = if (catVisible) Pal.lime.toArgb() else Pal.card.toArgb()
                        drawIntoCanvas { cv ->
                            val nc = cv.nativeCanvas
                            val l1 = nc.saveLayer(0f, 0f, w, h, null)
                            nc.drawColor(if (catVisible) 0x40303A00 else 0x66000000)
                            nc.drawPath(fill, clearPaint)
                            nc.restoreToCount(l1)
                            val l2 = nc.saveLayer(0f, 0f, w, h, null)
                            nc.drawPath(stroke, Sketch.ink(line, 7f * density))
                            nc.drawPath(fill, clearPaint)
                            nc.restoreToCount(l2)
                            nc.drawPath(det, Sketch.ink((line and 0x00FFFFFF) or (0xCC shl 24), 2.2f * density))
                        }
                        if (flash.value > 0f) drawRect(Color.White.copy(alpha = flash.value))
                    }

                    if (picked == null && camGranted) {
                        Text(
                            if (zoom < 1.05f) "1×" else "%.1f×".format(zoom),
                            style = Type.monoBold.copy(fontSize = 13.sp, color = Pal.ink),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .tactile({ setZoom(if (zoom < 1.5f) 2f else 1f) }, chipShape, fill = if (zoom > 1.05f) Pal.lime else Pal.card, shadowX = 1.dp, shadowY = 1.dp)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
                Box(Modifier.height(captionH), contentAlignment = Alignment.Center) {
                    when {
                        catVisible -> Highlight("¡michi a la vista!", Type.handSmall)
                        picked != null -> Text("foto de la galería · alinea la silueta", style = Type.monoSmall)
                        else -> Text("arrastra la silueta · pellizca para acercar", style = Type.monoSmall)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                InkIcon(Ic.PIN, size = 18.dp, color = if (spot != null || picked?.lat != null) Pal.ink else Pal.muted)
                Spacer(Modifier.width(6.dp))
                Text(
                    when {
                        picked != null -> if (picked?.lat != null) "con ubicación" else "sin ubicación"
                        spot != null -> "ubicación lista"
                        locating -> "ubicando…"
                        else -> "sin ubicación"
                    },
                    style = Type.monoSmall,
                )
            }
            Box(
                Modifier
                    .size(76.dp)
                    .tactile({ shoot() }, shutterShape, fill = Pal.ink, enabled = !busy),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(58.dp)
                        .inkSurface(shutterInner, fill = if (catVisible) Pal.lime else Pal.card, border = null, shadowAlpha = 0f),
                )
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun PoseChip(pose: Pose, selected: Boolean, onClick: () -> Unit) {
    val fg = if (selected) Pal.card else Pal.ink
    Row(
        Modifier
            .tactile(onClick, chipShape, fill = if (selected) Pal.ink else Pal.card, shadowX = 1.5.dp, shadowY = 1.5.dp)
            .padding(start = 10.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(30.dp)) {
            val r = RectF(0f, 0f, size.width, size.height)
            val p = Pose.transformed(pose.sketch(0).second, r)
            drawIntoCanvas { it.nativeCanvas.drawPath(p, Sketch.ink(fg.toArgb(), 1.6f * density)) }
        }
        Spacer(Modifier.width(6.dp))
        Text(pose.label, style = Type.mono.copy(fontSize = 14.sp, color = fg))
    }
}

/** View rect -> image pixels, for an image shown with FILL_CENTER / ContentScale.Crop. */
private fun mapFillCenter(r: RectF, view: IntSize, iw: Int, ih: Int): RectF {
    val vw = view.width.toFloat()
    val vh = view.height.toFloat()
    val s = max(vw / iw, vh / ih)
    val ox = (vw - iw * s) / 2f
    val oy = (vh - ih * s) / 2f
    return RectF((r.left - ox) / s, (r.top - oy) / s, (r.right - ox) / s, (r.bottom - oy) / s)
}

internal fun proxyToBitmap(image: ImageProxy, maxSide: Int = 2048): Bitmap {
    val raw = image.toBitmap()
    val crop = image.cropRect
    val cropped = if (
        crop.width() > 0 && crop.height() > 0 &&
        (crop.width() < raw.width || crop.height() < raw.height) &&
        crop.right <= raw.width && crop.bottom <= raw.height
    ) {
        Bitmap.createBitmap(raw, crop.left, crop.top, crop.width(), crop.height())
    } else {
        raw
    }
    val k = min(1f, maxSide.toFloat() / max(cropped.width, cropped.height))
    val m = Matrix().apply {
        postScale(k, k)
        postRotate(image.imageInfo.rotationDegrees.toFloat())
    }
    return Bitmap.createBitmap(cropped, 0, 0, cropped.width, cropped.height, m, true)
}

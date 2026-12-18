package cl.pose.michiando.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.util.Size
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import cl.pose.michiando.data.CatPhoto
import cl.pose.michiando.data.CatRepository
import cl.pose.michiando.data.Places
import cl.pose.michiando.data.Spot
import cl.pose.michiando.data.rememberFileBitmap
import cl.pose.michiando.ui.Highlight
import cl.pose.michiando.ui.Ic
import cl.pose.michiando.ui.Ink
import cl.pose.michiando.ui.InkShape
import cl.pose.michiando.ui.Nav
import cl.pose.michiando.ui.Pal
import cl.pose.michiando.ui.PillButton
import cl.pose.michiando.ui.RoundIconButton
import cl.pose.michiando.ui.Screen
import cl.pose.michiando.ui.Type
import cl.pose.michiando.ui.inkSurface
import cl.pose.michiando.ui.tactile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val scanShutter = InkShape(null, seed = 51, wobble = 0.8.dp)
private val scanShutterInner = InkShape(null, seed = 53, wobble = 0.6.dp)

/** Angles worth covering for a future 3d model / texture of the cat. Cycles as you shoot. */
private val angles = listOf(
    "de frente",
    "de lado",
    "del otro lado",
    "de atrás",
    "desde arriba",
    "la carita de cerca",
    "el pelaje de cerca",
    "las patitas",
    "la cola",
)

/**
 * Optional step after a catch: plain camera (no silhouette) to stack up extra shots of the same
 * cat from different angles. Saved to [cl.pose.michiando.data.Cat.scans], at higher resolution
 * than album photos, for a future texturing / modelling pass.
 */
@Composable
fun ScanScreen(repo: CatRepository, nav: Nav, catId: String, toGarden: Boolean) {
    val ctx = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val cats by repo.cats.collectAsState()
    val cat = cats.firstOrNull { it.id == catId }

    fun done() {
        if (toGarden) nav.tab(Screen.Garden(highlight = catId)) else nav.pop()
    }

    var camGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { camGranted = it }
    LaunchedEffect(Unit) { if (!camGranted) permLauncher.launch(Manifest.permission.CAMERA) }

    var spot by remember { mutableStateOf<Spot?>(null) }
    LaunchedEffect(Unit) { spot = Places.current(ctx) }

    var shotsNow by remember { mutableIntStateOf(0) }
    var capturing by remember { mutableStateOf(false) }
    var saving by remember { mutableIntStateOf(0) }
    val flash = remember { Animatable(0f) }

    val cam = remember {
        LifecycleCameraController(ctx).apply {
            setCameraSelector(CameraSelector.DEFAULT_BACK_CAMERA)
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            val ratio = AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY
            setPreviewResolutionSelector(ResolutionSelector.Builder().setAspectRatioStrategy(ratio).build())
            setImageCaptureResolutionSelector(
                ResolutionSelector.Builder()
                    .setAspectRatioStrategy(ratio)
                    .setResolutionStrategy(ResolutionStrategy(Size(4032, 3024), ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER))
                    .build(),
            )
            // detail matters more than speed here: these feed the texture
            setImageCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            setPinchToZoomEnabled(true)
            setTapToFocusEnabled(true)
        }
    }
    DisposableEffect(camGranted, owner) {
        if (camGranted) {
            try {
                cam.bindToLifecycle(owner)
            } catch (e: Exception) {
                Log.e("michiando", "::scan camera bind failed", e)
            }
        }
        onDispose { cam.unbind() }
    }

    fun shoot() {
        if (capturing || !camGranted) return
        capturing = true
        scope.launch {
            flash.snapTo(1f)
            flash.animateTo(0f, tween(300))
        }
        val takenAt = System.currentTimeMillis()
        cam.takePicture(
            ContextCompat.getMainExecutor(ctx),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    // free the shutter right away; decode + save in the background so you can keep shooting
                    capturing = false
                    saving++
                    scope.launch {
                        val bmp = withContext(Dispatchers.Default) {
                            try {
                                proxyToBitmap(image, maxSide = 4032)
                            } catch (e: Exception) {
                                Log.e("michiando", "::scan decode failed", e)
                                null
                            } finally {
                                image.close()
                            }
                        }
                        if (bmp != null) {
                            val rel = repo.saveScan(catId, bmp)
                            repo.addScan(
                                catId,
                                CatPhoto(
                                    id = CatRepository.newId(),
                                    file = rel,
                                    takenAt = takenAt,
                                    lat = spot?.lat,
                                    lng = spot?.lng,
                                ),
                            )
                            shotsNow++
                        } else {
                            Toast.makeText(ctx, "esa salió mal, otra vez", Toast.LENGTH_SHORT).show()
                        }
                        saving--
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e("michiando", "::scan capture failed", exception)
                    capturing = false
                    Toast.makeText(ctx, "no pude sacar la foto", Toast.LENGTH_SHORT).show()
                }
            },
        )
    }

    val total = cat?.scans?.size ?: 0
    val hint = angles[shotsNow % angles.size]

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
            RoundIconButton(Ic.CLOSE, { done() })
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("más fotos", style = Type.hand)
                Text(
                    cat?.name ?: "",
                    style = Type.monoSmall,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(46.dp))
        }

        Text(
            "rodéalo despacito: cada ángulo ayuda al futuro modelo 3d",
            style = Type.monoSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 2.dp),
        )

        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            val fw = minOf(maxWidth.value, maxHeight.value * 3f / 4f).dp
            val fh = fw * (4f / 3f)
            Box(
                Modifier
                    .size(fw, fh)
                    .inkSurface(Ink.photo, shadowX = 2.dp, shadowY = 3.dp, shadowAlpha = Ink.PRESS_SHADOW)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Pal.ink),
            ) {
                if (camGranted) {
                    AndroidView(
                        factory = { c ->
                            PreviewView(c).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                this.controller = cam
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        "necesito la cámara",
                        style = Type.mono.copy(color = Pal.card),
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                Highlight(
                    hint,
                    Type.handSmall,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
                    color = Pal.card,
                )
                if (flash.value > 0f) {
                    Canvas(Modifier.fillMaxSize()) { drawRect(Color.White.copy(alpha = flash.value)) }
                }
            }
        }

        // the latest extra shots of this cat
        val recent = (cat?.scans ?: emptyList()).sortedByDescending { it.takenAt }.take(12)
        val listState = rememberLazyListState()
        LaunchedEffect(total) { if (total > 0) listState.animateScrollToItem(0) }
        LazyRow(
            Modifier.fillMaxWidth().height(58.dp),
            state = listState,
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(recent, key = { it.id }) { s ->
                val img = rememberFileBitmap(repo.file(s.file), 160)
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Pal.muted),
                ) {
                    if (img != null) Image(img, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (total == 1) "1 foto extra" else "$total fotos extra",
                    style = Type.monoBold.copy(fontSize = 15.sp),
                )
                if (saving > 0) Text("guardando…", style = Type.monoSmall)
            }
            Box(
                Modifier
                    .size(76.dp)
                    .tactile({ shoot() }, scanShutter, fill = Pal.ink, enabled = !capturing),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(58.dp).inkSurface(scanShutterInner, fill = Pal.card, border = null, shadowAlpha = 0f))
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                PillButton("listo", { done() }, height = 48.dp, enabled = saving == 0)
            }
        }
    }
}

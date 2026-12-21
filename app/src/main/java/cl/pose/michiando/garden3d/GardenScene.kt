package cl.pose.michiando.garden3d

import android.content.Context
import android.graphics.Bitmap
import android.opengl.Matrix
import android.util.Log
import android.view.Surface
import android.view.TextureView
import com.google.android.filament.Camera
import com.google.android.filament.ColorGrading
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.SwapChain
import com.google.android.filament.Texture
import com.google.android.filament.TextureSampler
import com.google.android.filament.ToneMapper
import com.google.android.filament.View
import com.google.android.filament.Viewport
import com.google.android.filament.android.DisplayHelper
import com.google.android.filament.android.TextureHelper
import com.google.android.filament.android.UiHelper
import com.google.android.filament.gltfio.Animator
import com.google.android.filament.gltfio.AssetLoader
import com.google.android.filament.gltfio.FilamentAsset
import com.google.android.filament.gltfio.Gltfio
import com.google.android.filament.gltfio.ResourceLoader
import com.google.android.filament.gltfio.UbershaderProvider
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan
import kotlin.random.Random

/** Where a cat is on screen this frame (for names, bubbles and taps drawn by Compose). */
class CatOnScreen(val id: String, val x: Float, val y: Float, val headY: Float, val bubble: String?)

/**
 * The 3d garden: a Filament scene with one static diorama (garden.glb) and one rigged cat (cat.glb)
 * per caught cat, each with its own fur texture. Everything here runs on the main thread.
 */
class GardenScene(private val ctx: Context) {
    companion object {
        private var inited = false
        fun init() {
            if (!inited) {
                Gltfio.init()
                inited = true
            }
        }

        private const val ELEVATION = 46.0 // degrees above the ground
        private const val FOV = 36.0 // vertical
    }

    private val engine: Engine
    private val renderer: Renderer
    private val scene: Scene
    private val view: View
    private val camera: Camera
    private val cameraEntity: Int
    private val sun: Int
    private val indirect: IndirectLight
    private val grading: ColorGrading
    private val materials: UbershaderProvider
    private val loader: AssetLoader
    private val resources: ResourceLoader
    private val uiHelper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK)
    private val displayHelper = DisplayHelper(ctx)
    private var swapChain: SwapChain? = null

    private val garden: FilamentAsset
    private val catGlb: ByteBuffer
    val catTemplate: Bitmap

    private val sampler = TextureSampler(
        TextureSampler.MinFilter.LINEAR_MIPMAP_LINEAR,
        TextureSampler.MagFilter.LINEAR,
        TextureSampler.WrapMode.CLAMP_TO_EDGE,
    )

    // layout from garden.json
    private val walkMinX: Float
    private val walkMaxX: Float
    private val walkMinZ: Float
    private val walkMaxZ: Float
    private val pondX: Float
    private val pondZ: Float
    private val pondRx: Float
    private val pondRz: Float
    private val bowlX: Float
    private val bowlZ: Float
    private val obstacles: List<FloatArray> // x, z, r

    private var width = 1
    private var height = 1

    /** Camera orbit, changed by drags and pinches. */
    var yaw = 18f
    var zoom = 1f
        set(v) { field = v.coerceIn(0.45f, 1.15f) }

    /** Fraction of the screen height covered at the top / bottom by the header and the bottom bar. */
    var topInset = 0f
    var bottomInset = 0f

    init {
        init()
        engine = Engine.create()
        renderer = engine.createRenderer()
        scene = engine.createScene()
        view = engine.createView()
        cameraEntity = EntityManager.get().create()
        camera = engine.createCamera(cameraEntity)
        view.scene = scene
        view.camera = camera
        // transparent: the paper background (and grain) of the Compose screen shows through
        view.blendMode = View.BlendMode.TRANSLUCENT
        renderer.clearOptions = Renderer.ClearOptions().apply {
            clear = true
            clearColor = doubleArrayOf(0.0, 0.0, 0.0, 0.0)
        }
        // flat, illustration-like colours: no filmic curve, no bloom
        grading = ColorGrading.Builder().toneMapper(ToneMapper.Linear()).build(engine)
        view.colorGrading = grading
        view.antiAliasing = View.AntiAliasing.FXAA
        view.multiSampleAntiAliasingOptions = View.MultiSampleAntiAliasingOptions().apply {
            enabled = true
            sampleCount = 4
        }
        view.setShadowingEnabled(true)
        camera.setExposure(1f)

        // soft warm ambient + one sun casting shadows
        indirect = IndirectLight.Builder()
            .irradiance(1, floatArrayOf(0.62f, 0.60f, 0.56f))
            .intensity(1f)
            .build(engine)
        scene.indirectLight = indirect
        sun = EntityManager.get().create()
        LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .color(1f, 0.97f, 0.92f)
            .intensity(2.1f)
            .direction(0.45f, -1f, -0.55f)
            .castShadows(true)
            .shadowOptions(LightManager.ShadowOptions().apply {
                mapSize = 2048
                shadowFar = 30f
            })
            .build(engine, sun)
        scene.addEntity(sun)

        materials = UbershaderProvider(engine)
        loader = AssetLoader(engine, materials, EntityManager.get())
        resources = ResourceLoader(engine)

        garden = loader.createAsset(readAsset("garden/garden.glb"))!!
        resources.loadResources(garden)
        garden.releaseSourceData()
        addShadowed(garden.entities)
        scene.addEntities(garden.entities)

        catGlb = readAsset("garden/cat.glb")
        catTemplate = ctx.assets.open("garden/cat_albedo.png").use {
            android.graphics.BitmapFactory.decodeStream(it, null, android.graphics.BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inScaled = false
            })
        } ?: error("cat_albedo.png missing")

        val j = JSONObject(ctx.assets.open("garden/garden.json").bufferedReader().use { it.readText() })
        val walk = j.getJSONObject("walk")
        walkMinX = walk.getDouble("minX").toFloat()
        walkMaxX = walk.getDouble("maxX").toFloat()
        walkMinZ = walk.getDouble("minZ").toFloat()
        walkMaxZ = walk.getDouble("maxZ").toFloat()
        val pond = j.getJSONObject("pond")
        pondX = pond.getDouble("x").toFloat()
        pondZ = pond.getDouble("z").toFloat()
        pondRx = pond.getDouble("rx").toFloat()
        pondRz = pond.getDouble("rz").toFloat()
        val bowl = j.getJSONObject("bowl")
        bowlX = bowl.getDouble("x").toFloat()
        bowlZ = bowl.getDouble("z").toFloat()
        val obs = j.getJSONArray("obstacles")
        obstacles = (0 until obs.length()).map {
            val o = obs.getJSONObject(it)
            floatArrayOf(o.getDouble("x").toFloat(), o.getDouble("z").toFloat(), o.getDouble("r").toFloat())
        }
    }

    private fun readAsset(path: String): ByteBuffer {
        val bytes = ctx.assets.open(path).use { it.readBytes() }
        return ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).put(bytes).also { it.flip() }
    }

    private fun addShadowed(entities: IntArray) {
        val rm = engine.renderableManager
        for (e in entities) {
            if (!rm.hasComponent(e)) continue
            val i = rm.getInstance(e)
            rm.setCastShadows(i, true)
            rm.setReceiveShadows(i, true)
        }
    }

    // --- surface -------------------------------------------------------------

    fun attach(tv: TextureView) {
        uiHelper.isOpaque = false
        uiHelper.renderCallback = object : UiHelper.RendererCallback {
            override fun onNativeWindowChanged(surface: Surface) {
                swapChain?.let { engine.destroySwapChain(it) }
                swapChain = engine.createSwapChain(surface, uiHelper.swapChainFlags)
                tv.display?.let { displayHelper.attach(renderer, it) }
            }

            override fun onDetachedFromSurface() {
                displayHelper.detach()
                swapChain?.let {
                    engine.destroySwapChain(it)
                    engine.flushAndWait()
                    swapChain = null
                }
            }

            override fun onResized(w: Int, h: Int) {
                width = max(1, w)
                height = max(1, h)
                view.viewport = Viewport(0, 0, width, height)
                updateCamera()
            }
        }
        uiHelper.attachTo(tv)
    }

    // --- camera --------------------------------------------------------------

    private val viewM = DoubleArray(16)
    private val projM = DoubleArray(16)
    private val vp = FloatArray(16)

    private fun updateCamera() {
        val aspect = width.toDouble() / height
        camera.setProjection(FOV, aspect, 0.5, 80.0, Camera.Fov.VERTICAL)
        // fit the slab's width (with some room for the corners when the garden is turned)
        val hfov = 2 * atan(tan(Math.toRadians(FOV / 2)) * aspect)
        val half = 2.4
        val dist = half / tan(hfov / 2) * zoom
        val el = Math.toRadians(ELEVATION)
        val y = Math.toRadians(yaw.toDouble())
        // aim a little below centre when the header/bottom bar eat space, so the diorama sits in the free part
        val tz = -0.15 + (bottomInset - topInset) * 2.0
        camera.lookAt(
            sin(y) * cos(el) * dist, sin(el) * dist, tz + cos(y) * cos(el) * dist,
            0.0, 0.0, tz,
            0.0, 1.0, 0.0,
        )
        camera.getViewMatrix(viewM)
        camera.getProjectionMatrix(projM)
        val v = FloatArray(16) { viewM[it].toFloat() }
        val p = FloatArray(16) { projM[it].toFloat() }
        Matrix.multiplyMM(vp, 0, p, 0, v, 0)
    }

    private val tmp4 = FloatArray(4)
    private val out4 = FloatArray(4)

    /** World point -> screen pixels (x, y) or null when behind the camera. */
    private fun project(x: Float, y: Float, z: Float): Pair<Float, Float>? {
        tmp4[0] = x; tmp4[1] = y; tmp4[2] = z; tmp4[3] = 1f
        Matrix.multiplyMV(out4, 0, vp, 0, tmp4, 0)
        if (out4[3] <= 0f) return null
        val nx = out4[0] / out4[3]
        val ny = out4[1] / out4[3]
        return Pair((nx + 1f) / 2f * width, (1f - ny) / 2f * height)
    }

    // --- cats ----------------------------------------------------------------

    private inner class Actor(val id: String, val asset: FilamentAsset) {
        val animator: Animator = asset.instance.animator
        var texture: Texture? = null
        var x = 0f
        var z = 0f
        var heading = 0f
        var tx = 0f
        var tz = 0f
        var state = State.IDLE
        var timer = 0f
        var speed = 0.3f
        var clip = -1
        var clipTime = 0f
        var prevClip = -1
        var prevTime = 0f
        var fade = 1f
        var poke = 0f
        var fresh = 0f
    }

    private enum class State { IDLE, WALK, SIT, SLEEP, EAT }

    private val actors = LinkedHashMap<String, Actor>()
    private val rnd = Random(System.nanoTime())
    private val clips = HashMap<String, Int>()

    val catIds: Set<String> get() = actors.keys

    /** Adds a cat to the garden. [fur] is its recoloured texture (or null for the template orange). */
    fun addCat(id: String, fur: Bitmap?, fresh: Boolean) {
        if (actors.containsKey(id)) return
        val asset = loader.createAsset(catGlb.duplicate()) ?: return
        resources.loadResources(asset)
        asset.releaseSourceData()
        addShadowed(asset.entities)
        scene.addEntities(asset.entities)
        val a = Actor(id, asset)
        if (clips.isEmpty()) {
            for (i in 0 until a.animator.animationCount) clips[a.animator.getAnimationName(i)] = i
        }
        if (fur != null) setFur(a, fur)
        if (fresh) {
            // walks in from the front edge
            a.x = 0f
            a.z = walkMaxZ + 0.2f
            a.tx = 0f
            a.tz = (walkMinZ + walkMaxZ) / 2f
            a.state = State.WALK
            a.speed = 0.45f
            a.fresh = 6f
            a.heading = PI.toFloat()
        } else {
            val p = freeSpot()
            a.x = p.first
            a.z = p.second
            a.heading = rnd.nextFloat() * 2f * PI.toFloat()
            a.state = if (rnd.nextFloat() < 0.3f) State.SLEEP else State.IDLE
            a.timer = 2f + rnd.nextFloat() * 6f
        }
        play(a, clipFor(a.state), 0f)
        actors[id] = a
        place(a)
    }

    fun setFur(id: String, fur: Bitmap) {
        actors[id]?.let { setFur(it, fur) }
    }

    private fun setFur(a: Actor, fur: Bitmap) {
        val levels = 1 + (Math.log(max(fur.width, fur.height).toDouble()) / Math.log(2.0)).toInt()
        val tex = Texture.Builder()
            .width(fur.width)
            .height(fur.height)
            .levels(levels)
            .sampler(Texture.Sampler.SAMPLER_2D)
            .format(Texture.InternalFormat.SRGB8_A8)
            .build(engine)
        TextureHelper.setBitmap(engine, tex, 0, fur)
        tex.generateMipmaps(engine)
        for (mi in a.asset.instance.materialInstances) {
            if (mi.material.hasParameter("baseColorMap")) mi.setParameter("baseColorMap", tex, sampler)
        }
        a.texture?.let { engine.destroyTexture(it) }
        a.texture = tex
    }

    fun removeCat(id: String) {
        val a = actors.remove(id) ?: return
        scene.removeEntities(a.asset.entities)
        loader.destroyAsset(a.asset)
        a.texture?.let { engine.destroyTexture(it) }
    }

    /** A tapped cat says miau and looks up. */
    fun poke(id: String) {
        val a = actors[id] ?: return
        a.poke = 1.1f
        a.state = State.IDLE
        a.timer = 2.5f
        play(a, clips["call"] ?: clipFor(State.IDLE), 0.15f)
    }

    private fun clipFor(s: State): Int = when (s) {
        State.WALK -> clips["walk"]
        State.SIT -> clips["sit"]
        State.SLEEP -> clips["sleep"]
        State.EAT -> clips["eat"]
        State.IDLE -> if (rnd.nextFloat() < 0.35f) clips["idle_alt"] else clips["idle"]
    } ?: 0

    private fun play(a: Actor, clip: Int, fade: Float) {
        if (clip == a.clip) return
        a.prevClip = a.clip
        a.prevTime = a.clipTime
        a.clip = clip
        a.clipTime = 0f
        a.fade = if (a.prevClip < 0 || fade <= 0f) 1f else 0f
        fadeSpeed = if (fade > 0f) 1f / fade else 1f
    }

    private var fadeSpeed = 4f

    private fun inPond(x: Float, z: Float, margin: Float): Boolean {
        val dx = (x - pondX) / (pondRx + margin)
        val dz = (z - pondZ) / (pondRz + margin)
        return dx * dx + dz * dz < 1f
    }

    private fun blocked(x: Float, z: Float, margin: Float): Boolean =
        inPond(x, z, margin) || obstacles.any { hypot(x - it[0], z - it[1]) < it[2] + margin }

    private fun freeSpot(): Pair<Float, Float> {
        repeat(30) {
            val x = walkMinX + rnd.nextFloat() * (walkMaxX - walkMinX)
            val z = walkMinZ + rnd.nextFloat() * (walkMaxZ - walkMinZ)
            if (!blocked(x, z, 0.3f) && actors.values.none { hypot(it.x - x, it.z - z) < 0.5f }) return Pair(x, z)
        }
        return Pair(0f, 0f)
    }

    private fun think(a: Actor) {
        // pick what to do next
        val r = rnd.nextFloat()
        when {
            r < 0.45f -> {
                val p = freeSpot()
                a.tx = p.first
                a.tz = p.second
                a.state = State.WALK
                a.speed = 0.22f + rnd.nextFloat() * 0.2f
            }
            r < 0.55f -> {
                // go eat
                val ang = rnd.nextFloat() * 2f * PI.toFloat()
                a.tx = bowlX + cos(ang) * 0.42f
                a.tz = bowlZ + sin(ang) * 0.42f
                a.state = State.WALK
                a.speed = 0.35f
                a.timer = -1f // marks "eat on arrival"
                return
            }
            r < 0.75f -> { a.state = State.SIT; a.timer = 4f + rnd.nextFloat() * 6f }
            r < 0.88f -> { a.state = State.SLEEP; a.timer = 8f + rnd.nextFloat() * 12f }
            else -> { a.state = State.IDLE; a.timer = 2f + rnd.nextFloat() * 4f }
        }
        if (a.state != State.WALK) a.timer = max(a.timer, 1f) else a.timer = 0f
    }

    private fun step(a: Actor, dt: Float) {
        a.poke = max(0f, a.poke - dt)
        a.fresh = max(0f, a.fresh - dt)
        if (a.poke > 0f) {
            turnTowards(a, atan2(-a.x + camX(), -a.z + camZ()), dt * 4f)
        } else when (a.state) {
            State.WALK -> {
                val dx = a.tx - a.x
                val dz = a.tz - a.z
                val d = hypot(dx, dz)
                if (d < 0.05f) {
                    if (a.timer < 0f) {
                        a.state = State.EAT
                        a.timer = 4f + rnd.nextFloat() * 3f
                        a.heading = atan2(bowlX - a.x, bowlZ - a.z)
                    } else {
                        think(a)
                    }
                } else {
                    turnTowards(a, atan2(dx, dz), dt * 5f)
                    // only move forward once roughly facing the target
                    val ahead = cos(wrap(atan2(dx, dz) - a.heading))
                    val s = min(d, a.speed * dt) * max(0f, ahead)
                    var nx = a.x + sin(a.heading) * s
                    var nz = a.z + cos(a.heading) * s
                    if (blocked(nx, nz, 0.2f) && !blocked(a.x, a.z, 0.2f)) {
                        // slide around the obstacle: try turning a bit
                        a.heading += 0.9f * dt * 6f
                        nx = a.x
                        nz = a.z
                    }
                    a.x = nx.coerceIn(walkMinX - 0.1f, walkMaxX + 0.1f)
                    a.z = nz.coerceIn(walkMinZ - 0.1f, walkMaxZ + 0.6f)
                    // stuck guard
                    a.timer += if (a.timer >= 0f) dt else 0f
                    if (a.timer > 14f) think(a)
                }
            }
            else -> {
                a.timer -= dt
                if (a.timer <= 0f) think(a)
            }
        }
        val want = if (a.poke > 0f) a.clip else clipFor(a.state).let { c ->
            // idle picks idle/idle_alt at random; keep whichever is playing
            if (a.state == State.IDLE && (a.clip == clips["idle"] || a.clip == clips["idle_alt"])) a.clip else c
        }
        play(a, want, 0.3f)

        a.clipTime += dt * (if (a.state == State.WALK && a.poke <= 0f) (a.speed / 0.3f).coerceIn(0.7f, 1.5f) else 1f)
        a.fade = min(1f, a.fade + dt * fadeSpeed)
        val anim = a.animator
        val dur = anim.getAnimationDuration(a.clip)
        val holdEnd = a.state == State.SIT || a.state == State.SLEEP
        val t = if (holdEnd) min(a.clipTime, max(0f, dur - 0.01f)) else if (dur > 0f) a.clipTime % dur else 0f
        anim.applyAnimation(a.clip, t)
        if (a.fade < 1f && a.prevClip >= 0) {
            val pd = anim.getAnimationDuration(a.prevClip)
            anim.applyCrossFade(a.prevClip, if (pd > 0f) min(a.prevTime, pd) else 0f, 1f - a.fade)
        }
        anim.updateBoneMatrices()
        place(a)
    }

    private fun wrap(a: Float): Float {
        var x = a
        while (x > PI) x -= (2 * PI).toFloat()
        while (x < -PI) x += (2 * PI).toFloat()
        return x
    }

    private fun turnTowards(a: Actor, target: Float, k: Float) {
        a.heading += wrap(target - a.heading) * min(1f, k)
    }

    private fun camX() = (sin(Math.toRadians(yaw.toDouble())) * 20).toFloat()
    private fun camZ() = (cos(Math.toRadians(yaw.toDouble())) * 20).toFloat()

    private val m = FloatArray(16)

    private fun place(a: Actor) {
        val tm = engine.transformManager
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, a.x, 0f, a.z)
        Matrix.rotateM(m, 0, Math.toDegrees(a.heading.toDouble()).toFloat(), 0f, 1f, 0f)
        tm.setTransform(tm.getInstance(a.asset.root), m)
    }

    // --- frame ---------------------------------------------------------------

    /** Steps the cats, renders, and returns where each cat is on screen. */
    fun frame(frameTimeNanos: Long, dt: Float): List<CatOnScreen> {
        updateCamera()
        val out = ArrayList<CatOnScreen>(actors.size)
        for (a in actors.values) {
            step(a, dt)
            val feet = project(a.x, 0f, a.z) ?: continue
            val head = project(a.x, 0.62f, a.z) ?: continue
            val bubble = when {
                a.poke > 0f -> "¡miau!"
                a.fresh > 0f -> "¡nuevo!"
                a.state == State.SLEEP && a.clipTime > 1.2f -> if (((frameTimeNanos / 700_000_000L) + a.id.hashCode()) % 2 == 0L) "z z" else "z"
                else -> null
            }
            out.add(CatOnScreen(a.id, feet.first, feet.second, head.second, bubble))
        }
        val sc = swapChain
        if (sc != null && uiHelper.isReadyToRender && renderer.beginFrame(sc, frameTimeNanos)) {
            renderer.render(view)
            renderer.endFrame()
        }
        return out
    }

    fun destroy() {
        uiHelper.detach()
        for (id in actors.keys.toList()) removeCat(id)
        scene.removeEntities(garden.entities)
        loader.destroyAsset(garden)
        resources.destroy()
        loader.destroy()
        materials.destroyMaterials()
        materials.destroy()
        engine.destroyEntity(sun)
        EntityManager.get().destroy(sun)
        engine.destroyIndirectLight(indirect)
        engine.destroyColorGrading(grading)
        swapChain?.let { engine.destroySwapChain(it) }
        engine.destroyRenderer(renderer)
        engine.destroyView(view)
        engine.destroyScene(scene)
        engine.destroyCameraComponent(cameraEntity)
        EntityManager.get().destroy(cameraEntity)
        engine.destroy()
        Log.d("michiando", "::garden3d destroyed")
    }
}

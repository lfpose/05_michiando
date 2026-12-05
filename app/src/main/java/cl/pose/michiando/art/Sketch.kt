package cl.pose.michiando.art

import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/** Turns clean vector paths into slightly wobbly "drawn with a marker" paths. */
object Sketch {

    fun wobble(src: Path, seed: Int, step: Float, amp: Float, overshoot: Float): Path {
        val out = Path()
        val pm = PathMeasure(src, false)
        val rnd = Random(seed)
        val pos = FloatArray(2)
        val xs = ArrayList<Float>()
        val ys = ArrayList<Float>()
        while (true) {
            val len = pm.length
            if (len > 0.5f) {
                val closed = pm.isClosed
                val total = if (closed) len * (1f + overshoot) else len
                val n = max(3, (total / step).toInt())
                val p1 = rnd.nextFloat() * 6.28f
                val p2 = rnd.nextFloat() * 6.28f
                val f1 = 2 + rnd.nextInt(3)
                val f2 = 5 + rnd.nextInt(4)
                xs.clear(); ys.clear()
                for (i in 0..n) {
                    val d = total * i / n
                    pm.getPosTan(if (closed) d % len else d, pos, null)
                    val t = (d / len) * 2f * PI.toFloat()
                    val ox = amp * (0.6f * sin(f1 * t + p1) + 0.4f * sin(f2 * t + p2))
                    val oy = amp * (0.6f * cos(f1 * t + p2) + 0.4f * sin(f2 * t + p1))
                    xs += pos[0] + ox
                    ys += pos[1] + oy
                }
                out.moveTo(xs[0], ys[0])
                for (i in 1 until xs.size - 1) {
                    val mx = (xs[i] + xs[i + 1]) / 2f
                    val my = (ys[i] + ys[i + 1]) / 2f
                    out.quadTo(xs[i], ys[i], mx, my)
                }
                out.lineTo(xs.last(), ys.last())
                if (closed && overshoot == 0f) out.close()
            }
            if (!pm.nextContour()) break
        }
        return out
    }

    /** A wobbly line from a to b (for procedural doodles). */
    fun line(x0: Float, y0: Float, x1: Float, y1: Float, seed: Int, amp: Float): Path {
        val p = Path().apply { moveTo(x0, y0); lineTo(x1, y1) }
        return wobble(p, seed, step = max(2f, amp * 3f), amp = amp, overshoot = 0f)
    }

    fun ink(color: Int, width: Float): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun fill(color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.FILL
    }
}

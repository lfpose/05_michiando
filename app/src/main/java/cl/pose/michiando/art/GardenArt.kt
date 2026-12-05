package cl.pose.michiando.art

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class GardenLayout(
    val w: Int,
    val h: Int,
    val walkTop: Float,
    val walkBottom: Float,
    val pond: RectF,
    val bowl: PointF,
) {
    fun walkable(x: Float, y: Float, margin: Float): Boolean {
        val inPond = x > pond.left - margin && x < pond.right + margin &&
            y > pond.top - margin * 0.3f && y < pond.bottom + margin * 0.6f
        return !inPond
    }
}

/** Procedurally doodled garden backdrop: fence, pond, grass, flowers, a food bowl. */
object GardenArt {
    const val PAPER = 0xFFF2ECDF.toInt()
    private const val INK = 0xFF1D1C1A.toInt()
    private const val CARD = 0xFFFBF8F1.toInt()
    private const val STONE = 0xFFE2D8C6.toInt()
    private const val HATCH = 0xFFD6CCB9.toInt()
    private const val POND = 0x552F52A8
    private const val LEAF = 0xFF7FA05A.toInt()
    private val FLOWERS = intArrayOf(0xFFE0475E.toInt(), 0xFFF6C930.toInt(), 0xFFF4B997.toInt(), 0xFFCFDD6B.toInt())

    fun layout(w: Int, h: Int, density: Float, top: Float, bottom: Float): GardenLayout {
        val walkTop = top + 70f * density
        val walkBottom = h - bottom
        val range = walkBottom - walkTop
        val pond = RectF(w * 0.05f, walkTop + range * 0.58f, w * 0.46f, walkTop + range * 0.76f)
        val bowl = PointF(w * 0.8f, walkTop + range * 0.22f)
        return GardenLayout(w, h, walkTop, walkBottom, pond, bowl)
    }

    fun render(l: GardenLayout, density: Float, fenceTop: Float, seed: Int = 7): Bitmap {
        val bmp = Bitmap.createBitmap(l.w, l.h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val d = density
        val r = Random(seed)
        c.drawColor(PAPER)

        // paper grain
        val grain = Sketch.fill(0x14000000)
        repeat((l.w * l.h / 900).coerceAtMost(9000)) {
            c.drawCircle(r.nextFloat() * l.w, r.nextFloat() * l.h, 0.5f * d * r.nextFloat() + 0.3f, grain)
        }

        // ground hatching
        val hatch = Sketch.ink(HATCH, 1.1f * d)
        repeat(70) {
            val x = r.nextFloat() * l.w
            val y = l.walkTop + r.nextFloat() * (l.walkBottom - l.walkTop)
            if (!l.walkable(x, y, 10 * d)) return@repeat
            for (k in 0 until 3) {
                val ox = x + k * 4 * d
                c.drawLine(ox, y, ox + 5 * d, y - 5 * d, hatch)
            }
        }

        drawFence(c, l, d, fenceTop, r)
        drawPond(c, l, d, r)
        drawBowl(c, l, d)

        // stones
        repeat(8) {
            val x = r.nextFloat() * l.w
            val y = l.walkTop + 20 * d + r.nextFloat() * (l.walkBottom - l.walkTop - 30 * d)
            if (!l.walkable(x, y, 16 * d)) return@repeat
            val rw = (6 + r.nextFloat() * 8) * d
            val oval = Path().apply { addOval(RectF(x - rw, y - rw * 0.55f, x + rw, y + rw * 0.55f), Path.Direction.CW) }
            val w = Sketch.wobble(oval, r.nextInt(), 3 * d, 0.8f * d, 0f)
            c.drawPath(w, Sketch.fill(STONE))
            c.drawPath(w, Sketch.ink(INK, 1.3f * d))
        }

        // grass tufts
        val blade = Sketch.ink(INK, 1.3f * d)
        repeat(46) {
            val x = r.nextFloat() * l.w
            val y = l.walkTop + r.nextFloat() * (l.walkBottom - l.walkTop)
            if (!l.walkable(x, y, 12 * d)) return@repeat
            val hgt = (7 + r.nextFloat() * 6) * d
            for (k in -1..1) {
                val a = (-90 + k * 26 + r.nextInt(-8, 8)) * Math.PI / 180.0
                val p = Path().apply {
                    moveTo(x + k * 2 * d, y)
                    quadTo(x + k * 3 * d, y - hgt * 0.6f, (x + cos(a) * hgt).toFloat(), (y + sin(a) * hgt).toFloat())
                }
                c.drawPath(p, blade)
            }
        }

        // flowers
        repeat(15) {
            val x = r.nextFloat() * l.w
            val y = l.walkTop + 16 * d + r.nextFloat() * (l.walkBottom - l.walkTop - 20 * d)
            if (!l.walkable(x, y, 18 * d)) return@repeat
            val stem = (10 + r.nextFloat() * 8) * d
            c.drawPath(Sketch.line(x, y, x + r.nextFloat() * 3 * d, y - stem, r.nextInt(), 0.6f * d), Sketch.ink(INK, 1.3f * d))
            val hx = x + 1.5f * d
            val hy = y - stem
            val col = FLOWERS[r.nextInt(FLOWERS.size)]
            val petal = 3.2f * d
            for (k in 0 until 5) {
                val a = k * 72 * Math.PI / 180.0 + r.nextFloat()
                val px = (hx + cos(a) * petal * 1.1f).toFloat()
                val py = (hy + sin(a) * petal * 1.1f).toFloat()
                c.drawCircle(px, py, petal, Sketch.fill(col))
                c.drawCircle(px, py, petal, Sketch.ink(INK, 1f * d))
            }
            c.drawCircle(hx, hy, 1.8f * d, Sketch.fill(INK))
        }
        return bmp
    }

    private fun drawFence(c: Canvas, l: GardenLayout, d: Float, top: Float, r: Random) {
        val railInk = Sketch.ink(INK, 1.6f * d)
        val y1 = top + 16 * d
        val y2 = top + 36 * d
        val bottom = top + 52 * d
        // soft shadow under the fence
        val shade = Sketch.ink(HATCH, 1.1f * d)
        var sx = 0f
        while (sx < l.w) {
            c.drawLine(sx, bottom + 8 * d, sx + 8 * d, bottom + 1 * d, shade)
            sx += 6 * d
        }
        c.drawPath(Sketch.line(-10f, y1, l.w + 10f, y1 + 2 * d, r.nextInt(), 1.2f * d), railInk)
        c.drawPath(Sketch.line(-10f, y2, l.w + 10f, y2 - 1 * d, r.nextInt(), 1.2f * d), railInk)
        val pw = 16 * d
        val gap = 30 * d
        var x = 6 * d
        while (x < l.w) {
            val tip = top - r.nextFloat() * 3 * d
            val p = Path().apply {
                moveTo(x, bottom)
                lineTo(x, tip + 9 * d)
                lineTo(x + pw / 2, tip)
                lineTo(x + pw, tip + 9 * d)
                lineTo(x + pw, bottom)
                close()
            }
            val wob = Sketch.wobble(p, r.nextInt(), 3 * d, 0.7f * d, 0f)
            c.drawPath(wob, Sketch.fill(CARD))
            c.drawPath(wob, railInk)
            x += gap
        }
    }

    private fun drawPond(c: Canvas, l: GardenLayout, d: Float, r: Random) {
        val oval = Path().apply { addOval(l.pond, Path.Direction.CW) }
        val w = Sketch.wobble(oval, 11, 5 * d, 2.5f * d, 0f)
        c.drawPath(w, Sketch.fill(PAPER))
        c.drawPath(w, Sketch.fill(POND))
        c.drawPath(Sketch.wobble(oval, 11, 5 * d, 2.5f * d, 0.04f), Sketch.ink(INK, 1.7f * d))
        val wave = Sketch.ink(0xAA1D1C1A.toInt(), 1.2f * d)
        repeat(4) {
            val cx = l.pond.left + l.pond.width() * (0.2f + r.nextFloat() * 0.55f)
            val cy = l.pond.top + l.pond.height() * (0.25f + r.nextFloat() * 0.5f)
            val p = Path().apply {
                moveTo(cx, cy)
                quadTo(cx + 4 * d, cy - 3 * d, cx + 8 * d, cy)
                quadTo(cx + 12 * d, cy + 3 * d, cx + 16 * d, cy)
            }
            c.drawPath(p, wave)
        }
        // lily pad
        val lx = l.pond.left + l.pond.width() * 0.7f
        val ly = l.pond.top + l.pond.height() * 0.62f
        val pad = Path().apply {
            addCircle(lx, ly, 8 * d, Path.Direction.CW)
        }
        val padW = Sketch.wobble(pad, 5, 3 * d, 0.6f * d, 0f)
        c.drawPath(padW, Sketch.fill(LEAF))
        c.drawPath(padW, Sketch.ink(INK, 1.2f * d))
        c.drawLine(lx, ly, lx + 7 * d, ly - 4 * d, Sketch.ink(INK, 1.2f * d))
    }

    private fun drawBowl(c: Canvas, l: GardenLayout, d: Float) {
        val x = l.bowl.x
        val y = l.bowl.y
        val bw = 22 * d
        val body = Path().apply {
            moveTo(x - bw, y - 4 * d)
            quadTo(x - bw * 0.9f, y + 9 * d, x, y + 10 * d)
            quadTo(x + bw * 0.9f, y + 9 * d, x + bw, y - 4 * d)
            close()
        }
        val bodyW = Sketch.wobble(body, 21, 3 * d, 0.6f * d, 0f)
        c.drawPath(bodyW, Sketch.fill(0xFFE0475E.toInt()))
        c.drawPath(bodyW, Sketch.ink(INK, 1.6f * d))
        val rim = Path().apply { addOval(RectF(x - bw, y - 9 * d, x + bw, y + 1 * d), Path.Direction.CW) }
        val rimW = Sketch.wobble(rim, 22, 3 * d, 0.5f * d, 0f)
        c.drawPath(rimW, Sketch.fill(0xFFF6E8DA.toInt()))
        c.drawPath(rimW, Sketch.ink(INK, 1.6f * d))
        val kib = Sketch.fill(0xFF8A5A3C.toInt())
        val kr = Random(3)
        repeat(9) {
            c.drawCircle(x + (kr.nextFloat() - 0.5f) * bw * 1.3f, y - 4 * d + (kr.nextFloat() - 0.5f) * 5 * d, 2.2f * d, kib)
        }
    }
}

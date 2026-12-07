package cl.pose.michiando.art

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Two-ink risograph palettes: dots of [ink] on [paper]. */
data class Riso(val paper: Int, val ink: Int, val name: String) {
    companion object {
        val palettes = listOf(
            Riso(0xFFF4B997.toInt(), 0xFF1E6B66.toInt(), "durazno"),
            Riso(0xFFF6C930.toInt(), 0xFF1A1A18.toInt(), "amarillo"),
            Riso(0xFFF3EDE0.toInt(), 0xFF2E4A9E.toInt(), "azul"),
            Riso(0xFFF6E8DA.toInt(), 0xFFD85A6A.toInt(), "rosado"),
            Riso(0xFFD9E79A.toInt(), 0xFF2D5B3C.toInt(), "lima"),
            Riso(0xFFF0DCE4.toInt(), 0xFF5B3A8C.toInt(), "morado"),
            Riso(0xFF9FD3CF.toInt(), 0xFF1A1A18.toInt(), "menta"),
        )

        fun of(index: Int): Riso = palettes[((index % palettes.size) + palettes.size) % palettes.size]
    }
}

enum class StickerStyle { RISO, PHOTO }

object StickerArt {
    private const val INK = 0xFF1A1A18.toInt()
    private const val BORDER = 0xFFFAF7F0.toInt()
    const val SOURCE_SIZE = 512

    /**
     * Cuts the pose silhouette out of the photo.
     * [box] is the 200x200 pose box mapped into photo pixel coordinates.
     */
    fun extractSource(photo: Bitmap, box: RectF, pose: Pose): Bitmap {
        val s = SOURCE_SIZE.toFloat()
        val out = Bitmap.createBitmap(SOURCE_SIZE, SOURCE_SIZE, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val mask = Pose.transformed(pose.sketch(0).first, RectF(0f, 0f, s, s))
        c.drawPath(mask, Sketch.fill(Color.BLACK))
        val m = android.graphics.Matrix().apply {
            setRectToRect(box, RectF(0f, 0f, s, s), android.graphics.Matrix.ScaleToFit.FILL)
        }
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }
        c.drawBitmap(photo, m, p)
        return out
    }

    /** Renders a die-cut sticker: white border, riso halftone (or photo), ink outline. */
    fun render(source: Bitmap, pose: Pose, style: StickerStyle, riso: Riso, size: Int, variant: Int = 0): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val pad = size * 0.07f
        val inner = size - 2 * pad
        val dst = RectF(pad, pad, pad + inner, pad + inner)
        val (fillN, strokeN, _) = pose.sketch(variant)
        val fill = Pose.transformed(fillN, dst)
        val stroke = Pose.transformed(strokeN, dst)

        // die-cut border
        c.drawPath(fill, Sketch.ink(BORDER, inner * 0.085f))
        c.drawPath(fill, Sketch.fill(BORDER))

        val layer = c.saveLayer(null, null)
        c.drawPath(fill, Sketch.fill(Color.BLACK))
        val srcIn = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }
        when (style) {
            StickerStyle.PHOTO -> c.drawBitmap(source, null, dst, srcIn)
            StickerStyle.RISO -> {
                val ht = halftone(source, riso, inner.toInt().coerceAtLeast(8))
                c.drawBitmap(ht, null, dst, srcIn)
                ht.recycle()
            }
        }
        c.restoreToCount(layer)

        c.drawPath(stroke, Sketch.ink(INK, max(2f, inner * 0.018f)))
        return out
    }

    /** Halftone dots of the source's luminance, ink on paper. */
    fun halftone(source: Bitmap, riso: Riso, size: Int): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        c.drawColor(riso.paper)
        val spacing = max(3.5f, size / 64f)
        val g = max(4, (size / spacing).toInt())
        val small = Bitmap.createScaledBitmap(source, g, g, true)
        val px = IntArray(g * g)
        small.getPixels(px, 0, g, 0, 0, g, g)
        if (small != source) small.recycle()

        val lum = FloatArray(g * g)
        val alpha = FloatArray(g * g)
        val samples = ArrayList<Float>()
        for (i in px.indices) {
            val p = px[i]
            val a = ((p ushr 24) and 0xFF) / 255f
            alpha[i] = a
            if (a > 0.01f) {
                // un-premultiply is not needed: getPixels returns non-premultiplied colors
                val r = (p shr 16) and 0xFF
                val gg = (p shr 8) and 0xFF
                val b = p and 0xFF
                val l = (0.299f * r + 0.587f * gg + 0.114f * b) / 255f
                lum[i] = l
                if (a > 0.5f) samples += l
            }
        }
        var lo = 0f
        var hi = 1f
        if (samples.size > 16) {
            samples.sort()
            lo = samples[(samples.size * 0.04f).toInt()]
            hi = samples[min(samples.size - 1, (samples.size * 0.97f).toInt())]
            if (hi - lo < 0.15f) { lo = max(0f, lo - 0.1f); hi = min(1f, hi + 0.1f) }
        }
        val dot = Sketch.fill(riso.ink)
        val cell = size.toFloat() / g
        for (y in 0 until g) {
            val shift = if (y % 2 == 0) 0f else cell / 2f
            for (x in 0 until g) {
                val i = y * g + x
                if (alpha[i] < 0.05f) continue
                val n = ((lum[i] - lo) / (hi - lo)).coerceIn(0f, 1f)
                val dark = 1f - n
                val r = cell * 0.74f * sqrt(dark)
                if (r < cell * 0.08f) continue
                c.drawCircle(x * cell + cell / 2f + shift, y * cell + cell / 2f, r, dot)
            }
        }
        return out
    }
}

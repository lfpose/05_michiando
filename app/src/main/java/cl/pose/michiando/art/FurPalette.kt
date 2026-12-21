package cl.pose.michiando.art

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Fur colours for the 3d garden cat, read from the cat's own (masked) photo.
 *
 * The template cat texture is an orange tabby painted with three fur tones: [BASE], [STRIPE] and [CREAM]
 * (muzzle, belly, paws). [recolor] moves every pixel that sits on a blend between those tones (and the
 * blends into the eyes, nose and blush) onto the same blend between the cat's own tones, keeping the
 * painted shading as a residual. Eyes, nose and blush stay as painted.
 */
data class FurPalette(val base: Int, val stripe: Int, val cream: Int) {
    companion object {
        /** The template texture's own tones (sRGB). */
        private val BASE = floatArrayOf(242f, 158f, 76f)
        private val STRIPE = floatArrayOf(222f, 110f, 44f)
        private val CREAM = floatArrayOf(246f, 236f, 224f)

        /** Painted details that fur blends into at their edges: eye dark, nose dark, blush, inner-ear grey. */
        private val KEEP = arrayOf(
            floatArrayOf(40f, 24f, 32f),
            floatArrayOf(72f, 24f, 40f),
            floatArrayOf(240f, 150f, 160f),
            floatArrayOf(128f, 128f, 128f),
        )

        val ORANGE = FurPalette(Color.rgb(242, 158, 76), Color.rgb(222, 110, 44), Color.rgb(246, 236, 224))

        private fun lum(c: Int) = (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f

        private fun scale(c: Int, k: Float) = Color.rgb(
            (Color.red(c) * k).toInt().coerceIn(0, 255),
            (Color.green(c) * k).toInt().coerceIn(0, 255),
            (Color.blue(c) * k).toInt().coerceIn(0, 255),
        )

        private fun mix(a: Int, b: Int, t: Float) = Color.rgb(
            (Color.red(a) + (Color.red(b) - Color.red(a)) * t).toInt(),
            (Color.green(a) + (Color.green(b) - Color.green(a)) * t).toInt(),
            (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t).toInt(),
        )

        /**
         * Three fur tones from a masked cat photo (transparent outside the silhouette).
         * Only pixels well inside the mask count, so the background around the cat stays out.
         */
        fun fromSource(src: Bitmap): FurPalette? {
            val n = 64
            val small = Bitmap.createScaledBitmap(src, n, n, true)
            val px = IntArray(n * n)
            small.getPixels(px, 0, n, 0, 0, n, n)
            if (small !== src) small.recycle()
            fun opaque(x: Int, y: Int) = x in 0 until n && y in 0 until n && Color.alpha(px[y * n + x]) > 250
            val samples = ArrayList<FloatArray>()
            for (y in 0 until n) for (x in 0 until n) {
                // eroded mask: the pixel and its neighbours 3 px away must all be inside the cat
                if (opaque(x, y) && opaque(x - 3, y) && opaque(x + 3, y) && opaque(x, y - 3) && opaque(x, y + 3)) {
                    val c = px[y * n + x]
                    samples.add(floatArrayOf(Color.red(c).toFloat(), Color.green(c).toFloat(), Color.blue(c).toFloat()))
                }
            }
            if (samples.size < 40) return null
            return fromSamples(samples)
        }

        private fun fromSamples(samples: List<FloatArray>): FurPalette {
            // k-means (k = 3), seeded at the 10th / 50th / 90th luminance percentiles
            val sorted = samples.sortedBy { 0.299f * it[0] + 0.587f * it[1] + 0.114f * it[2] }
            val centers = arrayOf(
                sorted[sorted.size / 10].copyOf(),
                sorted[sorted.size / 2].copyOf(),
                sorted[sorted.size * 9 / 10].copyOf(),
            )
            val counts = IntArray(3)
            val assign = IntArray(samples.size)
            repeat(10) {
                for ((i, s) in samples.withIndex()) {
                    var best = 0
                    var bd = Float.MAX_VALUE
                    for (k in 0 until 3) {
                        val c = centers[k]
                        val d = (s[0] - c[0]) * (s[0] - c[0]) + (s[1] - c[1]) * (s[1] - c[1]) + (s[2] - c[2]) * (s[2] - c[2])
                        if (d < bd) { bd = d; best = k }
                    }
                    assign[i] = best
                }
                val sum = Array(3) { FloatArray(3) }
                counts.fill(0)
                for ((i, s) in samples.withIndex()) {
                    val k = assign[i]
                    counts[k]++
                    for (j in 0 until 3) sum[k][j] += s[j]
                }
                for (k in 0 until 3) if (counts[k] > 0) for (j in 0 until 3) centers[k][j] = sum[k][j] / counts[k]
            }
            val cols = centers.map { Color.rgb(it[0].toInt().coerceIn(0, 255), it[1].toInt().coerceIn(0, 255), it[2].toInt().coerceIn(0, 255)) }
            val bigK = (0 until 3).maxBy { counts[it] }
            // photos come out a bit dim and grey next to the painted template: lift the main tone slightly
            val base = scale(cols[bigK], 1.08f)
            val bl = lum(base)
            val darkK = (0 until 3).filter { counts[it] > samples.size / 12 }.minBy { lum(cols[it]) }
            val lightK = (0 until 3).filter { counts[it] > samples.size / 12 }.maxBy { lum(cols[it]) }
            val stripe = if (darkK != bigK && bl - lum(cols[darkK]) > 0.08f) cols[darkK]
            else if (bl < 0.2f) scale(base, 0.7f).let { mix(it, Color.BLACK, 0.2f) } else scale(base, 0.72f)
            val cream = if (lightK != bigK && lum(cols[lightK]) - bl > 0.08f) cols[lightK]
            else mix(base, Color.WHITE, if (bl > 0.75f) 0.5f else 0.3f)
            return FurPalette(base, stripe, cream)
        }

        private fun rgb(c: Int) = floatArrayOf(Color.red(c).toFloat(), Color.green(c).toFloat(), Color.blue(c).toFloat())
    }

    /** Returns a recoloured copy of the template texture (ARGB_8888). */
    fun recolor(template: Bitmap): Bitmap {
        val w = template.width
        val h = template.height
        val px = IntArray(w * h)
        template.getPixels(px, 0, w, 0, 0, w, h)
        val nb = rgb(base)
        val ns = rgb(stripe)
        val nc = rgb(cream)
        // segments between template tones (a -> b) and where their ends go (na -> nb); fur segments first
        val segs = ArrayList<Array<FloatArray>>()
        segs.add(arrayOf(BASE, STRIPE, nb, ns))
        segs.add(arrayOf(BASE, CREAM, nb, nc))
        segs.add(arrayOf(STRIPE, CREAM, ns, nc))
        for (k in KEEP) {
            segs.add(arrayOf(BASE, k, nb, k))
            segs.add(arrayOf(STRIPE, k, ns, k))
            segs.add(arrayOf(CREAM, k, nc, k))
        }
        val pre = segs.map { s ->
            val d = floatArrayOf(s[1][0] - s[0][0], s[1][1] - s[0][1], s[1][2] - s[0][2])
            d to (d[0] * d[0] + d[1] * d[1] + d[2] * d[2])
        }
        for (i in px.indices) {
            val c = px[i]
            val r = Color.red(c).toFloat()
            val g = Color.green(c).toFloat()
            val b = Color.blue(c).toFloat()
            var best = 28f
            var or = r
            var og = g
            var ob = b
            for (si in segs.indices) {
                val s = segs[si]
                val (d, dd) = pre[si]
                val a = s[0]
                var t = ((r - a[0]) * d[0] + (g - a[1]) * d[1] + (b - a[2]) * d[2]) / dd
                t = min(1f, max(0f, t))
                val qr = a[0] + t * d[0]
                val qg = a[1] + t * d[1]
                val qb = a[2] + t * d[2]
                val dist = sqrt((r - qr) * (r - qr) + (g - qg) * (g - qg) + (b - qb) * (b - qb)) + if (si < 3) 0f else 10f
                if (dist < best) {
                    best = dist
                    val na = s[2]
                    val nn = s[3]
                    or = na[0] + t * (nn[0] - na[0]) + (r - qr)
                    og = na[1] + t * (nn[1] - na[1]) + (g - qg)
                    ob = na[2] + t * (nn[2] - na[2]) + (b - qb)
                }
            }
            px[i] = Color.argb(255, or.toInt().coerceIn(0, 255), og.toInt().coerceIn(0, 255), ob.toInt().coerceIn(0, 255))
        }
        return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
    }
}

package cl.pose.michiando.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.exifinterface.media.ExifInterface
import cl.pose.michiando.art.Poses
import cl.pose.michiando.art.Riso
import cl.pose.michiando.art.StickerArt
import cl.pose.michiando.art.StickerStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.max

data class PickedImage(val bitmap: Bitmap, val takenAt: Long?, val lat: Double?, val lng: Double?)

object Images {
    private val cache = object : LruCache<String, Bitmap>((Runtime.getRuntime().maxMemory() / 5).toInt()) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun peek(key: String): Bitmap? = cache.get(key)

    suspend fun file(file: File, maxDim: Int): Bitmap? = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null
        val key = "f|${file.path}|$maxDim|${file.lastModified()}"
        cache.get(key) ?: decodeSampled(file, maxDim)?.also { cache.put(key, it) }
    }

    fun stickerKey(cat: Cat, style: StickerStyle, size: Int) = "s|${cat.id}|$style|${cat.palette}|${cat.pose}|$size"

    suspend fun sticker(repo: CatRepository, cat: Cat, style: StickerStyle, size: Int): Bitmap? {
        val key = stickerKey(cat, style, size)
        cache.get(key)?.let { return it }
        val srcPath = cat.source ?: return null
        val src = file(repo.file(srcPath), StickerArt.SOURCE_SIZE) ?: return null
        return withContext(Dispatchers.Default) {
            try {
                StickerArt.render(src, Poses.byId(cat.pose), style, Riso.of(cat.palette), size).also { cache.put(key, it) }
            } catch (e: Exception) {
                Log.e("michiando", "::sticker render failed", e)
                null
            }
        }
    }

    fun decodeSampled(file: File, maxDim: Int): Bitmap? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleFor(bounds.outWidth, bounds.outHeight, maxDim) }
        BitmapFactory.decodeFile(file.path, opts)?.let { scaleDown(it, maxDim) }
    } catch (e: Exception) {
        Log.e("michiando", "::decode failed ${file.path}", e)
        null
    }

    private fun sampleFor(w: Int, h: Int, maxDim: Int): Int {
        var s = 1
        while (max(w, h) / (s * 2) >= maxDim) s *= 2
        return s
    }

    fun scaleDown(bmp: Bitmap, maxDim: Int): Bitmap {
        val m = max(bmp.width, bmp.height)
        if (m <= maxDim) return bmp
        val k = maxDim.toFloat() / m
        return Bitmap.createScaledBitmap(bmp, (bmp.width * k).toInt().coerceAtLeast(1), (bmp.height * k).toInt().coerceAtLeast(1), true)
    }

    /** Decodes a picked gallery image upright, downscaled, with EXIF date/GPS when present. */
    suspend fun decodeUri(ctx: Context, uri: Uri, maxDim: Int): PickedImage? = withContext(Dispatchers.IO) {
        try {
            val cr = ctx.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleFor(bounds.outWidth, bounds.outHeight, maxDim) }
            val raw = cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return@withContext null
            var orientation = ExifInterface.ORIENTATION_NORMAL
            var lat: Double? = null
            var lng: Double? = null
            var takenAt: Long? = null
            cr.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                exif.latLong?.let { ll ->
                    if (ll.size >= 2 && !(ll[0] == 0.0 && ll[1] == 0.0)) { lat = ll[0]; lng = ll[1] }
                }
                val dt = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL) ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
                takenAt = dt?.let { runCatching { SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).parse(it)?.time }.getOrNull() }
            }
            val m = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> m.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> m.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> m.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> m.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> m.postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> { m.postRotate(90f); m.postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_TRANSVERSE -> { m.postRotate(270f); m.postScale(-1f, 1f) }
            }
            val upright = if (m.isIdentity) raw else Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
            PickedImage(scaleDown(upright, maxDim), takenAt, lat, lng)
        } catch (e: Exception) {
            Log.e("michiando", "::decodeUri failed", e)
            null
        }
    }
}

@Composable
fun rememberFileBitmap(file: File?, maxDim: Int): ImageBitmap? {
    val state by produceState<ImageBitmap?>(null, file?.path, maxDim) {
        value = file?.let { Images.file(it, maxDim)?.asImageBitmap() }
    }
    return state
}

@Composable
fun rememberSticker(repo: CatRepository, cat: Cat, style: StickerStyle, size: Int): ImageBitmap? {
    val key = Images.stickerKey(cat, style, size)
    val state by produceState<ImageBitmap?>(Images.peek(key)?.asImageBitmap(), key) {
        value = Images.sticker(repo, cat, style, size)?.asImageBitmap()
    }
    return state
}

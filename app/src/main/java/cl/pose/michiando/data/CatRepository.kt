package cl.pose.michiando.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Local-first store: one JSON file with every cat + photo files on disk.
 * Everything lives in the app's private filesDir.
 */
class CatRepository(context: Context) {
    private val root: File = context.filesDir
    private val dbFile = File(root, "cats.json")
    private val mutex = Mutex()
    private val prefs = context.getSharedPreferences("michiando", Context.MODE_PRIVATE)

    private val _cats = MutableStateFlow<List<Cat>>(emptyList())
    val cats: StateFlow<List<Cat>> = _cats

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded

    /** "3d", "riso" or "foto": how the garden is drawn. 3d is the default since the 3d garden landed. */
    private val _gardenStyle = MutableStateFlow(prefs.getString("gardenLook", "3d") ?: "3d")
    val gardenStyle: StateFlow<String> = _gardenStyle

    fun setGardenStyle(style: String) {
        prefs.edit().putString("gardenLook", style).apply()
        _gardenStyle.value = style
    }

    fun file(relative: String): File = File(root, relative)

    suspend fun load() = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                if (dbFile.exists()) {
                    val o = JSONObject(dbFile.readText())
                    val arr = o.optJSONArray("cats") ?: JSONArray()
                    _cats.value = (0 until arr.length()).mapNotNull {
                        runCatching { catFromJson(arr.getJSONObject(it)) }.getOrNull()
                    }
                }
            } catch (e: Exception) {
                Log.e("michiando", "::load failed", e)
            }
            _loaded.value = true
        }
    }

    fun cat(id: String): Cat? = _cats.value.firstOrNull { it.id == id }

    suspend fun upsert(cat: Cat) = mutate { list ->
        val i = list.indexOfFirst { it.id == cat.id }
        if (i >= 0) list.toMutableList().also { it[i] = cat } else list + cat
    }

    suspend fun update(id: String, change: (Cat) -> Cat) = mutate { list ->
        list.map { if (it.id == id) change(it) else it }
    }

    suspend fun deleteCat(id: String) {
        val cat = cat(id) ?: return
        mutate { list -> list.filterNot { it.id == id } }
        withContext(Dispatchers.IO) {
            cat.photos.forEach { file(it.file).delete() }
            cat.scans.forEach { file(it.file).delete() }
            cat.source?.let { file(it).delete() }
        }
    }

    suspend fun deletePhoto(catId: String, photoId: String) {
        val photo = cat(catId)?.photos?.firstOrNull { it.id == photoId } ?: return
        update(catId) { c -> c.copy(photos = c.photos.filterNot { it.id == photoId }) }
        withContext(Dispatchers.IO) { file(photo.file).delete() }
    }

    /** Saves a JPEG into photos/ and returns its relative path. */
    suspend fun savePhoto(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val rel = "photos/${newId()}.jpg"
        val f = file(rel)
        f.parentFile?.mkdirs()
        FileOutputStream(f).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        rel
    }

    /** Saves an extra reference shot (for future 3d/texturing) into scans/<catId>/ and returns its relative path. */
    suspend fun saveScan(catId: String, bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val rel = "scans/$catId/${newId()}.jpg"
        val f = file(rel)
        f.parentFile?.mkdirs()
        FileOutputStream(f).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 94, it) }
        rel
    }

    suspend fun addScan(catId: String, scan: CatPhoto) = update(catId) { it.copy(scans = it.scans + scan) }

    /** Saves the masked sticker source as PNG and returns its relative path. */
    suspend fun saveSource(catId: String, bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val rel = "stickers/$catId.png"
        val f = file(rel)
        f.parentFile?.mkdirs()
        FileOutputStream(f).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        rel
    }

    private suspend fun mutate(change: (List<Cat>) -> List<Cat>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val next = change(_cats.value)
            _cats.value = next
            persist(next)
        }
    }

    private fun persist(list: List<Cat>) {
        try {
            val o = JSONObject().apply {
                put("version", 1)
                put("cats", JSONArray().apply { list.forEach { put(it.toJson()) } })
            }
            val tmp = File(root, "cats.json.tmp")
            tmp.writeText(o.toString())
            if (!tmp.renameTo(dbFile)) {
                dbFile.writeText(o.toString())
                tmp.delete()
            }
        } catch (e: Exception) {
            Log.e("michiando", "::persist failed", e)
        }
    }

    companion object {
        fun newId(): String = UUID.randomUUID().toString().replace("-", "").take(16)
    }
}

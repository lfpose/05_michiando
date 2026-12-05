package cl.pose.michiando

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import cl.pose.michiando.data.CatRepository
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import java.io.File

class MichiApp : Application() {
    lateinit var repo: CatRepository
        private set

    private val scope = MainScope()

    override fun onCreate() {
        super.onCreate()
        repo = CatRepository(this)
        scope.launch { repo.load() }

        Configuration.getInstance().apply {
            load(this@MichiApp, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
            userAgentValue = packageName
            osmdroidBasePath = File(cacheDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
        }
    }
}

/** A photo that was just taken (or picked) and is waiting to become a cat. Kept in memory only. */
data class PendingCatch(
    val photo: Bitmap,
    /** The 200x200 pose box mapped into photo pixels. */
    val box: RectF,
    val poseId: String,
    val takenAt: Long,
    val lat: Double?,
    val lng: Double?,
    /** ML Kit saw a cat in the frame when the shutter was pressed. */
    val catSeen: Boolean,
    /** When adding a new photo to an existing cat. */
    val targetCatId: String?,
    /** Taken right now with the camera (so the current location applies). */
    val live: Boolean,
)

object CatchSession {
    @Volatile
    var pending: PendingCatch? = null
}

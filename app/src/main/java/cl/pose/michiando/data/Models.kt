package cl.pose.michiando.data

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class CatPhoto(
    val id: String,
    /** Path relative to filesDir, e.g. "photos/abc.jpg" */
    val file: String,
    val takenAt: Long,
    val lat: Double? = null,
    val lng: Double? = null,
    val place: String? = null,
)

data class Cat(
    val id: String,
    val name: String,
    val createdAt: Long,
    val notes: String = "",
    /** Index into [cl.pose.michiando.art.Riso.palettes] */
    val palette: Int = 0,
    val pose: String,
    /** Masked photo the sticker is rendered from, relative to filesDir */
    val source: String?,
    val photos: List<CatPhoto> = emptyList(),
    /**
     * Extra reference shots (different angles, close-ups of the fur) kept for a future
     * texturing / 3d modelling step. Not shown in the album; stored full-ish resolution in scans/.
     */
    val scans: List<CatPhoto> = emptyList(),
) {
    val lastSeen: Long get() = photos.maxOfOrNull { it.takenAt } ?: createdAt
    val firstSeen: Long get() = minOf(createdAt, photos.minOfOrNull { it.takenAt } ?: createdAt)
    val located: List<CatPhoto> get() = photos.filter { it.lat != null && it.lng != null }
    val home: CatPhoto? get() = located.maxByOrNull { it.takenAt }
    val place: String? get() = photos.sortedByDescending { it.takenAt }.firstNotNullOfOrNull { it.place }
    val cover: CatPhoto? get() = photos.maxByOrNull { it.takenAt }
}

fun distanceMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val r = 6371000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2) * sin(dLng / 2)
    return 2 * r * atan2(sqrt(a), sqrt(1 - a))
}

// --- JSON ---------------------------------------------------------------

private fun JSONObject.optDoubleOrNull(key: String): Double? =
    if (has(key) && !isNull(key)) getDouble(key) else null

private fun JSONObject.optStringOrNull(key: String): String? =
    if (has(key) && !isNull(key)) getString(key) else null

fun CatPhoto.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("file", file)
    put("takenAt", takenAt)
    put("lat", lat ?: JSONObject.NULL)
    put("lng", lng ?: JSONObject.NULL)
    put("place", place ?: JSONObject.NULL)
}

fun photoFromJson(o: JSONObject) = CatPhoto(
    id = o.getString("id"),
    file = o.getString("file"),
    takenAt = o.getLong("takenAt"),
    lat = o.optDoubleOrNull("lat"),
    lng = o.optDoubleOrNull("lng"),
    place = o.optStringOrNull("place"),
)

fun Cat.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("createdAt", createdAt)
    put("notes", notes)
    put("palette", palette)
    put("pose", pose)
    put("source", source ?: JSONObject.NULL)
    put("photos", JSONArray().apply { photos.forEach { put(it.toJson()) } })
    put("scans", JSONArray().apply { scans.forEach { put(it.toJson()) } })
}

fun catFromJson(o: JSONObject): Cat {
    val arr = o.optJSONArray("photos") ?: JSONArray()
    val sc = o.optJSONArray("scans") ?: JSONArray()
    return Cat(
        id = o.getString("id"),
        name = o.getString("name"),
        createdAt = o.getLong("createdAt"),
        notes = o.optString("notes", ""),
        palette = o.optInt("palette", 0),
        pose = o.optString("pose", "sentado"),
        source = o.optStringOrNull("source"),
        photos = (0 until arr.length()).map { photoFromJson(arr.getJSONObject(it)) },
        scans = (0 until sc.length()).map { photoFromJson(sc.getJSONObject(it)) },
    )
}

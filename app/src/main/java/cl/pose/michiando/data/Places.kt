package cl.pose.michiando.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class Spot(val lat: Double, val lng: Double)

data class PlaceName(val street: String?, val area: String?) {
    /** "echeñique, la reina" */
    val label: String?
        get() = listOfNotNull(Names.cleanStreet(street), area?.lowercase()?.takeIf { it.isNotBlank() })
            .distinct()
            .joinToString(", ")
            .ifEmpty { null }
}

object Places {
    fun hasLocationPermission(ctx: Context): Boolean =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun current(ctx: Context): Spot? {
        if (!hasLocationPermission(ctx)) return null
        val client = LocationServices.getFusedLocationProviderClient(ctx)
        val cts = CancellationTokenSource()
        return try {
            val fresh = withTimeoutOrNull(9000) {
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
            }
            val loc = fresh ?: client.lastLocation.await()
            loc?.let { Spot(it.latitude, it.longitude) }
        } catch (e: Exception) {
            Log.w("michiando", "::location failed", e)
            null
        } finally {
            cts.cancel()
        }
    }

    suspend fun reverse(ctx: Context, lat: Double, lng: Double): PlaceName? = withContext(Dispatchers.IO) {
        try {
            if (!Geocoder.isPresent()) return@withContext null
            val geocoder = Geocoder(ctx, Locale.Builder().setLanguage("es").setRegion("CL").build())
            val addr: Address? = withTimeoutOrNull(6000) {
                if (Build.VERSION.SDK_INT >= 33) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lng, 1, object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                if (cont.isActive) cont.resume(addresses.firstOrNull())
                            }

                            override fun onError(errorMessage: String?) {
                                if (cont.isActive) cont.resume(null)
                            }
                        })
                    }
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
                }
            }
            addr?.let { PlaceName(it.thoroughfare, it.subLocality ?: it.locality) }
        } catch (e: Exception) {
            Log.w("michiando", "::geocode failed", e)
            null
        }
    }
}

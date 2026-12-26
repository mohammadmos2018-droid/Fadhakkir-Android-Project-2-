package com.fadhakkir.app.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.fadhakkir.app.data.CitiesCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.hypot

data class ResolvedLocation(
    val cityName: String,
    val countryName: String,
    val latitude: Double,
    val longitude: Double
)

object OneTimeLocationProvider {

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchSingleLocation(context: Context): Result<ResolvedLocation> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("يرجى السماح بإذن الموقع لتحديد أقرب مواقيت صلاة"))
        }

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.failure(IllegalStateException("خدمة الموقع غير متوفرة على هذا الجهاز"))

        val gpsEnabled = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val netEnabled = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

        if (!gpsEnabled && !netEnabled) {
            val cached = getBestLastKnownLocation(lm)
            if (cached != null) {
                return Result.success(reverseGeocode(context, cached.latitude, cached.longitude))
            }
            return Result.failure(IllegalStateException("يرجى تفعيل خدمة الموقع (GPS) لحظيًا ثم المحاولة مرة أخرى"))
        }

        val hasFused = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            runCatching { lm.allProviders.contains(LocationManager.FUSED_PROVIDER) }.getOrDefault(false)
        val preferredProvider = when {
            hasFused -> LocationManager.FUSED_PROVIDER
            netEnabled -> LocationManager.NETWORK_PROVIDER
            else -> LocationManager.GPS_PROVIDER
        }
        val freshLocation: Location? = withTimeoutOrNull(10000L) {
            requestOneFix(context, lm, preferredProvider)
                ?: if (netEnabled && preferredProvider != LocationManager.NETWORK_PROVIDER) {
                    requestOneFix(context, lm, LocationManager.NETWORK_PROVIDER)
                } else {
                    null
                }
                ?: if (gpsEnabled && preferredProvider != LocationManager.GPS_PROVIDER) {
                    requestOneFix(context, lm, LocationManager.GPS_PROVIDER)
                } else {
                    null
                }
        }

        val finalLoc = freshLocation ?: getBestLastKnownLocation(lm)
            ?: return Result.failure(IllegalStateException("تعذر التقاط الإحداثيات حاليًا. تأكد من تفعيل الموقع وحاول مجددًا"))

        val resolved = reverseGeocode(context, finalLoc.latitude, finalLoc.longitude)
        return Result.success(resolved)
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestOneFix(
        context: Context,
        lm: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            try {
                lm.getCurrentLocation(provider, signal, context.mainExecutor) { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { lm.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }
                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(p: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(p: String) {}
                override fun onProviderDisabled(p: String) {}
            }
            cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
            try {
                @Suppress("DEPRECATION")
                lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            } catch (_: Exception) {
                runCatching { lm.removeUpdates(listener) }
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (p in providers) {
            val loc = runCatching { lm.getLastKnownLocation(p) }.getOrNull() ?: continue
            if (best == null || loc.time > best.time) {
                best = loc
            }
        }
        return best
    }

    private suspend fun reverseGeocode(
        context: Context,
        lat: Double,
        lon: Double
    ): ResolvedLocation = withContext(Dispatchers.IO) {
        try {
            if (Geocoder.isPresent()) {
                val geocoder = Geocoder(context, Locale("ar"))
                @Suppress("DEPRECATION")
                val list = geocoder.getFromLocation(lat, lon, 1)
                val addr = list?.firstOrNull()
                if (addr != null) {
                    val city = addr.locality
                        ?: addr.subAdminArea
                        ?: addr.adminArea
                        ?: "موقعي الجغرافي"
                    val country = addr.countryName ?: "موقعي الجغرافي"
                    return@withContext ResolvedLocation(city, country, lat, lon)
                }
            }
        } catch (_: Exception) {
        }
        val nearest = CitiesCatalog.findNearest(lat, lon)
        val distDeg = hypot(nearest.latitude - lat, nearest.longitude - lon)
        if (distDeg < 0.8) {
            ResolvedLocation(nearest.nameAr, nearest.countryAr, lat, lon)
        } else {
            ResolvedLocation(
                cityName = "موقعي الحالي",
                countryName = String.format(Locale.US, "%.2f°, %.2f°", lat, lon),
                latitude = lat,
                longitude = lon
            )
        }
    }
}

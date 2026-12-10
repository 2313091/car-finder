package uk.ac.chester.carfinder.location

import android.Manifest
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.CancellationSignal
import android.os.Looper
import androidx.annotation.RequiresPermission
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationProvider(context: Context) {

    private val appContext = context.applicationContext
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    // GPS is the most accurate, the network provider is the fallback when GPS is off
    private fun bestProvider(): String? = when {
        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
        else -> null
    }

    // Asks the device for its location once.
    // Returns null when location is switched off or the device cannot get a position.
    @RequiresPermission(
        anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION]
    )
    suspend fun currentLocation(): Location? {
        val provider = bestProvider() ?: return null
        return suspendCancellableCoroutine { continuation ->
            val cancellationSignal = CancellationSignal()
            continuation.invokeOnCancellation { cancellationSignal.cancel() }
            locationManager.getCurrentLocation(
                provider,
                cancellationSignal,
                appContext.mainExecutor
            ) { location -> continuation.resume(location) }
        }
    }

    // A stream of positions that keeps arriving while something is collecting it.
    // The updates are switched off again as soon as the collector stops.
    @RequiresPermission(
        anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION]
    )
    fun locationUpdates(intervalMillis: Long = 2000L): Flow<Location> = callbackFlow {
        val provider = bestProvider()
        if (provider == null) {
            close()
            return@callbackFlow
        }
        val listener = LocationListener { location -> trySend(location) }
        locationManager.requestLocationUpdates(
            provider,
            intervalMillis,
            0f,
            listener,
            Looper.getMainLooper()
        )
        awaitClose { locationManager.removeUpdates(listener) }
    }
}

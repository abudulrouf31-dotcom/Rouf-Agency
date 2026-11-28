package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

sealed class LocationFetchResult {
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val timezoneOffsetHours: Double,
        val locationName: String
    ) : LocationFetchResult()

    data object PermissionDenied : LocationFetchResult()
    data object LocationServicesDisabled : LocationFetchResult()
    data class Error(val message: String) : LocationFetchResult()
}

object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        return hasFineLocationPermission(context) || hasCoarseLocationPermission(context)
    }

    fun hasFineLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isLocationEnabled(context: Context): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return LocationManagerCompat.isLocationEnabled(locationManager)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): LocationFetchResult {
        if (!hasLocationPermission(context)) {
            return LocationFetchResult.PermissionDenied
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val priority = if (hasFineLocationPermission(context)) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val locationServicesOn = isLocationEnabled(context)

        // Try fetching fresh location via FusedLocationProviderClient with a safe timeout
        var location: Location? = if (locationServicesOn) {
            withTimeoutOrNull(15_000L) {
                suspendCancellableCoroutine<Location?> { cont ->
                    val cancellationTokenSource = CancellationTokenSource()
                    cont.invokeOnCancellation { cancellationTokenSource.cancel() }

                    fusedClient.getCurrentLocation(priority, cancellationTokenSource.token)
                        .addOnSuccessListener { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                        .addOnCanceledListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
            }
        } else {
            null
        }

        // Fall back to last known fused location if active fix timed out or returned null
        if (location == null) {
            location = withTimeoutOrNull(5_000L) {
                suspendCancellableCoroutine<Location?> { cont ->
                    fusedClient.lastLocation
                        .addOnSuccessListener { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                        .addOnCanceledListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
            }
        }

        if (location == null) {
            return if (!locationServicesOn) {
                LocationFetchResult.LocationServicesDisabled
            } else {
                LocationFetchResult.Error("Unable to acquire location fix. Please try again.")
            }
        }

        val tzOffsetHours = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
        val resolvedName = resolveCityName(context, location.latitude, location.longitude)

        return LocationFetchResult.Success(
            latitude = location.latitude,
            longitude = location.longitude,
            timezoneOffsetHours = tzOffsetHours,
            locationName = resolvedName
        )
    }

    private suspend fun resolveCityName(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext "My Location"
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(5_000L) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
            }

            val city = address?.locality
                ?: address?.subAdminArea
                ?: address?.adminArea
            val country = address?.countryName

            when {
                !city.isNullOrBlank() && !country.isNullOrBlank() -> "$city, $country"
                !city.isNullOrBlank() -> city
                !country.isNullOrBlank() -> country
                else -> "My Location"
            }
        } catch (_: Exception) {
            "My Location"
        }
    }
}

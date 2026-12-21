package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class CityCoord(
    val nameAr: String,
    val lat: Double,
    val lng: Double,
)

object LocationHelper {

    val moroccanCities = listOf(
        CityCoord("طنجة", 35.7595, -5.8340),
        CityCoord("تطوان", 35.5889, -5.3626),
        CityCoord("وجدة", 34.6814, -1.9086),
        CityCoord("الرباط", 34.0209, -6.8416),
        CityCoord("مكناس", 33.8935, -5.5473),
        CityCoord("فاس", 34.0181, -5.0078),
        CityCoord("الدار البيضاء", 33.5731, -7.5898),
        CityCoord("أربعاء العونات", 32.6833, -8.3333),
        CityCoord("مراكش", 31.6295, -7.9811),
        CityCoord("أكادير", 30.4278, -9.5981),
        CityCoord("ورزازات", 30.9335, -6.9370),
        CityCoord("العيون", 27.1536, -13.2033),
        CityCoord("الداخلة", 23.6848, -15.9570),
    )

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun hasCameraPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    fun hasAudioPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(
        context: Context,
        onResult: (lat: Double, lng: Double) -> Unit,
        onUnavailable: () -> Unit,
    ) {
        if (!hasLocationPermission(context)) {
            onUnavailable()
            return
        }
        val client = LocationServices.getFusedLocationProviderClient(context)
        val tokenSource = CancellationTokenSource()
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    onResult(location.latitude, location.longitude)
                } else {
                    client.lastLocation
                        .addOnSuccessListener { last ->
                            if (last != null) onResult(last.latitude, last.longitude)
                            else onUnavailable()
                        }
                        .addOnFailureListener { onUnavailable() }
                }
            }
            .addOnFailureListener { onUnavailable() }
    }

    fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun formatDistanceAr(km: Double): String = when {
        km < 1.0 -> "أقل من 1 كم"
        km < 10.0 -> "على بعد ${(km * 10).roundToInt() / 10.0} كم"
        else -> "على بعد ${km.roundToInt()} كم"
    }

    fun nearestCityName(lat: Double, lng: Double): String {
        return moroccanCities.minByOrNull { distanceKm(lat, lng, it.lat, it.lng) }?.nameAr ?: "الدار البيضاء"
    }
}

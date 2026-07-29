package com.utbm.devlinkmobile.device

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await

class LocationGateway(context: Context) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun captureCurrentLocation(): Result<Pair<Double, Double>> = runCatching {
        val currentLocation = fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .await()
            ?: fusedLocationClient.lastLocation.await()
            ?: error("Location unavailable on this device.")

        currentLocation.latitude to currentLocation.longitude
    }
}


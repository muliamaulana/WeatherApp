package com.muliamaulana.weatherapp.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.muliamaulana.weatherapp.domain.location.LocationPermissionException
import com.muliamaulana.weatherapp.domain.location.LocationProvider
import com.muliamaulana.weatherapp.domain.location.LocationUnavailableException
import com.muliamaulana.weatherapp.domain.location.gpsLocation
import com.muliamaulana.weatherapp.domain.model.Location
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class FusedLocationProvider(
    private val context: Context
) : LocationProvider {

    private val client = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): Result<Location> {
        if (!hasLocationPermission()) {
            return Result.failure(LocationPermissionException())
        }

        val cancellation = CancellationTokenSource()
        return try {
            val position = client.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cancellation.token
            ).await()

            if (position != null) {
                Result.success(gpsLocation(position.latitude, position.longitude))
            } else {
                Result.failure(LocationUnavailableException())
            }
        } catch (exception: CancellationException) {
            cancellation.cancel()
            throw exception
        } catch (exception: SecurityException) {
            Result.failure(LocationPermissionException())
        } catch (exception: Exception) {
            Result.failure(LocationUnavailableException())
        }
    }

    private fun hasLocationPermission(): Boolean {
        return context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    }
}

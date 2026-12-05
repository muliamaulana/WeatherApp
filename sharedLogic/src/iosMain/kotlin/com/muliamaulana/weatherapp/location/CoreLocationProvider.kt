package com.muliamaulana.weatherapp.location

import com.muliamaulana.weatherapp.domain.location.LocationPermissionException
import com.muliamaulana.weatherapp.domain.location.LocationProvider
import com.muliamaulana.weatherapp.domain.location.LocationUnavailableException
import com.muliamaulana.weatherapp.domain.location.gpsLocation
import com.muliamaulana.weatherapp.domain.model.Location
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLLocationAccuracyKilometer
import platform.Foundation.NSError
import platform.darwin.NSObject
import kotlin.coroutines.resume

class CoreLocationProvider : LocationProvider {

    override suspend fun getCurrentLocation(): Result<Location> {
        return withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { continuation ->
                val manager = CLLocationManager()
                val delegate = LocationDelegate(manager, continuation)
                manager.delegate = delegate
                manager.desiredAccuracy = kCLLocationAccuracyKilometer
                continuation.invokeOnCancellation { delegate.release() }
                delegate.handleAuthorization()
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private class LocationDelegate(
    private val manager: CLLocationManager,
    private val continuation: CancellableContinuation<Result<Location>>
) : NSObject(), CLLocationManagerDelegateProtocol {

    private var hasAskedPermission = false
    private var hasRequestedLocation = false

    fun handleAuthorization() {
        when (manager.authorizationStatus) {
            kCLAuthorizationStatusNotDetermined -> {
                if (!hasAskedPermission) {
                    hasAskedPermission = true
                    manager.requestWhenInUseAuthorization()
                }
            }

            kCLAuthorizationStatusAuthorizedWhenInUse,
            kCLAuthorizationStatusAuthorizedAlways -> {
                if (!hasRequestedLocation) {
                    hasRequestedLocation = true
                    manager.requestLocation()
                }
            }

            else -> finish(Result.failure(LocationPermissionException()))
        }
    }

    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        handleAuthorization()
    }

    override fun locationManager(
        manager: CLLocationManager,
        didUpdateLocations: List<*>
    ) {
        val position = didUpdateLocations.lastOrNull() as? CLLocation
        if (position == null) {
            finish(Result.failure(LocationUnavailableException()))
            return
        }

        position.coordinate.useContents {
            finish(Result.success(gpsLocation(latitude, longitude)))
        }
    }

    override fun locationManager(
        manager: CLLocationManager,
        didFailWithError: NSError
    ) {
        finish(Result.failure(LocationUnavailableException()))
    }

    fun release() {
        manager.delegate = null
    }

    private fun finish(result: Result<Location>) {
        release()
        if (continuation.isActive) {
            continuation.resume(result)
        }
    }
}

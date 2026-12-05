package com.muliamaulana.weatherapp.domain.location

import com.muliamaulana.weatherapp.domain.model.Location
import kotlin.math.round

const val GPS_LOCATION_NAME = "Lokasi Saya"

fun gpsLocation(
    latitude: Double,
    longitude: Double
): Location {
    return Location(
        id = null,
        name = GPS_LOCATION_NAME,
        country = "",
        adminArea = null,
        latitude = roundToTwoDecimals(latitude),
        longitude = roundToTwoDecimals(longitude)
    )
}

private fun roundToTwoDecimals(value: Double): Double {
    return round(value * 100) / 100
}

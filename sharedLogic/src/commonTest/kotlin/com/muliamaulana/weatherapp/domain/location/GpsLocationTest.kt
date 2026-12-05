package com.muliamaulana.weatherapp.domain.location

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GpsLocationTest {

    @Test
    fun `gpsLocation rounds the coordinates to two decimals`() {
        val location = gpsLocation(
            latitude = 3.583333,
            longitude = 98.666667
        )

        assertEquals(3.58, location.latitude)
        assertEquals(98.67, location.longitude)
    }

    @Test
    fun `gpsLocation gives nearby positions the same cache key`() {
        val first = gpsLocation(-6.2088, 106.8456)
        val second = gpsLocation(-6.2091, 106.8461)

        assertEquals(first, second)
    }

    @Test
    fun `gpsLocation uses the fixed name and has no id`() {
        val location = gpsLocation(-6.2088, 106.8456)

        assertEquals(GPS_LOCATION_NAME, location.name)
        assertNull(location.id)
        assertNull(location.adminArea)
    }
}

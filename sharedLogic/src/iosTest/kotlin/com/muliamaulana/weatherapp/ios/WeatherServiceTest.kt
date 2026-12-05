package com.muliamaulana.weatherapp.ios

import com.muliamaulana.weatherapp.data.network.NetworkException
import com.muliamaulana.weatherapp.domain.location.LocationPermissionException
import com.muliamaulana.weatherapp.domain.location.LocationProvider
import com.muliamaulana.weatherapp.domain.location.gpsLocation
import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.domain.repository.LocationRepository
import com.muliamaulana.weatherapp.domain.repository.WeatherRepository
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.domain.usecase.SearchLocationUseCase
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class WeatherServiceTest {

    private class FakeWeatherRepository(
        private val result: Result<Weather>
    ) : WeatherRepository {
        val requests = mutableListOf<Pair<Double, Double>>()

        override suspend fun getForecast(
            latitude: Double,
            longitude: Double
        ): Result<Weather> {
            requests += latitude to longitude
            return result
        }
    }

    private class FakeLocationRepository(
        private val result: Result<List<Location>>
    ) : LocationRepository {
        val queries = mutableListOf<String>()

        override suspend fun searchLocation(
            query: String
        ): Result<List<Location>> {
            queries += query
            return result
        }
    }

    private class FakeLocationProvider(
        private val result: Result<Location>
    ) : LocationProvider {
        override suspend fun getCurrentLocation(): Result<Location> = result
    }

    private val medan = Location(
        id = 1214520,
        name = "Kota Medan",
        country = "Indonesia",
        adminArea = "Sumatera Utara",
        latitude = 3.58333,
        longitude = 98.66667
    )

    private fun createService(
        weatherRepository: WeatherRepository = FakeWeatherRepository(
            Result.failure(IllegalStateException("not used"))
        ),
        locationRepository: LocationRepository = FakeLocationRepository(
            Result.success(emptyList())
        ),
        locationProvider: LocationProvider = FakeLocationProvider(
            Result.success(gpsLocation(-6.2088, 106.8456))
        )
    ) = WeatherService(
        getWeatherUseCase = GetWeatherUseCase(weatherRepository),
        searchLocationUseCase = SearchLocationUseCase(locationRepository),
        locationProvider = locationProvider
    )

    @Test
    fun `getWeather returns the weather on success`() = runTest {
        val weather = Weather(
            latitude = -6.2088,
            longitude = 106.8456,
            temperature = 30.5,
            weatherCode = 1
        )
        val repository = FakeWeatherRepository(Result.success(weather))
        val service = createService(weatherRepository = repository)

        val result = service.getWeather(
            latitude = -6.2088,
            longitude = 106.8456
        )

        assertEquals(weather, result)
        assertEquals(listOf(-6.2088 to 106.8456), repository.requests)
    }

    @Test
    fun `getWeather throws the error from the repository`() = runTest {
        val error = NetworkException(IOException("Unable to resolve host"))
        val repository = FakeWeatherRepository(Result.failure(error))
        val service = createService(weatherRepository = repository)

        val thrown = assertFailsWith<NetworkException> {
            service.getWeather(
                latitude = -6.2088,
                longitude = 106.8456
            )
        }

        assertEquals(error.message, thrown.message)
    }

    @Test
    fun `searchLocation returns the locations on success`() = runTest {
        val repository = FakeLocationRepository(Result.success(listOf(medan)))
        val service = createService(locationRepository = repository)

        val result = service.searchLocation(" Medan ")

        assertEquals(listOf(medan), result)
        assertEquals(listOf("Medan"), repository.queries)
    }

    @Test
    fun `searchLocation skips the request for a short query`() = runTest {
        val repository = FakeLocationRepository(Result.success(listOf(medan)))
        val service = createService(locationRepository = repository)

        val result = service.searchLocation("M")

        assertTrue(result.isEmpty())
        assertTrue(repository.queries.isEmpty())
    }

    @Test
    fun `searchLocation throws the error from the repository`() = runTest {
        val error = NetworkException(IOException("Unable to resolve host"))
        val repository = FakeLocationRepository(Result.failure(error))
        val service = createService(locationRepository = repository)

        val thrown = assertFailsWith<NetworkException> {
            service.searchLocation("Medan")
        }

        assertEquals(error.message, thrown.message)
    }

    @Test
    fun `getCurrentLocation returns the GPS location`() = runTest {
        val gps = gpsLocation(3.583333, 98.666667)
        val service = createService(
            locationProvider = FakeLocationProvider(Result.success(gps))
        )

        assertEquals(gps, service.getCurrentLocation())
    }

    @Test
    fun `getCurrentLocation throws when the permission is missing`() = runTest {
        val service = createService(
            locationProvider = FakeLocationProvider(
                Result.failure(LocationPermissionException())
            )
        )

        assertFailsWith<LocationPermissionException> {
            service.getCurrentLocation()
        }
    }
}

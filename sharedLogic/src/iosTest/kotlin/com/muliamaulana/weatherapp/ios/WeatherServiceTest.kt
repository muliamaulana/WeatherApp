package com.muliamaulana.weatherapp.ios

import com.muliamaulana.weatherapp.data.network.NetworkException
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.domain.repository.WeatherRepository
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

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

    @Test
    fun `getWeather returns the weather on success`() = runTest {
        val weather = Weather(
            latitude = -6.2088,
            longitude = 106.8456,
            temperature = 30.5,
            weatherCode = 1
        )
        val repository = FakeWeatherRepository(Result.success(weather))
        val service = WeatherService(GetWeatherUseCase(repository))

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
        val service = WeatherService(GetWeatherUseCase(repository))

        val thrown = assertFailsWith<NetworkException> {
            service.getWeather(
                latitude = -6.2088,
                longitude = 106.8456
            )
        }

        assertEquals(error.message, thrown.message)
    }
}

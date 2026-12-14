package com.muliamaulana.weatherapp.domain.usecase

import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.domain.repository.WeatherRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class GetWeatherUseCaseTest {

    private class FakeWeatherRepository(
        private val result: Result<Weather>
    ) : WeatherRepository {
        val calls = mutableListOf<Pair<Double, Double>>()

        override suspend fun getForecast(
            latitude: Double,
            longitude: Double
        ): Result<Weather> {
            calls += latitude to longitude
            return result
        }
    }

    @Test
    fun `coordinates are passed to the repository`() = runTest {
        val repository = FakeWeatherRepository(
            Result.success(
                Weather(
                    latitude = 3.58,
                    longitude = 98.67,
                    temperature = 29.0,
                    weatherCode = 3
                )
            )
        )
        val useCase = GetWeatherUseCase(repository)

        val result = useCase(
            latitude = 3.58,
            longitude = 98.67
        )

        assertEquals(listOf(3.58 to 98.67), repository.calls)
        assertEquals(29.0, result.getOrThrow().temperature)
    }

    @Test
    fun `repository failure is returned unchanged`() = runTest {
        val error = IllegalStateException("Server mengalami masalah")
        val useCase = GetWeatherUseCase(
            FakeWeatherRepository(Result.failure(error))
        )

        val result = useCase(
            latitude = 3.58,
            longitude = 98.67
        )

        assertSame(error, result.exceptionOrNull())
    }
}

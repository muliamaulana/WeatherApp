package com.muliamaulana.weatherapp.data.mapper

import com.muliamaulana.weatherapp.data.dto.CurrentWeatherDto
import com.muliamaulana.weatherapp.data.dto.DailyForecastDto
import com.muliamaulana.weatherapp.data.dto.ForecastResponse
import com.muliamaulana.weatherapp.domain.model.DailyForecast
import kotlin.test.Test
import kotlin.test.assertEquals

class ForecastMapperTest {

    private val current = CurrentWeatherDto(
        temperature = 30.5,
        weatherCode = 1
    )

    @Test
    fun `toDomain maps daily forecasts in order`() {
        val response = ForecastResponse(
            latitude = 3.58,
            longitude = 98.67,
            current = current,
            daily = DailyForecastDto(
                time = listOf("2026-12-04", "2026-12-05"),
                weatherCodes = listOf(95, 3),
                maxTemperatures = listOf(31.0, 30.9),
                minTemperatures = listOf(24.3, 23.9)
            )
        )

        val weather = response.toDomain()

        assertEquals(
            listOf(
                DailyForecast(
                    date = "2026-12-04",
                    weatherCode = 95,
                    temperatureMax = 31.0,
                    temperatureMin = 24.3
                ),
                DailyForecast(
                    date = "2026-12-05",
                    weatherCode = 3,
                    temperatureMax = 30.9,
                    temperatureMin = 23.9
                )
            ),
            weather.dailyForecasts
        )
    }

    @Test
    fun `toDomain returns no forecasts when daily is missing`() {
        val response = ForecastResponse(
            latitude = 3.58,
            longitude = 98.67,
            current = current
        )

        assertEquals(emptyList(), response.toDomain().dailyForecasts)
    }

    @Test
    fun `toDomain stops at the shortest daily list`() {
        val daily = DailyForecastDto(
            time = listOf("2026-12-04", "2026-12-05", "2026-12-06"),
            weatherCodes = listOf(95, 3),
            maxTemperatures = listOf(31.0, 30.9, 30.8),
            minTemperatures = listOf(24.3, 23.9, 23.9)
        )

        assertEquals(2, daily.toDomain().size)
    }
}

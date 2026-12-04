package com.muliamaulana.weatherapp.presentation.weather

import com.muliamaulana.weatherapp.domain.model.Weather
import org.junit.Test
import kotlin.test.assertEquals

class CurrentWeatherUiModelTest {

    @Test
    fun `toUiModel maps Weather domain model to CurrentWeatherUiModel`() {
        val weather = Weather(
            latitude = -6.2088,
            longitude = 106.8456,
            temperature = 31.0,
            weatherCode = 0,
            humidity = 70,
            windSpeed = 12.5
        )

        val uiModel = weather.toUiModel(locationName = "Jakarta")

        assertEquals("Jakarta", uiModel.locationName)
        assertEquals(31.0, uiModel.temperature)
        assertEquals(0, uiModel.weatherCode)
        assertEquals(70, uiModel.humidity)
        assertEquals(12.5, uiModel.windSpeed)
    }
}

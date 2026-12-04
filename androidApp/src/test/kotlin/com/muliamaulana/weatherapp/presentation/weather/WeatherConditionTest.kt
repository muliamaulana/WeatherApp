package com.muliamaulana.weatherapp.presentation.weather

import com.muliamaulana.weatherapp.domain.model.Weather
import org.junit.Test
import kotlin.test.assertEquals

class WeatherConditionTest {

    @Test
    fun `mapWeatherCode maps clear sky correctly`() {
        val condition = mapWeatherCode(0)
        assertEquals("Cerah", condition.description)
        assertEquals("☀️", condition.icon)
    }

    @Test
    fun `mapWeatherCode maps partly cloudy correctly`() {
        val condition = mapWeatherCode(2)
        assertEquals("Berawan sebagian", condition.description)
        assertEquals("⛅", condition.icon)
    }

    @Test
    fun `mapWeatherCode maps rain codes correctly`() {
        val rain1 = mapWeatherCode(61)
        val rain2 = mapWeatherCode(63)
        val rain3 = mapWeatherCode(65)

        assertEquals("Hujan", rain1.description)
        assertEquals("🌧️", rain1.icon)
        assertEquals("Hujan", rain2.description)
        assertEquals("Hujan", rain3.description)
    }

    @Test
    fun `mapWeatherCode maps unknown code to fallback`() {
        val fallback = mapWeatherCode(999)
        assertEquals("Kondisi tidak diketahui", fallback.description)
        assertEquals("🌡️", fallback.icon)
    }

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

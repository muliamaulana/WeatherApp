package com.muliamaulana.weatherapp.presentation.weather

import com.muliamaulana.weatherapp.domain.model.Weather

data class CurrentWeatherUiModel(
    val locationName: String,
    val temperature: Double,
    val weatherCode: Int,
    val humidity: Int,
    val windSpeed: Double
)

fun Weather.toUiModel(locationName: String): CurrentWeatherUiModel {
    return CurrentWeatherUiModel(
        locationName = locationName,
        temperature = temperature,
        weatherCode = weatherCode,
        humidity = humidity,
        windSpeed = windSpeed
    )
}

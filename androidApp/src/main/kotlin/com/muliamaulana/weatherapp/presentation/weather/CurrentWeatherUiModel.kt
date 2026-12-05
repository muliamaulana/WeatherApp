package com.muliamaulana.weatherapp.presentation.weather

import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.domain.util.formatOfflineLabel
import com.muliamaulana.weatherapp.presentation.forecast.DailyForecastUiModel
import com.muliamaulana.weatherapp.presentation.forecast.toUiModels

data class CurrentWeatherUiModel(
    val locationName: String,
    val temperature: Double,
    val weatherCode: Int,
    val humidity: Int,
    val windSpeed: Double,
    val dailyForecasts: List<DailyForecastUiModel> = emptyList(),
    val offlineLabel: String? = null
)

fun Weather.toUiModel(locationName: String): CurrentWeatherUiModel {
    return CurrentWeatherUiModel(
        locationName = locationName,
        temperature = temperature,
        weatherCode = weatherCode,
        humidity = humidity,
        windSpeed = windSpeed,
        dailyForecasts = dailyForecasts.toUiModels(),
        offlineLabel = cachedAt?.let { formatOfflineLabel(it) }
    )
}

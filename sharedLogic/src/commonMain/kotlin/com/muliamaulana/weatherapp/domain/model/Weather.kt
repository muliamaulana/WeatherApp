package com.muliamaulana.weatherapp.domain.model

data class Weather(
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val weatherCode: Int,
    val humidity: Int = 0,
    val windSpeed: Double = 0.0,
    val dailyForecasts: List<DailyForecast> = emptyList(),
    val cachedAt: Long? = null
)

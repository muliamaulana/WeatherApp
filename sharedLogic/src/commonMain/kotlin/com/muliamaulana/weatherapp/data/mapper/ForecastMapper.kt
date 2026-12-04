package com.muliamaulana.weatherapp.data.mapper

import com.muliamaulana.weatherapp.data.dto.DailyForecastDto
import com.muliamaulana.weatherapp.data.dto.ForecastResponse
import com.muliamaulana.weatherapp.domain.model.DailyForecast
import com.muliamaulana.weatherapp.domain.model.Weather

fun ForecastResponse.toDomain(): Weather {
    return Weather(
        latitude = latitude,
        longitude = longitude,
        temperature = current.temperature,
        weatherCode = current.weatherCode,
        humidity = current.relativeHumidity,
        windSpeed = current.windSpeed,
        dailyForecasts = daily?.toDomain().orEmpty()
    )
}

fun DailyForecastDto.toDomain(): List<DailyForecast> {
    val count = minOf(
        time.size,
        weatherCodes.size,
        maxTemperatures.size,
        minTemperatures.size
    )
    return List(count) { index ->
        DailyForecast(
            date = time[index],
            weatherCode = weatherCodes[index],
            temperatureMax = maxTemperatures[index],
            temperatureMin = minTemperatures[index]
        )
    }
}

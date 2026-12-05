package com.muliamaulana.weatherapp.data.local

import com.muliamaulana.weatherapp.domain.model.DailyForecast
import com.muliamaulana.weatherapp.domain.model.Weather
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class WeatherLocalDataSource(
    database: WeatherDatabase
) {
    private val queries = database.weatherCacheQueries

    suspend fun getWeather(
        latitude: Double,
        longitude: Double,
        today: String
    ): Weather? = withContext(Dispatchers.IO) {
        val weather = queries.selectWeather(latitude, longitude)
            .executeAsOneOrNull()
            ?: return@withContext null

        val dailyForecasts = queries.selectDailyForecasts(latitude, longitude, today)
            .executeAsList()

        weather.toDomain(dailyForecasts)
    }

    suspend fun saveWeather(
        latitude: Double,
        longitude: Double,
        weather: Weather,
        updatedAt: Long
    ) = withContext(Dispatchers.IO) {
        queries.transaction {
            queries.insertWeather(
                WeatherEntity(
                    latitude = latitude,
                    longitude = longitude,
                    temperature = weather.temperature,
                    weatherCode = weather.weatherCode.toLong(),
                    humidity = weather.humidity.toLong(),
                    windSpeed = weather.windSpeed,
                    updatedAt = updatedAt
                )
            )
            queries.deleteDailyForecasts(latitude, longitude)
            weather.dailyForecasts.forEach { forecast ->
                queries.insertDailyForecast(
                    DailyForecastEntity(
                        latitude = latitude,
                        longitude = longitude,
                        date = forecast.date,
                        weatherCode = forecast.weatherCode.toLong(),
                        temperatureMax = forecast.temperatureMax,
                        temperatureMin = forecast.temperatureMin
                    )
                )
            }
        }
    }
}

private fun WeatherEntity.toDomain(
    dailyForecasts: List<DailyForecastEntity>
): Weather {
    return Weather(
        latitude = latitude,
        longitude = longitude,
        temperature = temperature,
        weatherCode = weatherCode.toInt(),
        humidity = humidity.toInt(),
        windSpeed = windSpeed,
        dailyForecasts = dailyForecasts.map { forecast ->
            DailyForecast(
                date = forecast.date,
                weatherCode = forecast.weatherCode.toInt(),
                temperatureMax = forecast.temperatureMax,
                temperatureMin = forecast.temperatureMin
            )
        },
        cachedAt = updatedAt
    )
}

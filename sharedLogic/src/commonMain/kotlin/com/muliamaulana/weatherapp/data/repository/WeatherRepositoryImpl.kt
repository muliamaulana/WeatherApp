package com.muliamaulana.weatherapp.data.repository

import com.muliamaulana.weatherapp.data.local.WeatherLocalDataSource
import com.muliamaulana.weatherapp.data.mapper.toDomain
import com.muliamaulana.weatherapp.data.network.NetworkException
import com.muliamaulana.weatherapp.data.network.WeatherApiClient
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.domain.repository.WeatherRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlinx.io.IOException
import kotlin.time.Clock

class WeatherRepositoryImpl(
    private val api: WeatherApiClient,
    private val localDataSource: WeatherLocalDataSource,
    private val clock: Clock = Clock.System,
    private val timeZone: TimeZone = TimeZone.currentSystemDefault()
) : WeatherRepository {

    override suspend fun getForecast(
        latitude: Double,
        longitude: Double
    ): Result<Weather> {
        return try {
            val weather = api.fetchForecast(
                latitude = latitude,
                longitude = longitude
            ).toDomain()
            localDataSource.saveWeather(
                latitude = latitude,
                longitude = longitude,
                weather = weather,
                updatedAt = clock.now().toEpochMilliseconds()
            )
            Result.success(weather)
        } catch (exception: kotlinx.coroutines.CancellationException) {
            throw exception
        } catch (exception: IOException) {
            val cachedWeather = localDataSource.getWeather(
                latitude = latitude,
                longitude = longitude,
                today = clock.todayIn(timeZone).toString()
            )
            if (cachedWeather != null) {
                Result.success(cachedWeather)
            } else {
                Result.failure(NetworkException(exception))
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}

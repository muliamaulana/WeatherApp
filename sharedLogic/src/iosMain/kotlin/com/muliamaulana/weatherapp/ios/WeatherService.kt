package com.muliamaulana.weatherapp.ios

import com.muliamaulana.weatherapp.data.network.WeatherApiClient
import com.muliamaulana.weatherapp.data.repository.WeatherRepositoryImpl
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.network.HttpClientFactory

class WeatherService(
    private val getWeatherUseCase: GetWeatherUseCase
) {

    @Throws(Exception::class)
    suspend fun getWeather(
        latitude: Double,
        longitude: Double
    ): Weather {
        return getWeatherUseCase(
            latitude = latitude,
            longitude = longitude
        ).getOrThrow()
    }

    companion object {
        fun create(): WeatherService {
            val httpClient = HttpClientFactory.createHttpClient()
            val repository = WeatherRepositoryImpl(
                WeatherApiClient(httpClient)
            )
            return WeatherService(
                GetWeatherUseCase(repository)
            )
        }
    }
}

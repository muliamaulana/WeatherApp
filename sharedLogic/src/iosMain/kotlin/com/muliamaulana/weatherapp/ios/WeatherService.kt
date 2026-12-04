package com.muliamaulana.weatherapp.ios

import com.muliamaulana.weatherapp.data.network.GeocodingApiClient
import com.muliamaulana.weatherapp.data.network.WeatherApiClient
import com.muliamaulana.weatherapp.data.repository.LocationRepositoryImpl
import com.muliamaulana.weatherapp.data.repository.WeatherRepositoryImpl
import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.domain.usecase.SearchLocationUseCase
import com.muliamaulana.weatherapp.network.HttpClientFactory

class WeatherService(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val searchLocationUseCase: SearchLocationUseCase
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

    @Throws(Exception::class)
    suspend fun searchLocation(
        query: String
    ): List<Location> {
        return searchLocationUseCase(query).getOrThrow()
    }

    companion object {
        fun create(): WeatherService {
            val httpClient = HttpClientFactory.createHttpClient()
            val weatherRepository = WeatherRepositoryImpl(
                WeatherApiClient(httpClient)
            )
            val locationRepository = LocationRepositoryImpl(
                GeocodingApiClient(httpClient)
            )
            return WeatherService(
                getWeatherUseCase = GetWeatherUseCase(weatherRepository),
                searchLocationUseCase = SearchLocationUseCase(locationRepository)
            )
        }
    }
}

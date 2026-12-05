package com.muliamaulana.weatherapp.ios

import com.muliamaulana.weatherapp.domain.location.LocationProvider
import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.domain.usecase.SearchLocationUseCase

class WeatherService(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val searchLocationUseCase: SearchLocationUseCase,
    private val locationProvider: LocationProvider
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

    @Throws(Exception::class)
    suspend fun getCurrentLocation(): Location {
        return locationProvider.getCurrentLocation().getOrThrow()
    }
}

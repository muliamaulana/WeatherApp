package com.muliamaulana.weatherapp.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.muliamaulana.weatherapp.data.local.DataStoreLastLocationStore
import com.muliamaulana.weatherapp.data.local.LastLocationStore
import com.muliamaulana.weatherapp.data.local.locationDataStore
import com.muliamaulana.weatherapp.data.network.GeocodingApiClient
import com.muliamaulana.weatherapp.data.network.WeatherApiClient
import com.muliamaulana.weatherapp.data.repository.LocationRepositoryImpl
import com.muliamaulana.weatherapp.data.repository.WeatherRepositoryImpl
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.domain.usecase.SearchLocationUseCase
import com.muliamaulana.weatherapp.network.HttpClientFactory

class WeatherViewModelFactory(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val searchLocationUseCase: SearchLocationUseCase,
    private val lastLocationStore: LastLocationStore
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(
                WeatherViewModel::class.java
            )
        ) {
            @Suppress("UNCHECKED_CAST")
            return WeatherViewModel(
                getWeatherUseCase,
                searchLocationUseCase,
                lastLocationStore
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }

    companion object {
        private val httpClient by lazy { HttpClientFactory.createHttpClient() }
        private val weatherApiClient by lazy { WeatherApiClient(httpClient) }
        private val weatherRepository by lazy { WeatherRepositoryImpl(weatherApiClient) }
        private val geocodingApiClient by lazy { GeocodingApiClient(httpClient) }
        private val locationRepository by lazy { LocationRepositoryImpl(geocodingApiClient) }
        val getWeatherUseCase by lazy { GetWeatherUseCase(weatherRepository) }
        val searchLocationUseCase by lazy { SearchLocationUseCase(locationRepository) }

        fun create(context: Context): WeatherViewModelFactory {
            return WeatherViewModelFactory(
                getWeatherUseCase = getWeatherUseCase,
                searchLocationUseCase = searchLocationUseCase,
                lastLocationStore = DataStoreLastLocationStore(
                    context.applicationContext.locationDataStore
                )
            )
        }
    }
}

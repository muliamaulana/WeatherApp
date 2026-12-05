package com.muliamaulana.weatherapp.di

import com.muliamaulana.weatherapp.data.local.DataStoreLastLocationStore
import com.muliamaulana.weatherapp.data.local.LastLocationStore
import com.muliamaulana.weatherapp.data.local.locationDataStore
import com.muliamaulana.weatherapp.presentation.WeatherViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val androidModule = module {
    single<LastLocationStore> {
        DataStoreLastLocationStore(
            androidContext().locationDataStore
        )
    }
    viewModel {
        WeatherViewModel(
            getWeatherUseCase = get(),
            searchLocationUseCase = get(),
            lastLocationStore = get(),
            locationProvider = get()
        )
    }
}

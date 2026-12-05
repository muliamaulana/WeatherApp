package com.muliamaulana.weatherapp.di

import com.muliamaulana.weatherapp.data.local.WeatherDatabase
import com.muliamaulana.weatherapp.data.local.WeatherLocalDataSource
import com.muliamaulana.weatherapp.data.network.GeocodingApiClient
import com.muliamaulana.weatherapp.data.network.WeatherApiClient
import com.muliamaulana.weatherapp.data.repository.LocationRepositoryImpl
import com.muliamaulana.weatherapp.data.repository.WeatherRepositoryImpl
import com.muliamaulana.weatherapp.domain.repository.LocationRepository
import com.muliamaulana.weatherapp.domain.repository.WeatherRepository
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.domain.usecase.SearchLocationUseCase
import com.muliamaulana.weatherapp.network.createHttpClient
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val sharedModule = module {
    single { createHttpClient() }
    single { WeatherApiClient(get()) }
    single { GeocodingApiClient(get()) }
    single { WeatherDatabase(get()) }
    single { WeatherLocalDataSource(get()) }
    single<WeatherRepository> { WeatherRepositoryImpl(get(), get()) }
    single<LocationRepository> { LocationRepositoryImpl(get()) }
    factory { GetWeatherUseCase(get()) }
    factory { SearchLocationUseCase(get()) }
}

fun initKoin(
    appDeclaration: KoinAppDeclaration = {}
): KoinApplication {
    return startKoin {
        modules(sharedModule, platformModule())
        appDeclaration()
    }
}

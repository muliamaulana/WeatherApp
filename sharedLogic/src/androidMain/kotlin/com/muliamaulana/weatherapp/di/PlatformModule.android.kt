package com.muliamaulana.weatherapp.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.muliamaulana.weatherapp.data.local.WeatherDatabase
import com.muliamaulana.weatherapp.domain.location.LocationProvider
import com.muliamaulana.weatherapp.location.FusedLocationProvider
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<SqlDriver> {
        AndroidSqliteDriver(
            schema = WeatherDatabase.Schema,
            context = get(),
            name = "weather.db"
        )
    }
    single<LocationProvider> { FusedLocationProvider(get()) }
}

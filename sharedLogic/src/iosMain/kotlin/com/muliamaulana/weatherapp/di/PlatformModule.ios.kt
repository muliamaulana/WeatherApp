package com.muliamaulana.weatherapp.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.muliamaulana.weatherapp.data.local.WeatherDatabase
import com.muliamaulana.weatherapp.domain.location.LocationProvider
import com.muliamaulana.weatherapp.location.CoreLocationProvider
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<SqlDriver> {
        NativeSqliteDriver(
            schema = WeatherDatabase.Schema,
            name = "weather.db"
        )
    }
    single<LocationProvider> { CoreLocationProvider() }
}

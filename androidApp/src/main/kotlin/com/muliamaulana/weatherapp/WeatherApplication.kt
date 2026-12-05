package com.muliamaulana.weatherapp

import android.app.Application
import com.muliamaulana.weatherapp.di.androidModule
import com.muliamaulana.weatherapp.di.initKoin
import com.muliamaulana.weatherapp.refresh.WeatherRefreshScheduler
import org.koin.android.ext.koin.androidContext

class WeatherApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@WeatherApplication)
            modules(androidModule)
        }
        WeatherRefreshScheduler.schedule(this)
    }
}

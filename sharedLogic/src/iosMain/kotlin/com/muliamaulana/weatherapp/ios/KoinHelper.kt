package com.muliamaulana.weatherapp.ios

import com.muliamaulana.weatherapp.di.initKoin
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

val iosModule = module {
    factory { WeatherService(get(), get(), get()) }
}

object KoinHelper : KoinComponent {

    fun start() {
        if (KoinPlatform.getKoinOrNull() == null) {
            initKoin {
                modules(iosModule)
            }
        }
    }

    fun weatherService(): WeatherService {
        start()
        return get()
    }
}

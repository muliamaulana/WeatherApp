package com.muliamaulana.weatherapp.di

import com.muliamaulana.weatherapp.domain.repository.WeatherRepository
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.domain.usecase.SearchLocationUseCase
import io.ktor.client.HttpClient
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class SharedModuleTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `sharedModule provides the use cases`() {
        val koin = initKoin().koin

        assertNotNull(koin.get<GetWeatherUseCase>())
        assertNotNull(koin.get<SearchLocationUseCase>())
    }

    @Test
    fun `single definitions are shared and factory definitions are new`() {
        val koin = initKoin().koin

        assertSame(koin.get<HttpClient>(), koin.get<HttpClient>())
        assertSame(koin.get<WeatherRepository>(), koin.get<WeatherRepository>())
        assertNotSame(koin.get<GetWeatherUseCase>(), koin.get<GetWeatherUseCase>())
    }
}

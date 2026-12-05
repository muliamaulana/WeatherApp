package com.muliamaulana.weatherapp.di

import app.cash.sqldelight.db.SqlDriver
import com.muliamaulana.weatherapp.data.local.createTestSqlDriver
import com.muliamaulana.weatherapp.domain.repository.WeatherRepository
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.domain.usecase.SearchLocationUseCase
import io.ktor.client.HttpClient
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class SharedModuleTest {

    private val testDatabaseModule = module {
        single<SqlDriver> { createTestSqlDriver() }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `sharedModule provides the use cases`() {
        val koin = initKoin { modules(testDatabaseModule) }.koin

        assertNotNull(koin.get<GetWeatherUseCase>())
        assertNotNull(koin.get<SearchLocationUseCase>())
    }

    @Test
    fun `single definitions are shared and factory definitions are new`() {
        val koin = initKoin { modules(testDatabaseModule) }.koin

        assertSame(koin.get<HttpClient>(), koin.get<HttpClient>())
        assertSame(koin.get<WeatherRepository>(), koin.get<WeatherRepository>())
        assertNotSame(koin.get<GetWeatherUseCase>(), koin.get<GetWeatherUseCase>())
    }
}

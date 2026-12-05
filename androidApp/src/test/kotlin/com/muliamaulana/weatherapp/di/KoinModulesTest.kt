package com.muliamaulana.weatherapp.di

import android.content.Context
import androidx.datastore.core.DataStore
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.datetime.TimeZone
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.time.Clock

class KoinModulesTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `shared and android modules can create every definition`() {
        module {
            includes(sharedModule, platformModule(), androidModule)
        }.verify(
            extraTypes = listOf(
                Context::class,
                DataStore::class,
                HttpClientEngine::class,
                HttpClientConfig::class,
                Clock::class,
                TimeZone::class
            )
        )
    }
}

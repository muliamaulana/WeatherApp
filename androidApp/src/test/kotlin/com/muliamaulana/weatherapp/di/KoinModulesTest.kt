package com.muliamaulana.weatherapp.di

import androidx.datastore.core.DataStore
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify

class KoinModulesTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `shared and android modules can create every definition`() {
        module {
            includes(sharedModule, androidModule)
        }.verify(
            extraTypes = listOf(
                DataStore::class,
                HttpClientEngine::class,
                HttpClientConfig::class
            )
        )
    }
}

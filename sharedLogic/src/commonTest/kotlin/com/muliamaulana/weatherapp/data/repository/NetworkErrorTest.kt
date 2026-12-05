package com.muliamaulana.weatherapp.data.repository

import com.muliamaulana.weatherapp.data.local.createTestLocalDataSource
import com.muliamaulana.weatherapp.data.network.GeocodingApiClient
import com.muliamaulana.weatherapp.data.network.NetworkException
import com.muliamaulana.weatherapp.data.network.WeatherApiClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertIs

class NetworkErrorTest {

    private fun offlineClient(): HttpClient {
        return HttpClient(
            MockEngine {
                throw IOException("Unable to resolve host")
            }
        )
    }

    @Test
    fun `getForecast returns NetworkException when offline`() = runTest {
        val httpClient = offlineClient()
        try {
            val repository = WeatherRepositoryImpl(WeatherApiClient(httpClient), createTestLocalDataSource())

            val result = repository.getForecast(
                latitude = -6.2,
                longitude = 106.8
            )

            assertIs<NetworkException>(result.exceptionOrNull())
        } finally {
            httpClient.close()
        }
    }

    @Test
    fun `searchLocation returns NetworkException when offline`() = runTest {
        val httpClient = offlineClient()
        try {
            val repository = LocationRepositoryImpl(GeocodingApiClient(httpClient))

            val result = repository.searchLocation("Medan")

            assertIs<NetworkException>(result.exceptionOrNull())
        } finally {
            httpClient.close()
        }
    }
}

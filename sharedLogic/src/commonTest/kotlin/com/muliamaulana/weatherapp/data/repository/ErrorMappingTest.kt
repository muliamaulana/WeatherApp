package com.muliamaulana.weatherapp.data.repository

import com.muliamaulana.weatherapp.data.local.createTestLocalDataSource
import com.muliamaulana.weatherapp.data.network.NetworkException
import com.muliamaulana.weatherapp.data.network.WeatherApiClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ErrorMappingTest {

    @Test
    fun `malformed response is a failure but not a NetworkException`() = runTest {
        val httpClient = HttpClient(
            MockEngine {
                respond(
                    content = "bukan json",
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        "application/json"
                    )
                )
            }
        ) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }

        try {
            val repository = WeatherRepositoryImpl(
                WeatherApiClient(httpClient),
                createTestLocalDataSource()
            )

            val result = repository.getForecast(
                latitude = 3.58,
                longitude = 98.67
            )

            assertTrue(result.isFailure)
            assertFalse(result.exceptionOrNull() is NetworkException)
        } finally {
            httpClient.close()
        }
    }
}

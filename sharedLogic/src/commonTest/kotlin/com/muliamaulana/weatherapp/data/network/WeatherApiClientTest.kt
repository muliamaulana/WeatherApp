package com.muliamaulana.weatherapp.data.network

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
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class WeatherApiClientTest {

    private fun createClient(
        engine: MockEngine,
        expectSuccess: Boolean = false
    ): HttpClient {
        return HttpClient(engine) {
            this.expectSuccess = expectSuccess

            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }
    }

    private fun respondWith(
        status: HttpStatusCode,
        content: String
    ): MockEngine {
        return MockEngine {
            respond(
                content = content,
                status = status,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    "application/json"
                )
            )
        }
    }

    @Test
    fun `fetchForecast sends the coordinates and asks for seven days`() = runTest {
        val engine = respondWith(
            status = HttpStatusCode.OK,
            content = """
                {
                  "latitude": 3.58,
                  "longitude": 98.67,
                  "current": {
                    "temperature_2m": 29.0,
                    "weather_code": 3
                  }
                }
            """.trimIndent()
        )
        val httpClient = createClient(engine)

        try {
            WeatherApiClient(httpClient).fetchForecast(
                latitude = 3.58,
                longitude = 98.67
            )

            val parameters = engine.requestHistory.single().url.parameters
            assertEquals("3.58", parameters["latitude"])
            assertEquals("98.67", parameters["longitude"])
            assertEquals("7", parameters["forecast_days"])
            assertEquals("auto", parameters["timezone"])
        } finally {
            httpClient.close()
        }
    }

    @Test
    fun `fetchForecast turns a 4xx response into a readable error`() = runTest {
        val httpClient = createClient(
            engine = respondWith(HttpStatusCode.BadRequest, """{"error": true}"""),
            expectSuccess = true
        )

        try {
            val error = assertFailsWith<IllegalStateException> {
                WeatherApiClient(httpClient).fetchForecast(
                    latitude = 3.58,
                    longitude = 98.67
                )
            }

            assertTrue(error.message.orEmpty().startsWith("Request ditolak oleh server"))
        } finally {
            httpClient.close()
        }
    }

    @Test
    fun `fetchForecast turns a 5xx response into a readable error`() = runTest {
        val httpClient = createClient(
            engine = respondWith(HttpStatusCode.InternalServerError, """{"error": true}"""),
            expectSuccess = true
        )

        try {
            val error = assertFailsWith<IllegalStateException> {
                WeatherApiClient(httpClient).fetchForecast(
                    latitude = 3.58,
                    longitude = 98.67
                )
            }

            assertTrue(error.message.orEmpty().startsWith("Server mengalami masalah"))
        } finally {
            httpClient.close()
        }
    }
}

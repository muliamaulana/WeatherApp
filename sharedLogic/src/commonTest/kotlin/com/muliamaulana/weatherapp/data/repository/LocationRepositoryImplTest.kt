package com.muliamaulana.weatherapp.data.repository

import com.muliamaulana.weatherapp.data.network.GeocodingApiClient
import com.muliamaulana.weatherapp.domain.model.Location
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
import kotlin.test.assertTrue

class LocationRepositoryImplTest {

    private fun createRepository(
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK
    ): Pair<LocationRepositoryImpl, HttpClient> {
        val mockEngine = MockEngine {
            respond(
                content = content,
                status = status,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    "application/json"
                )
            )
        }

        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }

        return LocationRepositoryImpl(GeocodingApiClient(httpClient)) to httpClient
    }

    @Test
    fun `searchLocation returns mapped locations`() = runTest {
        val (repository, httpClient) = createRepository(
            content = """
                {
                  "results": [
                    {
                      "id": 1214520,
                      "name": "Kota Medan",
                      "latitude": 3.58333,
                      "longitude": 98.66667,
                      "country": "Indonesia",
                      "admin1": "Sumatera Utara"
                    }
                  ]
                }
            """.trimIndent()
        )

        try {
            val result = repository.searchLocation("Medan")

            assertTrue(result.isSuccess)
            assertEquals(
                listOf(
                    Location(
                        id = 1214520,
                        name = "Kota Medan",
                        country = "Indonesia",
                        adminArea = "Sumatera Utara",
                        latitude = 3.58333,
                        longitude = 98.66667
                    )
                ),
                result.getOrThrow()
            )
        } finally {
            httpClient.close()
        }
    }

    @Test
    fun `searchLocation returns empty list when nothing is found`() = runTest {
        val (repository, httpClient) = createRepository(
            content = """{"generationtime_ms": 0.2}"""
        )

        try {
            val result = repository.searchLocation("Xyzabc")

            assertTrue(result.isSuccess)
            assertEquals(emptyList(), result.getOrThrow())
        } finally {
            httpClient.close()
        }
    }

    @Test
    fun `searchLocation returns failure on server error`() = runTest {
        val (repository, httpClient) = createRepository(
            content = """{"error": true}""",
            status = HttpStatusCode.InternalServerError
        )

        try {
            val result = repository.searchLocation("Medan")

            assertTrue(result.isFailure)
        } finally {
            httpClient.close()
        }
    }
}

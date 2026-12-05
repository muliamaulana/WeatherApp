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
import kotlinx.datetime.TimeZone
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Instant

class WeatherCacheTest {

    private val forecastJson = """
        {
          "latitude": -6.2,
          "longitude": 106.8,
          "current": {
            "temperature_2m": 30.5,
            "weather_code": 1,
            "relative_humidity_2m": 75,
            "wind_speed_10m": 12.0
          },
          "daily": {
            "time": ["2026-12-04", "2026-12-05", "2026-12-06"],
            "weather_code": [61, 3, 95],
            "temperature_2m_max": [31.0, 30.9, 29.5],
            "temperature_2m_min": [24.3, 23.9, 23.1]
          }
        }
    """.trimIndent()

    private var isOnline = true

    private val httpClient = HttpClient(
        MockEngine {
            if (!isOnline) throw IOException("Unable to resolve host")
            respond(
                content = forecastJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
    ) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    private class FixedClock(var instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    private val clock = FixedClock(Instant.parse("2026-12-04T02:41:00Z"))

    private val repository = WeatherRepositoryImpl(
        api = WeatherApiClient(httpClient),
        localDataSource = createTestLocalDataSource(),
        clock = clock,
        timeZone = TimeZone.UTC
    )

    @Test
    fun `online result is returned without cachedAt`() = runTest {
        val weather = repository.getForecast(-6.2, 106.8).getOrThrow()

        assertNull(weather.cachedAt)
        assertEquals(3, weather.dailyForecasts.size)
    }

    @Test
    fun `offline returns the cached weather with its update time`() = runTest {
        repository.getForecast(-6.2, 106.8).getOrThrow()

        isOnline = false
        val cached = repository.getForecast(-6.2, 106.8).getOrThrow()

        assertEquals(30.5, cached.temperature)
        assertEquals(75, cached.humidity)
        assertEquals(Instant.parse("2026-12-04T02:41:00Z").toEpochMilliseconds(), cached.cachedAt)
    }

    @Test
    fun `cached forecast skips days that have passed`() = runTest {
        repository.getForecast(-6.2, 106.8).getOrThrow()

        isOnline = false
        clock.instant = Instant.parse("2026-12-05T01:00:00Z")
        val cached = repository.getForecast(-6.2, 106.8).getOrThrow()

        assertEquals(listOf("2026-12-05", "2026-12-06"), cached.dailyForecasts.map { it.date })
    }

    @Test
    fun `offline without cache returns NetworkException`() = runTest {
        isOnline = false

        val result = repository.getForecast(-6.2, 106.8)

        assertIs<NetworkException>(result.exceptionOrNull())
    }

    @Test
    fun `cache is stored per location`() = runTest {
        repository.getForecast(-6.2, 106.8).getOrThrow()

        isOnline = false
        val result = repository.getForecast(3.58333, 98.66667)

        assertIs<NetworkException>(result.exceptionOrNull())
    }
}

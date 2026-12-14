package com.muliamaulana.weatherapp.presentation.weather

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.muliamaulana.weatherapp.domain.model.DailyForecast
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.presentation.WeatherUiState
import com.muliamaulana.weatherapp.presentation.theme.WeatherAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CurrentWeatherScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val weather = Weather(
        latitude = -6.2088,
        longitude = 106.8456,
        temperature = 30.5,
        weatherCode = 1,
        humidity = 75,
        windSpeed = 12.0,
        dailyForecasts = listOf(
            DailyForecast(
                date = "2026-12-04",
                weatherCode = 95,
                temperatureMax = 31.0,
                temperatureMin = 24.3
            )
        )
    )

    private fun show(
        state: WeatherUiState,
        onSearchClick: () -> Unit = {},
        onMyLocationClick: () -> Unit = {},
        onForecastClick: () -> Unit = {},
        onRetry: () -> Unit = {}
    ) {
        composeRule.setContent {
            WeatherAppTheme {
                CurrentWeatherScreen(
                    state = state,
                    onSearchClick = onSearchClick,
                    onMyLocationClick = onMyLocationClick,
                    onForecastClick = onForecastClick,
                    onRetry = onRetry
                )
            }
        }
    }

    @Test
    fun loadingStateShowsTheProgressMessage() {
        show(WeatherUiState.Loading)

        composeRule.onNodeWithText("Memuat informasi cuaca...").assertIsDisplayed()
    }

    @Test
    fun successStateShowsTheWeather() {
        show(
            WeatherUiState.Success(
                weather = weather,
                locationName = "Jakarta"
            )
        )

        composeRule.onNodeWithText("Jakarta").assertIsDisplayed()
        composeRule.onNodeWithText("30°").assertIsDisplayed()
        composeRule.onNodeWithText("Cerah berawan").assertIsDisplayed()
        composeRule.onNodeWithText("75%").assertIsDisplayed()
        composeRule.onNodeWithText("12.0 km/j").assertIsDisplayed()
    }

    @Test
    fun cachedWeatherShowsTheOfflineLabel() {
        show(
            WeatherUiState.Success(
                weather = weather.copy(cachedAt = 1_765_000_000_000),
                locationName = "Jakarta"
            )
        )

        composeRule.onNodeWithText("Offline · diperbarui", substring = true).assertIsDisplayed()
    }

    @Test
    fun freshWeatherHasNoOfflineLabel() {
        show(
            WeatherUiState.Success(
                weather = weather,
                locationName = "Jakarta"
            )
        )

        composeRule.onNodeWithText("Offline", substring = true).assertDoesNotExist()
    }

    @Test
    fun errorStateShowsTheMessageAndRetries() {
        var retries = 0
        show(
            state = WeatherUiState.Error("Gagal terhubung ke server."),
            onRetry = { retries++ }
        )

        composeRule.onNodeWithText("Gagal memuat cuaca").assertIsDisplayed()
        composeRule.onNodeWithText("Gagal terhubung ke server.").assertIsDisplayed()

        composeRule.onNodeWithText("Coba Lagi").performClick()

        assertEquals(1, retries)
    }

    @Test
    fun toolbarButtonsCallTheirCallbacks() {
        var searchClicks = 0
        var locationClicks = 0
        show(
            state = WeatherUiState.Loading,
            onSearchClick = { searchClicks++ },
            onMyLocationClick = { locationClicks++ }
        )

        composeRule.onNodeWithContentDescription("Cari kota").performClick()
        composeRule.onNodeWithContentDescription("Gunakan lokasi saya").performClick()

        assertEquals(1, searchClicks)
        assertEquals(1, locationClicks)
    }

    @Test
    fun forecastLinkOpensTheDetail() {
        var forecastClicks = 0
        show(
            state = WeatherUiState.Success(
                weather = weather,
                locationName = "Jakarta"
            ),
            onForecastClick = { forecastClicks++ }
        )

        composeRule.onNodeWithText("Lihat detail 7 hari")
            .assertIsDisplayed()
            .performClick()

        assertEquals(1, forecastClicks)
    }
}

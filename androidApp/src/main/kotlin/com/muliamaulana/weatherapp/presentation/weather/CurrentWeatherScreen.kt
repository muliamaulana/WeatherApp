package com.muliamaulana.weatherapp.presentation.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.muliamaulana.weatherapp.R
import com.muliamaulana.weatherapp.domain.model.DailyForecast
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.presentation.WeatherUiState
import com.muliamaulana.weatherapp.presentation.theme.WeatherAppTheme

@Composable
fun CurrentWeatherScreen(
    state: WeatherUiState,
    onSearchClick: () -> Unit,
    onMyLocationClick: () -> Unit,
    onForecastClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(weatherBackgroundGradient()),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            WeatherUiState.Loading -> {
                LoadingContent()
            }

            is WeatherUiState.Success -> {
                WeatherContent(
                    weather = state.weather.toUiModel(
                        locationName = state.locationName
                    ),
                    onForecastClick = onForecastClick
                )
            }

            is WeatherUiState.Error -> {
                ErrorContent(
                    message = state.message,
                    onRetry = onRetry
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = onMyLocationClick
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_my_location),
                    contentDescription = "Gunakan lokasi saya",
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onSearchClick
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = "Cari kota",
                    tint = Color.White
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CurrentWeatherScreenPreview() {
    WeatherAppTheme {
        CurrentWeatherScreen(
            state = WeatherUiState.Success(
                weather = Weather(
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
                        ),
                        DailyForecast(
                            date = "2026-12-05",
                            weatherCode = 3,
                            temperatureMax = 30.9,
                            temperatureMin = 23.9
                        )
                    )
                ),
                locationName = "Jakarta"
            ),
            onSearchClick = {},
            onMyLocationClick = {},
            onForecastClick = {},
            onRetry = {}
        )
    }
}

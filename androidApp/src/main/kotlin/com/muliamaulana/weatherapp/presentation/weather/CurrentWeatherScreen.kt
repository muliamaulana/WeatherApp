package com.muliamaulana.weatherapp.presentation.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.presentation.WeatherUiState
import com.muliamaulana.weatherapp.presentation.WeatherViewModel

@Composable
fun WeatherRoute(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    CurrentWeatherScreen(
        state = state,
        onRetry = {
            viewModel.retry()
        },
        modifier = modifier
    )
}

@Composable
fun CurrentWeatherScreen(
    state: WeatherUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WeatherBackgroundGradient),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            WeatherUiState.Loading -> {
                LoadingContent()
            }
            is WeatherUiState.Success -> {
                WeatherContent(
                    weather = state.weather.toUiModel()
                )
            }
            is WeatherUiState.Error -> {
                ErrorContent(
                    message = state.message,
                    onRetry = onRetry
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CurrentWeatherScreenPreview() {
    MaterialTheme {
        CurrentWeatherScreen(
            state = WeatherUiState.Success(
                weather = Weather(
                    latitude = -6.2088,
                    longitude = 106.8456,
                    temperature = 30.5,
                    weatherCode = 1,
                    humidity = 75,
                    windSpeed = 12.0
                )
            ),
            onRetry = {}
        )
    }
}

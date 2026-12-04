package com.muliamaulana.weatherapp.presentation.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.presentation.WeatherUiState
import com.muliamaulana.weatherapp.presentation.WeatherViewModel
import com.muliamaulana.weatherapp.presentation.search.LocationSearchField
import com.muliamaulana.weatherapp.presentation.search.LocationSearchResults
import com.muliamaulana.weatherapp.presentation.search.SearchUiState

@Composable
fun WeatherRoute(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState
        .collectAsStateWithLifecycle()
    val searchState by viewModel.searchState
        .collectAsStateWithLifecycle()

    CurrentWeatherScreen(
        state = state,
        searchState = searchState,
        onQueryChange = viewModel::onQueryChange,
        onLocationSelected = viewModel::selectLocation,
        onRetry = {
            viewModel.retry()
        },
        modifier = modifier
    )
}

@Composable
fun CurrentWeatherScreen(
    state: WeatherUiState,
    searchState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onLocationSelected: (Location) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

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
                    weather = state.weather.toUiModel(
                        locationName = state.locationName
                    )
                )
            }
            is WeatherUiState.Error -> {
                ErrorContent(
                    message = state.message,
                    onRetry = onRetry
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            LocationSearchField(
                state = searchState,
                onQueryChange = onQueryChange,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(
                modifier = Modifier.height(8.dp)
            )
            LocationSearchResults(
                state = searchState,
                onLocationSelected = { location ->
                    focusManager.clearFocus()
                    onLocationSelected(location)
                },
                modifier = Modifier.fillMaxWidth()
            )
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
                ),
                locationName = "Jakarta"
            ),
            searchState = SearchUiState(),
            onQueryChange = {},
            onLocationSelected = {},
            onRetry = {}
        )
    }
}

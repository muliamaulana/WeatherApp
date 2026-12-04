package com.muliamaulana.weatherapp.presentation.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muliamaulana.weatherapp.R
import com.muliamaulana.weatherapp.domain.model.DailyForecast
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.presentation.WeatherUiState
import com.muliamaulana.weatherapp.presentation.theme.WeatherAppTheme
import com.muliamaulana.weatherapp.presentation.weather.ErrorContent
import com.muliamaulana.weatherapp.presentation.weather.LoadingContent
import com.muliamaulana.weatherapp.presentation.weather.mapWeatherCode
import com.muliamaulana.weatherapp.presentation.weather.weatherBackgroundGradient

@Composable
fun ForecastDetailScreen(
    state: WeatherUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(weatherBackgroundGradient())
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Kembali",
                    tint = Color.White
                )
            }
            Text(
                text = "Prakiraan 7 Hari",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                WeatherUiState.Loading -> {
                    LoadingContent()
                }

                is WeatherUiState.Success -> {
                    ForecastList(
                        locationName = state.locationName,
                        forecasts = state.weather.dailyForecasts.toUiModels()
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
}

@Composable
private fun ForecastList(
    locationName: String,
    forecasts: List<DailyForecastUiModel>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = locationName,
                color = Color.White,
                fontSize = 16.sp
            )
        }
        items(
            items = forecasts,
            key = { it.date }
        ) { forecast ->
            ForecastListItem(
                forecast = forecast
            )
        }
    }
}

@Composable
private fun ForecastListItem(
    forecast: DailyForecastUiModel
) {
    val condition = mapWeatherCode(
        forecast.weatherCode
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.20f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = condition.icon,
                fontSize = 32.sp
            )
            Spacer(
                modifier = Modifier.width(16.dp)
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = forecast.dayLabel,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = condition.description,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp
                )
            }
            Text(
                text = "${forecast.temperatureMax.toInt()}° / ${forecast.temperatureMin.toInt()}°",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ForecastDetailScreenPreview() {
    WeatherAppTheme {
        ForecastDetailScreen(
            state = WeatherUiState.Success(
                weather = Weather(
                    latitude = -6.2088,
                    longitude = 106.8456,
                    temperature = 30.5,
                    weatherCode = 1,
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
            onBack = {},
            onRetry = {}
        )
    }
}

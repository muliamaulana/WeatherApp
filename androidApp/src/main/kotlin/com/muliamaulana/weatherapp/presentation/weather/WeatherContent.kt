package com.muliamaulana.weatherapp.presentation.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muliamaulana.weatherapp.domain.model.mapWeatherCode
import com.muliamaulana.weatherapp.presentation.forecast.DailyForecastRow
import com.muliamaulana.weatherapp.presentation.forecast.DailyForecastUiModel
import com.muliamaulana.weatherapp.presentation.theme.WeatherAppTheme

@Composable
fun WeatherContent(
    weather: CurrentWeatherUiModel,
    onForecastClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val condition = mapWeatherCode(
        weather.weatherCode
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = weather.locationName,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        weather.offlineLabel?.let { label ->
            Text(
                text = label,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
        Spacer(
            modifier = Modifier.height(24.dp)
        )
        Text(
            text = condition.icon,
            fontSize = 96.sp
        )
        Text(
            text = "${weather.temperature.toInt()}°",
            fontSize = 88.sp,
            fontWeight = FontWeight.Light,
            color = Color.White
        )
        Text(
            text = condition.description,
            fontSize = 20.sp,
            color = Color.White
        )
        Spacer(
            modifier = Modifier.height(36.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            WeatherInfoCard(
                title = "Kelembapan",
                value = "${weather.humidity}%",
                modifier = Modifier.weight(1f)
            )
            WeatherInfoCard(
                title = "Kecepatan angin",
                value = "${weather.windSpeed} km/j",
                modifier = Modifier.weight(1f)
            )
        }

        if (weather.dailyForecasts.isNotEmpty()) {
            Spacer(
                modifier = Modifier.height(24.dp)
            )
            DailyForecastRow(
                forecasts = weather.dailyForecasts
            )
            Spacer(
                modifier = Modifier.height(8.dp)
            )
            TextButton(
                onClick = onForecastClick
            ) {
                Text(
                    text = "Lihat detail 7 hari",
                    color = Color.White
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherContentPreview() {
    WeatherAppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WeatherBackgroundGradient)
        ) {
            WeatherContent(
                weather = CurrentWeatherUiModel(
                    locationName = "Jakarta",
                    temperature = 30.5,
                    weatherCode = 1,
                    humidity = 75,
                    windSpeed = 12.0,
                    dailyForecasts = listOf(
                        DailyForecastUiModel(
                            date = "2026-12-04",
                            dayLabel = "Hari ini",
                            weatherCode = 95,
                            temperatureMax = 31.0,
                            temperatureMin = 24.3
                        )
                    )
                ),
                onForecastClick = {}
            )
        }
    }
}

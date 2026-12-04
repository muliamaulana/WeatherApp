package com.muliamaulana.weatherapp.presentation.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muliamaulana.weatherapp.presentation.theme.WeatherAppTheme
import com.muliamaulana.weatherapp.presentation.weather.WeatherBackgroundGradient
import com.muliamaulana.weatherapp.presentation.weather.mapWeatherCode

@Composable
fun DailyForecastRow(
    forecasts: List<DailyForecastUiModel>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = forecasts,
            key = { it.date }
        ) { forecast ->
            DailyForecastCard(
                forecast = forecast
            )
        }
    }
}

@Composable
private fun DailyForecastCard(
    forecast: DailyForecastUiModel
) {
    val condition = mapWeatherCode(
        forecast.weatherCode
    )
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.20f)
    ) {
        Column(
            modifier = Modifier
                .width(96.dp)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = forecast.dayLabel,
                color = Color.White,
                fontSize = 12.sp
            )
            Spacer(
                modifier = Modifier.height(4.dp)
            )
            Text(
                text = condition.icon,
                fontSize = 28.sp
            )
            Spacer(
                modifier = Modifier.height(4.dp)
            )
            Text(
                text = "${forecast.temperatureMax.toInt()}° / ${forecast.temperatureMin.toInt()}°",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview
@Composable
private fun DailyForecastRowPreview() {
    WeatherAppTheme {
        Box(
            modifier = Modifier
                .background(WeatherBackgroundGradient)
                .padding(16.dp)
        ) {
            DailyForecastRow(
                forecasts = listOf(
                    DailyForecastUiModel(
                        date = "2026-12-04",
                        dayLabel = "Hari ini",
                        weatherCode = 95,
                        temperatureMax = 31.0,
                        temperatureMin = 24.3
                    ),
                    DailyForecastUiModel(
                        date = "2026-12-05",
                        dayLabel = "Sab, 5 Des",
                        weatherCode = 3,
                        temperatureMax = 30.9,
                        temperatureMin = 23.9
                    )
                )
            )
        }
    }
}

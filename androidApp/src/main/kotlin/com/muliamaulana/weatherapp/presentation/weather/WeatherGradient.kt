package com.muliamaulana.weatherapp.presentation.weather

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val WeatherBackgroundGradient: Brush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF1565C0),
        Color(0xFF42A5F5),
        Color(0xFF90CAF9)
    )
)

val WeatherBackgroundGradientDark: Brush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0D1B2A),
        Color(0xFF1B263B),
        Color(0xFF274060)
    )
)

@Composable
fun weatherBackgroundGradient(): Brush {
    return if (isSystemInDarkTheme()) {
        WeatherBackgroundGradientDark
    } else {
        WeatherBackgroundGradient
    }
}

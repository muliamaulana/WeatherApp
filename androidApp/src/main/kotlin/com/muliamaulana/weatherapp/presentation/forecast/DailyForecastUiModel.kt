package com.muliamaulana.weatherapp.presentation.forecast

import com.muliamaulana.weatherapp.domain.model.DailyForecast
import com.muliamaulana.weatherapp.domain.util.formatForecastDate

data class DailyForecastUiModel(
    val date: String,
    val dayLabel: String,
    val weatherCode: Int,
    val temperatureMax: Double,
    val temperatureMin: Double
)

fun List<DailyForecast>.toUiModels(): List<DailyForecastUiModel> {
    return mapIndexed { index, forecast ->
        DailyForecastUiModel(
            date = forecast.date,
            dayLabel = if (index == 0) "Hari ini" else formatForecastDate(forecast.date),
            weatherCode = forecast.weatherCode,
            temperatureMax = forecast.temperatureMax,
            temperatureMin = forecast.temperatureMin
        )
    }
}

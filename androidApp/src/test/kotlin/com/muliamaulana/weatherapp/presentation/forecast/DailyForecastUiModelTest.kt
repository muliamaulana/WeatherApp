package com.muliamaulana.weatherapp.presentation.forecast

import com.muliamaulana.weatherapp.domain.model.DailyForecast
import org.junit.Test
import kotlin.test.assertEquals

class DailyForecastUiModelTest {

    @Test
    fun `first day is labelled Hari ini and the rest use the date`() {
        val forecasts = listOf(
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

        val labels = forecasts.toUiModels().map { it.dayLabel }

        assertEquals(listOf("Hari ini", "Sab, 5 Des"), labels)
    }
}

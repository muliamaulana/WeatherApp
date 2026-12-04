package com.muliamaulana.weatherapp.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals

class ForecastDateFormatterTest {

    @Test
    fun `formatForecastDate uses Indonesian day and month names`() {
        assertEquals("Sab, 5 Des", formatForecastDate("2026-12-05"))
        assertEquals("Sen, 1 Feb", formatForecastDate("2027-02-01"))
        assertEquals("Sel, 17 Agu", formatForecastDate("2027-08-17"))
    }

    @Test
    fun `forecastDayLabel uses Hari ini for the first day`() {
        assertEquals("Hari ini", forecastDayLabel(index = 0, date = "2026-12-05"))
        assertEquals("Min, 6 Des", forecastDayLabel(index = 1, date = "2026-12-06"))
    }
}

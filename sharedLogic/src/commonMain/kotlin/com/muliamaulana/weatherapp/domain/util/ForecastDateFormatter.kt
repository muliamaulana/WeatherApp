package com.muliamaulana.weatherapp.domain.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char

private val ForecastDateFormat = LocalDate.Format {
    dayOfWeek(
        DayOfWeekNames(
            listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
        )
    )
    chars(", ")
    day(padding = Padding.NONE)
    char(' ')
    monthName(
        MonthNames(
            listOf(
                "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
                "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
            )
        )
    )
}

fun formatForecastDate(date: String): String {
    return ForecastDateFormat.format(
        LocalDate.parse(date)
    )
}

fun forecastDayLabel(
    index: Int,
    date: String
): String {
    return if (index == 0) "Hari ini" else formatForecastDate(date)
}

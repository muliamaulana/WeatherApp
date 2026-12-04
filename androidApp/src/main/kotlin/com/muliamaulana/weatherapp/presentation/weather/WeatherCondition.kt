package com.muliamaulana.weatherapp.presentation.weather

data class WeatherCondition(
    val description: String,
    val icon: String
)

fun mapWeatherCode(code: Int): WeatherCondition {
    return when (code) {
        0 -> WeatherCondition(
            description = "Cerah",
            icon = "☀️"
        )
        1 -> WeatherCondition(
            description = "Cerah berawan",
            icon = "🌤️"
        )
        2 -> WeatherCondition(
            description = "Berawan sebagian",
            icon = "⛅"
        )
        3 -> WeatherCondition(
            description = "Berawan",
            icon = "☁️"
        )
        45, 48 -> WeatherCondition(
            description = "Berkabut",
            icon = "🌫️"
        )
        51, 53, 55 -> WeatherCondition(
            description = "Gerimis",
            icon = "🌦️"
        )
        56, 57 -> WeatherCondition(
            description = "Gerimis membeku",
            icon = "🌧️"
        )
        61, 63, 65 -> WeatherCondition(
            description = "Hujan",
            icon = "🌧️"
        )
        66, 67 -> WeatherCondition(
            description = "Hujan membeku",
            icon = "🌧️"
        )
        71, 73, 75, 77 -> WeatherCondition(
            description = "Salju",
            icon = "❄️"
        )
        80, 81, 82 -> WeatherCondition(
            description = "Hujan lokal",
            icon = "🌦️"
        )
        85, 86 -> WeatherCondition(
            description = "Hujan salju",
            icon = "🌨️"
        )
        95 -> WeatherCondition(
            description = "Badai petir",
            icon = "⛈️"
        )
        96, 99 -> WeatherCondition(
            description = "Badai petir dan hujan es",
            icon = "⛈️"
        )
        else -> WeatherCondition(
            description = "Kondisi tidak diketahui",
            icon = "🌡️"
        )
    }
}

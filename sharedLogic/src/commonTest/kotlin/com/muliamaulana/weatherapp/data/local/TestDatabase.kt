package com.muliamaulana.weatherapp.data.local

import app.cash.sqldelight.db.SqlDriver

expect fun createTestSqlDriver(): SqlDriver

fun createTestLocalDataSource(): WeatherLocalDataSource {
    return WeatherLocalDataSource(
        WeatherDatabase(createTestSqlDriver())
    )
}

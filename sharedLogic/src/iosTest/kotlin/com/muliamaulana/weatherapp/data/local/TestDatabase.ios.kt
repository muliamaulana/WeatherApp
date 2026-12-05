package com.muliamaulana.weatherapp.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.inMemoryDriver

actual fun createTestSqlDriver(): SqlDriver {
    return inMemoryDriver(WeatherDatabase.Schema)
}

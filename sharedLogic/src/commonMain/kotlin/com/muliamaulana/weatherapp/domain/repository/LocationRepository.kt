package com.muliamaulana.weatherapp.domain.repository

import com.muliamaulana.weatherapp.domain.model.Location

interface LocationRepository {
    suspend fun searchLocation(
        query: String
    ): Result<List<Location>>
}

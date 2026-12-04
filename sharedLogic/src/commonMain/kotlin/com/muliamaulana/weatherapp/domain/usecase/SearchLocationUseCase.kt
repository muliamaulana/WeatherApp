package com.muliamaulana.weatherapp.domain.usecase

import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.domain.repository.LocationRepository

class SearchLocationUseCase(
    private val repository: LocationRepository
) {
    suspend operator fun invoke(
        query: String
    ): Result<List<Location>> {
        val keyword = query.trim()

        if (keyword.length < MIN_QUERY_LENGTH) {
            return Result.success(emptyList())
        }

        return repository.searchLocation(keyword)
    }

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}

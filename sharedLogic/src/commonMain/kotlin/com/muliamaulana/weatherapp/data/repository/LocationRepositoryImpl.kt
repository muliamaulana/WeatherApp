package com.muliamaulana.weatherapp.data.repository

import com.muliamaulana.weatherapp.data.mapper.toDomain
import com.muliamaulana.weatherapp.data.network.GeocodingApiClient
import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.domain.repository.LocationRepository

class LocationRepositoryImpl(
    private val api: GeocodingApiClient
) : LocationRepository {

    override suspend fun searchLocation(
        query: String
    ): Result<List<Location>> {
        return try {
            Result.success(
                api.searchLocation(query).toDomain()
            )
        } catch (exception: kotlinx.coroutines.CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}

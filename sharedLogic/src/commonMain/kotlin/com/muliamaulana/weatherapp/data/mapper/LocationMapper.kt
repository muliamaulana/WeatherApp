package com.muliamaulana.weatherapp.data.mapper

import com.muliamaulana.weatherapp.data.dto.GeocodingResponse
import com.muliamaulana.weatherapp.data.dto.GeocodingResultDto
import com.muliamaulana.weatherapp.domain.model.Location

fun GeocodingResponse.toDomain(): List<Location> {
    return results.map { result ->
        result.toDomain()
    }
}

fun GeocodingResultDto.toDomain(): Location {
    return Location(
        id = id,
        name = name,
        country = country,
        adminArea = adminArea,
        latitude = latitude,
        longitude = longitude
    )
}

package com.muliamaulana.weatherapp.data.network

import com.muliamaulana.weatherapp.data.dto.GeocodingResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess

class GeocodingApiClient(
    private val httpClient: HttpClient
) {

    suspend fun searchLocation(
        query: String
    ): GeocodingResponse {
        val response = httpClient.get(
            "https://geocoding-api.open-meteo.com/v1/search"
        ) {
            parameter("name", query)
            parameter("count", 10)
            parameter("language", "id")
            parameter("format", "json")
        }

        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                "Pencarian lokasi gagal: ${response.status}"
            )
        }

        return response.body()
    }
}

package com.muliamaulana.weatherapp.domain.location

import com.muliamaulana.weatherapp.domain.model.Location

interface LocationProvider {
    suspend fun getCurrentLocation(): Result<Location>
}

class LocationPermissionException : Exception(
    "Izin lokasi belum diberikan. Aktifkan di Pengaturan."
)

class LocationUnavailableException : Exception(
    "Lokasi belum tersedia. Pastikan layanan lokasi aktif."
)

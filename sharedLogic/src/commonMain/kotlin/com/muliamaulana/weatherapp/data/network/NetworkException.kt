package com.muliamaulana.weatherapp.data.network

class NetworkException(
    cause: Throwable
) : Exception(
    "Gagal terhubung ke server. Periksa koneksi internet Anda, lalu coba lagi.",
    cause
)

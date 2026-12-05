package com.muliamaulana.weatherapp.refresh

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.muliamaulana.weatherapp.data.local.LastLocationStore
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.presentation.WeatherViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class WeatherRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val getWeatherUseCase: GetWeatherUseCase by inject()
    private val lastLocationStore: LastLocationStore by inject()

    override suspend fun doWork(): Result {
        val location = lastLocationStore.getLastLocation()
            ?: WeatherViewModel.DEFAULT_LOCATION

        return getWeatherUseCase(
            latitude = location.latitude,
            longitude = location.longitude
        ).fold(
            onSuccess = { weather ->
                // cachedAt tidak null berarti jaringan gagal dan yang kembali hanya cache lama.
                if (weather.cachedAt == null) Result.success() else Result.retry()
            },
            onFailure = { Result.retry() }
        )
    }
}

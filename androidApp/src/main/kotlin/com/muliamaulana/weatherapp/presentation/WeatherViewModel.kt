package com.muliamaulana.weatherapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muliamaulana.weatherapp.data.local.LastLocationStore
import com.muliamaulana.weatherapp.domain.location.LocationPermissionException
import com.muliamaulana.weatherapp.domain.location.LocationProvider
import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.domain.usecase.SearchLocationUseCase
import com.muliamaulana.weatherapp.presentation.search.SearchUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val searchLocationUseCase: SearchLocationUseCase,
    private val lastLocationStore: LastLocationStore,
    private val locationProvider: LocationProvider
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<WeatherUiState>(
            WeatherUiState.Loading
        )

    val uiState: StateFlow<WeatherUiState> =
        _uiState.asStateFlow()

    private val _searchState =
        MutableStateFlow(SearchUiState())

    val searchState: StateFlow<SearchUiState> =
        _searchState.asStateFlow()

    private val _locationMessage = MutableStateFlow<String?>(null)

    val locationMessage: StateFlow<String?> =
        _locationMessage.asStateFlow()

    private var currentLocation: Location = DEFAULT_LOCATION
    private var weatherJob: Job? = null
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            currentLocation = lastLocationStore.getLastLocation() ?: DEFAULT_LOCATION
            loadWeather(currentLocation)
        }
    }

    fun retry() {
        loadWeather(currentLocation)
    }

    fun onQueryChange(query: String) {
        _searchState.update {
            it.copy(
                query = query,
                isEmptyResult = false,
                errorMessage = null
            )
        }
        searchJob?.cancel()

        if (query.trim().length < SearchLocationUseCase.MIN_QUERY_LENGTH) {
            _searchState.update {
                it.copy(results = emptyList(), isSearching = false)
            }
            return
        }

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS)
            _searchState.update { it.copy(isSearching = true) }

            searchLocationUseCase(query)
                .onSuccess { locations ->
                    _searchState.update {
                        it.copy(
                            results = locations,
                            isSearching = false,
                            isEmptyResult = locations.isEmpty()
                        )
                    }
                }.onFailure { error ->
                    _searchState.update {
                        it.copy(
                            results = emptyList(),
                            isSearching = false,
                            errorMessage = error.message ?: "Gagal mencari lokasi"
                        )
                    }
                }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _searchState.value = SearchUiState()
    }

    fun selectLocation(location: Location) {
        clearSearch()

        currentLocation = location
        loadWeather(location)

        viewModelScope.launch {
            lastLocationStore.saveLastLocation(location)
        }
    }

    fun useCurrentLocation() {
        viewModelScope.launch {
            locationProvider.getCurrentLocation()
                .onSuccess { location ->
                    selectLocation(location)
                }.onFailure { error ->
                    _locationMessage.value = error.message ?: "Gagal mendapatkan lokasi"
                }
        }
    }

    fun onLocationPermissionDenied() {
        _locationMessage.value = LocationPermissionException().message
    }

    fun onLocationMessageShown() {
        _locationMessage.value = null
    }

    private fun loadWeather(location: Location) {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading

            getWeatherUseCase(
                latitude = location.latitude,
                longitude = location.longitude
            ).onSuccess { weather ->
                _uiState.value = WeatherUiState.Success(
                    weather = weather,
                    locationName = location.name
                )
            }.onFailure { error ->
                _uiState.value = WeatherUiState.Error(
                    message = error.message ?: "Terjadi kesalahan saat memuat data"
                )
            }
        }
    }

    companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 400L

        val DEFAULT_LOCATION = Location(
            id = null,
            name = "Jakarta",
            country = "Indonesia",
            adminArea = "DKI Jakarta",
            latitude = -6.2088,
            longitude = 106.8456
        )
    }
}

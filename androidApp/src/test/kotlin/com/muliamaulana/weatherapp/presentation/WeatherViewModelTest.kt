package com.muliamaulana.weatherapp.presentation

import com.muliamaulana.weatherapp.data.local.LastLocationStore
import com.muliamaulana.weatherapp.domain.location.GPS_LOCATION_NAME
import com.muliamaulana.weatherapp.domain.location.LocationPermissionException
import com.muliamaulana.weatherapp.domain.location.LocationProvider
import com.muliamaulana.weatherapp.domain.location.gpsLocation
import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.domain.model.Weather
import com.muliamaulana.weatherapp.domain.repository.LocationRepository
import com.muliamaulana.weatherapp.domain.repository.WeatherRepository
import com.muliamaulana.weatherapp.domain.usecase.GetWeatherUseCase
import com.muliamaulana.weatherapp.domain.usecase.SearchLocationUseCase
import com.muliamaulana.weatherapp.presentation.search.SearchUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val medan = Location(
        id = 1214520,
        name = "Kota Medan",
        country = "Indonesia",
        adminArea = "Sumatera Utara",
        latitude = 3.58333,
        longitude = 98.66667
    )

    private val fakeWeather = Weather(
        latitude = -6.2088,
        longitude = 106.8456,
        temperature = 30.5,
        weatherCode = 1
    )

    private lateinit var weatherRepository: FakeWeatherRepository
    private lateinit var locationRepository: FakeLocationRepository
    private lateinit var lastLocationStore: FakeLastLocationStore
    private lateinit var locationProvider: FakeLocationProvider

    @Before
    fun setUp() {
        locationProvider = FakeLocationProvider(Result.success(gpsLocation(3.583333, 98.666667)))
        Dispatchers.setMain(testDispatcher)
        weatherRepository = FakeWeatherRepository(Result.success(fakeWeather))
        locationRepository = FakeLocationRepository(Result.success(listOf(medan)))
        lastLocationStore = FakeLastLocationStore()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): WeatherViewModel {
        return WeatherViewModel(
            getWeatherUseCase = GetWeatherUseCase(weatherRepository),
            searchLocationUseCase = SearchLocationUseCase(locationRepository),
            lastLocationStore = lastLocationStore,
            locationProvider = locationProvider
        )
    }

    @Test
    fun `init loads default weather for Jakarta successfully`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        // Initial state before coroutine runs
        assertEquals(WeatherUiState.Loading, viewModel.uiState.value)

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertIs<WeatherUiState.Success>(state)
        assertEquals(fakeWeather, state.weather)
        assertEquals("Jakarta", state.locationName)
        assertEquals(listOf(-6.2088 to 106.8456), weatherRepository.requests)
    }

    @Test
    fun `init loads weather for the last saved location`() = runTest(testDispatcher) {
        lastLocationStore.location = medan

        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertIs<WeatherUiState.Success>(state)
        assertEquals("Kota Medan", state.locationName)
        assertEquals(listOf(3.58333 to 98.66667), weatherRepository.requests)
    }

    @Test
    fun `init emits Error state when usecase fails`() = runTest(testDispatcher) {
        val errorMessage = "Network timeout"
        weatherRepository.result = Result.failure(RuntimeException(errorMessage))

        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertIs<WeatherUiState.Error>(state)
        assertEquals(errorMessage, state.message)
    }

    @Test
    fun `retry triggers reloading of weather`() = runTest(testDispatcher) {
        weatherRepository.result = Result.failure(RuntimeException("Initial failure"))
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertIs<WeatherUiState.Error>(viewModel.uiState.value)

        // When repository now succeeds
        weatherRepository.result = Result.success(fakeWeather)
        viewModel.retry()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertIs<WeatherUiState.Success>(state)
        assertEquals(fakeWeather, state.weather)
    }

    @Test
    fun `search waits for the debounce before calling the API`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onQueryChange("Med")
        testDispatcher.scheduler.advanceTimeBy(200)
        viewModel.onQueryChange("Meda")
        testDispatcher.scheduler.advanceTimeBy(200)
        viewModel.onQueryChange("Medan")
        testDispatcher.scheduler.advanceTimeBy(WeatherViewModel.SEARCH_DEBOUNCE_MILLIS - 1)

        assertEquals(emptyList(), locationRepository.queries)

        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf("Medan"), locationRepository.queries)
        assertEquals(listOf(medan), viewModel.searchState.value.results)
    }

    @Test
    fun `search with one character does not call the API`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onQueryChange("M")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(emptyList(), locationRepository.queries)
        assertEquals(emptyList(), viewModel.searchState.value.results)
    }

    @Test
    fun `search without results marks the result as empty`() = runTest(testDispatcher) {
        locationRepository.result = Result.success(emptyList())
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onQueryChange("Xyzabc")
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.searchState.value.isEmptyResult)
    }

    @Test
    fun `search failure shows an error message`() = runTest(testDispatcher) {
        locationRepository.result = Result.failure(RuntimeException("Pencarian lokasi gagal"))
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onQueryChange("Medan")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Pencarian lokasi gagal", viewModel.searchState.value.errorMessage)
    }

    @Test
    fun `selectLocation loads weather, saves it and clears the search`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onQueryChange("Medan")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectLocation(medan)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertIs<WeatherUiState.Success>(state)
        assertEquals("Kota Medan", state.locationName)
        assertEquals(3.58333 to 98.66667, weatherRepository.requests.last())
        assertEquals(medan, lastLocationStore.location)
        assertEquals("", viewModel.searchState.value.query)
        assertEquals(emptyList(), viewModel.searchState.value.results)
    }

    @Test
    fun `clearSearch empties the query and results`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onQueryChange("Medan")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.clearSearch()

        assertEquals(SearchUiState(), viewModel.searchState.value)
    }

    @Test
    fun `retry uses the selected location`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.selectLocation(medan)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.retry()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(3.58333 to 98.66667, weatherRepository.requests.last())
    }

    @Test
    fun `useCurrentLocation loads weather for the GPS position and saves it`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.useCurrentLocation()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertIs<WeatherUiState.Success>(state)
        assertEquals(GPS_LOCATION_NAME, state.locationName)
        assertEquals(3.58 to 98.67, weatherRepository.requests.last())
        assertEquals(GPS_LOCATION_NAME, lastLocationStore.location?.name)
    }

    @Test
    fun `useCurrentLocation without permission shows a message and keeps the weather`() = runTest(testDispatcher) {
        locationProvider.result = Result.failure(LocationPermissionException())
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.useCurrentLocation()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(LocationPermissionException().message, viewModel.locationMessage.value)
        assertEquals(1, weatherRepository.requests.size)
        assertIs<WeatherUiState.Success>(viewModel.uiState.value)
    }

    @Test
    fun `onLocationMessageShown clears the message`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onLocationPermissionDenied()

        viewModel.onLocationMessageShown()

        assertNull(viewModel.locationMessage.value)
    }

    private class FakeLocationProvider(
        var result: Result<Location>
    ) : LocationProvider {
        override suspend fun getCurrentLocation(): Result<Location> = result
    }

    private class FakeWeatherRepository(
        var result: Result<Weather>
    ) : WeatherRepository {
        val requests = mutableListOf<Pair<Double, Double>>()

        override suspend fun getForecast(
            latitude: Double,
            longitude: Double
        ): Result<Weather> {
            requests += latitude to longitude
            return result
        }
    }

    private class FakeLocationRepository(
        var result: Result<List<Location>>
    ) : LocationRepository {
        val queries = mutableListOf<String>()

        override suspend fun searchLocation(
            query: String
        ): Result<List<Location>> {
            queries += query
            return result
        }
    }

    private class FakeLastLocationStore : LastLocationStore {
        var location: Location? = null

        override suspend fun getLastLocation(): Location? = location

        override suspend fun saveLastLocation(location: Location) {
            this.location = location
        }
    }
}

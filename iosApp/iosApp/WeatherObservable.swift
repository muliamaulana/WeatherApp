import Foundation
import SharedLogic

@MainActor
final class WeatherObservable: ObservableObject {
    @Published private(set) var state: WeatherUiState = .loading
    @Published private(set) var searchState = SearchUiState()
    @Published var locationMessage: String?

    private let service: WeatherService
    private let lastLocationStore: LastLocationStore
    private var currentLocation: Location
    private var searchTask: Task<Void, Never>?

    init(
        service: WeatherService,
        lastLocationStore: LastLocationStore
    ) {
        self.service = service
        self.lastLocationStore = lastLocationStore
        self.currentLocation = lastLocationStore.getLastLocation()
            ?? WeatherObservable.defaultLocation
    }

    func loadWeather() async {
        let location = currentLocation
        state = .loading
        do {
            let weather = try await service.getWeather(
                latitude: location.latitude,
                longitude: location.longitude
            )
            guard location == currentLocation else { return }
            state = .success(
                weather: weather,
                locationName: location.name
            )
        } catch {
            guard location == currentLocation else { return }
            state = .error(
                message: error.localizedDescription
            )
        }
    }

    func onQueryChange(_ query: String) {
        searchState.query = query
        searchState.isEmptyResult = false
        searchState.errorMessage = nil
        searchTask?.cancel()

        let keyword = query.trimmingCharacters(in: .whitespacesAndNewlines)
        if keyword.count < Int(SearchLocationUseCase.companion.MIN_QUERY_LENGTH) {
            searchState.results = []
            searchState.isSearching = false
            return
        }

        searchTask = Task {
            try? await Task.sleep(for: .milliseconds(400))
            guard !Task.isCancelled else { return }
            searchState.isSearching = true

            do {
                let locations = try await service.searchLocation(query: query)
                guard !Task.isCancelled else { return }
                searchState.results = locations
                searchState.isSearching = false
                searchState.isEmptyResult = locations.isEmpty
            } catch {
                guard !Task.isCancelled else { return }
                searchState.results = []
                searchState.isSearching = false
                searchState.errorMessage = error.localizedDescription
            }
        }
    }

    func clearSearch() {
        searchTask?.cancel()
        searchState = SearchUiState()
    }

    func selectLocation(_ location: Location) {
        clearSearch()
        currentLocation = location
        lastLocationStore.saveLastLocation(location)

        Task {
            await loadWeather()
        }
    }

    func useCurrentLocation() async {
        do {
            let location = try await service.getCurrentLocation()
            selectLocation(location)
        } catch {
            locationMessage = error.localizedDescription
        }
    }

    static let defaultLocation = Location(
        id: nil,
        name: "Jakarta",
        country: "Indonesia",
        adminArea: "DKI Jakarta",
        latitude: -6.2088,
        longitude: 106.8456
    )
}

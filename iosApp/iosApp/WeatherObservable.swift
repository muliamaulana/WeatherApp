import Foundation
import SharedLogic

@MainActor
final class WeatherObservable: ObservableObject {
    @Published private(set) var state: WeatherUiState = .loading

    private let service: WeatherService
    private let location = Location(
        id: nil,
        name: "Jakarta",
        country: "Indonesia",
        adminArea: "DKI Jakarta",
        latitude: -6.2088,
        longitude: 106.8456
    )

    init(service: WeatherService) {
        self.service = service
    }

    func loadWeather() async {
        state = .loading
        do {
            let weather = try await service.getWeather(
                latitude: location.latitude,
                longitude: location.longitude
            )
            state = .success(
                weather: weather,
                locationName: location.name
            )
        } catch {
            state = .error(
                message: error.localizedDescription
            )
        }
    }
}

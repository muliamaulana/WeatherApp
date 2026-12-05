import SwiftUI
import SharedLogic

@main
struct iOSApp: App {
    @StateObject private var weatherObservable = WeatherObservable(
        service: KoinHelper.shared.weatherService(),
        lastLocationStore: UserDefaultsLastLocationStore()
    )

    var body: some Scene {
        WindowGroup {
            CurrentWeatherView(observable: weatherObservable)
        }
    }
}

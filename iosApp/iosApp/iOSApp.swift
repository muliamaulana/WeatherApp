import SwiftUI
import SharedLogic

@main
struct iOSApp: App {
    @StateObject private var weatherObservable = WeatherObservable(
        service: WeatherService.companion.create()
    )

    var body: some Scene {
        WindowGroup {
            CurrentWeatherView(observable: weatherObservable)
        }
    }
}

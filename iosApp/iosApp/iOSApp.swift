import SwiftUI
import SharedLogic

@main
struct iOSApp: App {
    private let weatherService = WeatherService.companion.create()

    var body: some Scene {
        WindowGroup {
            ContentView(service: weatherService)
        }
    }
}

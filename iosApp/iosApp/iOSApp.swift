import SwiftUI
import SharedLogic

@main
struct iOSApp: App {
    @StateObject private var weatherObservable: WeatherObservable

    init() {
        let service = KoinHelper.shared.weatherService()
        let lastLocationStore = UserDefaultsLastLocationStore()

        BackgroundRefresh.register(
            service: service,
            lastLocationStore: lastLocationStore
        )
        _weatherObservable = StateObject(
            wrappedValue: WeatherObservable(
                service: service,
                lastLocationStore: lastLocationStore
            )
        )
    }

    @Environment(\.scenePhase) private var scenePhase

    var body: some Scene {
        WindowGroup {
            CurrentWeatherView(observable: weatherObservable)
        }
        .onChange(of: scenePhase) { _, phase in
            if phase == .background {
                BackgroundRefresh.schedule()
            }
        }
    }
}

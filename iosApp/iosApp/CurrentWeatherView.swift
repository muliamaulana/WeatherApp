import SwiftUI
import SharedLogic

struct CurrentWeatherView: View {
    @ObservedObject var observable: WeatherObservable

    var body: some View {
        ZStack {
            WeatherBackground()

            switch observable.state {
            case .loading:
                LoadingView()

            case .success(let weather, let locationName):
                WeatherContentView(
                    weather: weather,
                    locationName: locationName
                )

            case .error(let message):
                ErrorView(message: message) {
                    Task {
                        await observable.loadWeather()
                    }
                }
            }
        }
        .task {
            await observable.loadWeather()
        }
    }
}

#Preview {
    CurrentWeatherView(
        observable: WeatherObservable(
            service: WeatherService.companion.create()
        )
    )
}

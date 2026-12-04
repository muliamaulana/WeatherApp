import SwiftUI
import SharedLogic

struct CurrentWeatherView: View {
    @ObservedObject var observable: WeatherObservable
    @State private var isSearchPresented = false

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
        .overlay(alignment: .topTrailing) {
            Button {
                observable.clearSearch()
                isSearchPresented = true
            } label: {
                Image(systemName: "magnifyingglass")
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(.white)
                    .padding(16)
            }
            .accessibilityLabel("Cari kota")
        }
        .sheet(isPresented: $isSearchPresented) {
            SearchLocationView(observable: observable)
        }
        .task {
            await observable.loadWeather()
        }
    }
}

#Preview {
    CurrentWeatherView(
        observable: WeatherObservable(
            service: WeatherService.companion.create(),
            lastLocationStore: UserDefaultsLastLocationStore()
        )
    )
}

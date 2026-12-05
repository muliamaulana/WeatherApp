import SwiftUI
import SharedLogic

enum WeatherRoute: Hashable {
    case forecast
}

struct CurrentWeatherView: View {
    @ObservedObject var observable: WeatherObservable
    @State private var path: [WeatherRoute] = []
    @State private var isSearchPresented = false

    var body: some View {
        NavigationStack(path: $path) {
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
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        Task {
                            await observable.useCurrentLocation()
                        }
                    } label: {
                        Image(systemName: "location")
                    }
                    .accessibilityLabel("Gunakan lokasi saya")
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        observable.clearSearch()
                        isSearchPresented = true
                    } label: {
                        Image(systemName: "magnifyingglass")
                    }
                    .accessibilityLabel("Cari kota")
                }
            }
            .navigationDestination(for: WeatherRoute.self) { route in
                switch route {
                case .forecast:
                    ForecastDetailView(observable: observable)
                }
            }
        }
        .alert(
            "Lokasi",
            isPresented: Binding(
                get: { observable.locationMessage != nil },
                set: { if !$0 { observable.locationMessage = nil } }
            )
        ) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(observable.locationMessage ?? "")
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
            service: KoinHelper.shared.weatherService(),
            lastLocationStore: UserDefaultsLastLocationStore()
        )
    )
}

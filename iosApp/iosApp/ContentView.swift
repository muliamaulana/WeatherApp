import SwiftUI
import SharedLogic

struct ContentView: View {
    let service: WeatherService

    @State private var weather: Weather?
    @State private var errorMessage: String?

    var body: some View {
        VStack(spacing: 16) {
            if let weather {
                WeatherSummaryView(weather: weather)
            } else if let errorMessage {
                Text(errorMessage)
                    .multilineTextAlignment(.center)
                Button("Coba Lagi") {
                    Task {
                        await loadWeather()
                    }
                }
            } else {
                ProgressView()
            }
        }
        .padding()
        .task {
            await loadWeather()
        }
    }

    private func loadWeather() async {
        errorMessage = nil
        do {
            weather = try await service.getWeather(
                latitude: -6.2088,
                longitude: 106.8456
            )
        } catch {
            errorMessage = error.localizedDescription
        }
    }
}

#Preview {
    ContentView(service: WeatherService.companion.create())
}

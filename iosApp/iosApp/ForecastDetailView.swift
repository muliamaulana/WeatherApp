import SwiftUI
import SharedLogic

struct ForecastDetailView: View {
    @ObservedObject var observable: WeatherObservable

    var body: some View {
        ZStack {
            WeatherBackground()

            switch observable.state {
            case .loading:
                LoadingView()

            case .success(let weather, let locationName):
                ForecastList(
                    locationName: locationName,
                    forecasts: weather.dailyForecasts
                )

            case .error(let message):
                ErrorView(message: message) {
                    Task {
                        await observable.loadWeather()
                    }
                }
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .principal) {
                Text("Prakiraan 7 Hari")
                    .font(.headline)
                    .foregroundStyle(.white)
            }
        }
    }
}

private struct ForecastList: View {
    let locationName: String
    let forecasts: [DailyForecast]

    var body: some View {
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 12) {
                Text(locationName)
                    .font(.callout)
                ForEach(Array(forecasts.enumerated()), id: \.element.date) { index, forecast in
                    ForecastListItem(
                        dayLabel: ForecastDateFormatterKt.forecastDayLabel(
                            index: Int32(index),
                            date: forecast.date
                        ),
                        forecast: forecast
                    )
                }
            }
            .foregroundStyle(.white)
            .padding(16)
        }
    }
}

private struct ForecastListItem: View {
    let dayLabel: String
    let forecast: DailyForecast

    @Environment(\.dynamicTypeSize) private var dynamicTypeSize

    var body: some View {
        let condition = WeatherConditionKt.mapWeatherCode(
            code: forecast.weatherCode
        )
        let layout = dynamicTypeSize.isAccessibilitySize
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: 8))
            : AnyLayout(HStackLayout(spacing: 16))

        layout {
            Text(condition.icon)
                .font(.largeTitle)
            VStack(alignment: .leading, spacing: 2) {
                Text(dayLabel)
                    .font(.headline)
                Text(condition.description_)
                    .font(.subheadline)
                    .opacity(0.85)
            }
            Spacer(minLength: 8)
            Text("\(Int(forecast.temperatureMax))° / \(Int(forecast.temperatureMin))°")
                .font(.title3.bold())
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            Color.white.opacity(0.2),
            in: RoundedRectangle(cornerRadius: 20)
        )
    }
}

#Preview {
    NavigationStack {
        ForecastDetailView(
            observable: WeatherObservable(
                service: KoinHelper.shared.weatherService(),
                lastLocationStore: UserDefaultsLastLocationStore()
            )
        )
    }
}

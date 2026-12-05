import SwiftUI
import SharedLogic

struct WeatherContentView: View {
    let weather: Weather
    let locationName: String

    @Environment(\.dynamicTypeSize) private var dynamicTypeSize
    @ScaledMetric(relativeTo: .largeTitle) private var iconSize: CGFloat = 96
    @ScaledMetric(relativeTo: .largeTitle) private var temperatureSize: CGFloat = 88

    var body: some View {
        let condition = WeatherConditionKt.mapWeatherCode(
            code: weather.weatherCode
        )
        let cardLayout = dynamicTypeSize.isAccessibilitySize
            ? AnyLayout(VStackLayout(spacing: 16))
            : AnyLayout(HStackLayout(spacing: 16))

        GeometryReader { proxy in
            ScrollView {
                VStack(spacing: 0) {
                    Text(locationName)
                        .font(.title2.weight(.semibold))
                        .multilineTextAlignment(.center)
                    if let cachedAt = weather.cachedAt {
                        Text(OfflineLabelKt.formatOfflineLabel(cachedAt: cachedAt.int64Value))
                            .font(.subheadline)
                            .opacity(0.85)
                    }
                    Text(condition.icon)
                        .font(.system(size: iconSize))
                        .padding(.top, 24)
                    Text("\(Int(weather.temperature))°")
                        .font(.system(size: temperatureSize, weight: .light))
                    Text(condition.description_)
                        .font(.title3)
                    cardLayout {
                        WeatherInfoCard(
                            title: "Kelembapan",
                            value: "\(weather.humidity)%"
                        )
                        WeatherInfoCard(
                            title: "Kecepatan angin",
                            value: "\(weather.windSpeed) km/j"
                        )
                    }
                    .padding(.top, 36)

                    if !weather.dailyForecasts.isEmpty {
                        DailyForecastRow(forecasts: weather.dailyForecasts)
                            .padding(.top, 24)
                        NavigationLink(value: WeatherRoute.forecast) {
                            Text("Lihat detail 7 hari")
                                .font(.subheadline.weight(.semibold))
                                .foregroundStyle(.white)
                        }
                        .padding(.top, 8)
                    }
                }
                .foregroundStyle(.white)
                .padding(24)
                .frame(maxWidth: .infinity, minHeight: proxy.size.height)
            }
            .scrollBounceBehavior(.basedOnSize)
        }
    }
}

#Preview {
    NavigationStack {
        ZStack {
            WeatherBackground()
            WeatherContentView(
                weather: Weather(
                    latitude: -6.2088,
                    longitude: 106.8456,
                    temperature: 30.5,
                    weatherCode: 1,
                    humidity: 75,
                    windSpeed: 12.0,
                    dailyForecasts: [
                        DailyForecast(
                            date: "2026-12-05",
                            weatherCode: 95,
                            temperatureMax: 31.0,
                            temperatureMin: 24.3
                        )
                    ],
                    cachedAt: nil
                ),
                locationName: "Jakarta"
            )
        }
    }
}

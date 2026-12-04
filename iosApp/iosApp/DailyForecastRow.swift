import SwiftUI
import SharedLogic

struct DailyForecastRow: View {
    let forecasts: [DailyForecast]

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            LazyHStack(spacing: 12) {
                ForEach(Array(forecasts.enumerated()), id: \.element.date) { index, forecast in
                    DailyForecastCard(
                        dayLabel: ForecastDateFormatterKt.forecastDayLabel(
                            index: Int32(index),
                            date: forecast.date
                        ),
                        forecast: forecast
                    )
                }
            }
        }
        .fixedSize(horizontal: false, vertical: true)
    }
}

private struct DailyForecastCard: View {
    let dayLabel: String
    let forecast: DailyForecast

    var body: some View {
        let condition = WeatherConditionKt.mapWeatherCode(
            code: forecast.weatherCode
        )

        VStack(spacing: 4) {
            Text(dayLabel)
                .font(.caption)
            Text(condition.icon)
                .font(.title)
            Text("\(Int(forecast.temperatureMax))° / \(Int(forecast.temperatureMin))°")
                .font(.subheadline.weight(.semibold))
        }
        .foregroundStyle(.white)
        .padding(.vertical, 12)
        .padding(.horizontal, 8)
        .frame(minWidth: 96)
        .background(
            Color.white.opacity(0.2),
            in: RoundedRectangle(cornerRadius: 20)
        )
    }
}

#Preview {
    ZStack {
        WeatherBackground()
        DailyForecastRow(
            forecasts: [
                DailyForecast(
                    date: "2026-12-05",
                    weatherCode: 95,
                    temperatureMax: 31.0,
                    temperatureMin: 24.3
                ),
                DailyForecast(
                    date: "2026-12-06",
                    weatherCode: 3,
                    temperatureMax: 30.9,
                    temperatureMin: 23.9
                )
            ]
        )
        .padding()
    }
}

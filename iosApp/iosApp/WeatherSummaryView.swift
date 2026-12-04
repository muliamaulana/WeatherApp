import SwiftUI
import SharedLogic

struct WeatherSummaryView: View {
    let weather: Weather

    var body: some View {
        VStack(spacing: 8) {
            Text("Jakarta")
                .font(.title2)
            Text("\(Int(weather.temperature))°")
                .font(.system(size: 72, weight: .light))
            Text("Kelembapan \(weather.humidity)% · Angin \(weather.windSpeed, specifier: "%.1f") km/j")
                .foregroundStyle(.secondary)

            VStack(spacing: 12) {
                ForEach(weather.dailyForecasts.prefix(3), id: \.date) { forecast in
                    HStack {
                        Text(ForecastDateFormatterKt.formatForecastDate(date: forecast.date))
                        Spacer()
                        Text("\(Int(forecast.temperatureMax))° / \(Int(forecast.temperatureMin))°")
                    }
                }
            }
            .padding(.top, 24)
        }
    }
}

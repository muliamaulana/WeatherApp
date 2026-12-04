import SwiftUI
import SharedLogic

struct WeatherContentView: View {
    let weather: Weather
    let locationName: String

    var body: some View {
        let condition = WeatherConditionKt.mapWeatherCode(
            code: weather.weatherCode
        )

        VStack(spacing: 0) {
            Text(locationName)
                .font(.system(size: 24, weight: .semibold))
                .multilineTextAlignment(.center)
            Text(condition.icon)
                .font(.system(size: 96))
                .padding(.top, 24)
            Text("\(Int(weather.temperature))°")
                .font(.system(size: 88, weight: .light))
            Text(condition.description_)
                .font(.system(size: 20))
            HStack(spacing: 16) {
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
        }
        .foregroundStyle(.white)
        .padding(24)
    }
}

#Preview {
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
                dailyForecasts: []
            ),
            locationName: "Jakarta"
        )
    }
}

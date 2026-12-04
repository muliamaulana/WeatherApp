import SwiftUI

struct WeatherInfoCard: View {
    let title: String
    let value: String

    var body: some View {
        VStack(spacing: 8) {
            Text(title)
                .font(.system(size: 13))
            Text(value)
                .font(.system(size: 18, weight: .bold))
        }
        .foregroundStyle(.white)
        .multilineTextAlignment(.center)
        .padding(16)
        .frame(maxWidth: .infinity)
        .background(
            Color.white.opacity(0.2),
            in: RoundedRectangle(cornerRadius: 20)
        )
    }
}

#Preview {
    ZStack {
        WeatherBackground()
        WeatherInfoCard(
            title: "Kelembapan",
            value: "75%"
        )
        .padding()
    }
}

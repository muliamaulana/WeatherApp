import SwiftUI

struct WeatherInfoCard: View {
    let title: String
    let value: String

    var body: some View {
        VStack(spacing: 8) {
            Text(title)
                .font(.footnote)
            Text(value)
                .font(.headline)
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

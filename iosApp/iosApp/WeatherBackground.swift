import SwiftUI

extension Color {
    init(hex: UInt) {
        self.init(
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255
        )
    }
}

struct WeatherBackground: View {
    @Environment(\.colorScheme) private var colorScheme

    var body: some View {
        LinearGradient(
            colors: colorScheme == .dark ? darkColors : lightColors,
            startPoint: .top,
            endPoint: .bottom
        )
        .ignoresSafeArea()
    }

    private let lightColors = [
        Color(hex: 0x1565C0),
        Color(hex: 0x42A5F5),
        Color(hex: 0x90CAF9)
    ]

    private let darkColors = [
        Color(hex: 0x0D1B2A),
        Color(hex: 0x1B263B),
        Color(hex: 0x274060)
    ]
}

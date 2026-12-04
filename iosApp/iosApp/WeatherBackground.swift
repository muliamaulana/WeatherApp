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
    var body: some View {
        LinearGradient(
            colors: [
                Color(hex: 0x1565C0),
                Color(hex: 0x42A5F5),
                Color(hex: 0x90CAF9)
            ],
            startPoint: .top,
            endPoint: .bottom
        )
        .ignoresSafeArea()
    }
}

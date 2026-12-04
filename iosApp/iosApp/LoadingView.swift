import SwiftUI

struct LoadingView: View {
    var body: some View {
        VStack(spacing: 16) {
            ProgressView()
                .controlSize(.large)
                .tint(.white)
            Text("Memuat informasi cuaca...")
                .foregroundStyle(.white)
        }
    }
}

#Preview {
    ZStack {
        WeatherBackground()
        LoadingView()
    }
}

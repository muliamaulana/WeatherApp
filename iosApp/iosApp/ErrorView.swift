import SwiftUI

struct ErrorView: View {
    let message: String
    let onRetry: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            Text("🌧️")
                .font(.system(size: 64))
            Text("Gagal memuat cuaca")
                .font(.system(size: 22, weight: .bold))
                .padding(.top, 16)
            Text(message)
                .multilineTextAlignment(.center)
                .padding(.top, 8)
            Button("Coba Lagi", action: onRetry)
                .buttonStyle(.borderedProminent)
                .padding(.top, 24)
        }
        .foregroundStyle(.white)
        .padding(24)
    }
}

#Preview {
    ZStack {
        WeatherBackground()
        ErrorView(
            message: "Gagal terhubung ke server. Periksa koneksi internet Anda, lalu coba lagi.",
            onRetry: {}
        )
    }
}

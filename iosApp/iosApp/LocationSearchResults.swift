import SwiftUI
import SharedLogic

struct LocationSearchResults: View {
    let state: SearchUiState
    let onLocationSelected: (Location) -> Void

    var body: some View {
        List(state.results, id: \.self) { location in
            Button {
                onLocationSelected(location)
            } label: {
                VStack(alignment: .leading, spacing: 4) {
                    Text(location.name)
                        .font(.body.weight(.semibold))
                    Text(regionLabel(of: location))
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }
            }
            .tint(.primary)
        }
        .overlay {
            if state.isSearching {
                ProgressView()
            } else if let message = state.errorMessage {
                ContentUnavailableView(
                    "Gagal mencari lokasi",
                    systemImage: "wifi.exclamationmark",
                    description: Text(message)
                )
            } else if state.isEmptyResult {
                ContentUnavailableView(
                    "Kota tidak ditemukan",
                    systemImage: "magnifyingglass",
                    description: Text("Coba kata kunci lain.")
                )
            }
        }
    }

    private func regionLabel(of location: Location) -> String {
        [location.adminArea, location.country.isEmpty ? nil : location.country]
            .compactMap { $0 }
            .joined(separator: ", ")
    }
}

#Preview {
    LocationSearchResults(
        state: SearchUiState(
            query: "Medan",
            results: [
                Location(
                    id: KotlinLong(value: 1214520),
                    name: "Kota Medan",
                    country: "Indonesia",
                    adminArea: "Sumatera Utara",
                    latitude: 3.58333,
                    longitude: 98.66667
                )
            ]
        ),
        onLocationSelected: { _ in }
    )
}

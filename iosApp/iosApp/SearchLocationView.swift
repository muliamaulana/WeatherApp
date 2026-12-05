import SwiftUI
import SharedLogic

struct SearchLocationView: View {
    @ObservedObject var observable: WeatherObservable
    @Environment(\.dismiss) private var dismiss
    @State private var isSearchActive = false

    var body: some View {
        NavigationStack {
            LocationSearchResults(
                state: observable.searchState,
                onLocationSelected: { location in
                    observable.selectLocation(location)
                    dismiss()
                }
            )
            .navigationTitle("Cari Kota")
            .navigationBarTitleDisplayMode(.inline)
            .searchable(
                text: Binding(
                    get: { observable.searchState.query },
                    set: { observable.onQueryChange($0) }
                ),
                isPresented: $isSearchActive,
                placement: .navigationBarDrawer(displayMode: .always),
                prompt: "Cari kota..."
            )
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Tutup") {
                        dismiss()
                    }
                }
            }
            .onAppear {
                isSearchActive = true
            }
        }
    }
}

#Preview {
    SearchLocationView(
        observable: WeatherObservable(
            service: KoinHelper.shared.weatherService(),
            lastLocationStore: UserDefaultsLastLocationStore()
        )
    )
}

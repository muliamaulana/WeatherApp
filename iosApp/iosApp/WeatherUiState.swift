import SharedLogic

enum WeatherUiState {
    case loading
    case success(weather: Weather, locationName: String)
    case error(message: String)
}

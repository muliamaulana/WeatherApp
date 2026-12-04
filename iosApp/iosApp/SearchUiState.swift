import SharedLogic

struct SearchUiState {
    var query: String = ""
    var results: [Location] = []
    var isSearching: Bool = false
    var isEmptyResult: Bool = false
    var errorMessage: String? = nil
}

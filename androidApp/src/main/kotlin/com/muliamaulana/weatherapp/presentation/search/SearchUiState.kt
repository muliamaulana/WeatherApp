package com.muliamaulana.weatherapp.presentation.search

import com.muliamaulana.weatherapp.domain.model.Location

data class SearchUiState(
    val query: String = "",
    val results: List<Location> = emptyList(),
    val isSearching: Boolean = false,
    val isEmptyResult: Boolean = false,
    val errorMessage: String? = null
)

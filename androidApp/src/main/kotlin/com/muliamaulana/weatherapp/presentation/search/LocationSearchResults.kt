package com.muliamaulana.weatherapp.presentation.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.muliamaulana.weatherapp.domain.model.Location

@Composable
fun LocationSearchResults(
    state: SearchUiState,
    onLocationSelected: (Location) -> Unit,
    modifier: Modifier = Modifier
) {
    val message = when {
        state.errorMessage != null -> state.errorMessage
        state.isEmptyResult -> "Kota tidak ditemukan"
        else -> null
    }

    if (message == null && state.results.isEmpty()) {
        return
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        if (message != null) {
            Text(
                text = message,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 320.dp)
            ) {
                items(state.results) { location ->
                    LocationItem(
                        location = location,
                        onClick = { onLocationSelected(location) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationItem(
    location: Location,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = location.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = location.regionLabel(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun Location.regionLabel(): String {
    return listOfNotNull(
        adminArea,
        country.ifBlank { null }
    ).joinToString(", ")
}

@Preview
@Composable
private fun LocationSearchResultsPreview() {
    MaterialTheme {
        LocationSearchResults(
            state = SearchUiState(
                query = "Medan",
                results = listOf(
                    Location(
                        id = 1214520,
                        name = "Kota Medan",
                        country = "Indonesia",
                        adminArea = "Sumatera Utara",
                        latitude = 3.58333,
                        longitude = 98.66667
                    )
                )
            ),
            onLocationSelected = {}
        )
    }
}

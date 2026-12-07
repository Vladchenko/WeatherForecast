package io.github.vladchenko.weatherforecast.feature.citysearch.presentation.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vladchenko.weatherforecast.core.domain.model.CityModel
import io.github.vladchenko.weatherforecast.core.ui.component.SkeletonLoader
import io.github.vladchenko.weatherforecast.core.ui.state.WeatherUiState
import io.github.vladchenko.weatherforecast.feature.recentcities.domain.model.RecentCities

/**
 * Composable that displays a section of cities based on [WeatherUiState].
 *
 * Handles three states:
 * - Success: shows list of cities or an empty message
 * - Loading: shows a skeleton loader with shimmer effect
 * - Error: shows an error message
 *
 * Used for displaying both recent cities and search predictions.
 *
 * @param citiesState Data state containing the list of cities
 * @param onItemClick Callback triggered when a city item is clicked
 * @param emptyText Optional text to show when the list is empty
 */
@Composable
fun CityListSection(
    citiesState: WeatherUiState<RecentCities>?,
    onItemClick: (CityModel) -> Unit,
    emptyText: String = "No cities found"
) {
    when (citiesState) {
        is WeatherUiState.Success -> {
            if (citiesState.data.cities.isEmpty()) {
                Text(
                    text = emptyText,
                    modifier = Modifier.padding(start = 16.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
            } else {
                Column {
                    citiesState.data.cities.forEach { city ->
                        CitySuggestionItem(
                            city = city,
                            onItemClick = onItemClick
                        )
                    }
                }
            }
        }
        is WeatherUiState.Loading -> {
            SkeletonLoader(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            )
        }
        is WeatherUiState.Error -> {
            Text(
                text = "Error loading cities",
                modifier = Modifier.padding(16.dp),
                color = Color.Red,
                fontSize = 14.sp
            )
        }
        WeatherUiState.Idle -> {
            // Do nothing
        }
        null -> Unit
    }
}
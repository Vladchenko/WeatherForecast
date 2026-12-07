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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vladchenko.weatherforecast.core.domain.model.CityModel
import io.github.vladchenko.weatherforecast.core.ui.component.SkeletonLoader
import io.github.vladchenko.weatherforecast.core.ui.state.DataSource
import io.github.vladchenko.weatherforecast.core.ui.state.WeatherUiState

/**
 * Composable that displays city search predictions based on [WeatherUiState].
 *
 * Handles three states:
 * - Success: shows list of predicted cities or a "No cities found" message
 * - Loading: shows a skeleton loader with shimmer effect
 * - Error: shows an error message
 *
 * @param predictions Data state containing the list of predicted cities
 * @param onItemClick Callback triggered when a city item is clicked
 */
@Composable
fun CityPredictionsSection(
    predictions: WeatherUiState<List<CityModel>>?,
    onItemClick: (CityModel) -> Unit
) {
    when (predictions) {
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
        is WeatherUiState.Success -> {
            if (predictions.data.isNotEmpty()) {
                Column {
                    predictions.data.forEach { city ->
                        CitySuggestionItem(
                            city = city,
                            onItemClick = onItemClick
                        )
                    }
                }
            } else {
                Text(
                    text = "No cities found",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
            }
        }
        WeatherUiState.Idle -> {
            // Do nothing
        }
        null -> Unit
    }
}

@Preview(showBackground = true, name = "CityPredictionsSection - Success")
@Composable
private fun CityPredictionsSectionSuccessPreview() {
    val predictions = listOf(
        CityModel(name = "London", state = "England", country = "GB", latitude = 51.5074, longitude = -0.1278),
        CityModel(name = "Los Angeles", state = "CA", country = "US", latitude = 34.0522, longitude = -118.2437)
    )
    CityPredictionsSection(
        predictions = WeatherUiState.Success(data = predictions, DataSource.LOCAL),
        onItemClick = {}
    )
}

@Preview(showBackground = true, name = "CityPredictionsSection - Empty")
@Composable
private fun CityPredictionsSectionEmptyPreview() {
    CityPredictionsSection(
        predictions = WeatherUiState.Success(data = emptyList(), DataSource.LOCAL),
        onItemClick = {}
    )
}
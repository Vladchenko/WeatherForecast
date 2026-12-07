package io.github.vladchenko.weatherforecast.feature.citysearch.presentation.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vladchenko.weatherforecast.core.domain.model.CityModel
import io.github.vladchenko.weatherforecast.core.ui.utils.UiUtils.formatFullCityName

/**
 * Displays a single city suggestion as a clickable row.
 *
 * Shows the full city name (city, state, country) in a rounded background.
 *
 * @param city City model to display
 * @param onItemClick Callback triggered when the item is clicked
 */
@Composable
fun CitySuggestionItem(
    city: CityModel,
    onItemClick: (CityModel) -> Unit
) {
    Row(
        modifier = Modifier
            .padding(4.dp)
            .fillMaxWidth()
            .clickable { onItemClick(city) }
    ) {
        Text(
            modifier = Modifier
                .clip(shape = RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f))
                .padding(horizontal = 16.dp, vertical = 4.dp),
            text = formatFullCityName(city.name, city.state, city.country),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CitySuggestionItemPreview() {
    val city = CityModel(
        name = "San Francisco",
        state = "CA",
        country = "US",
        latitude = 37.7749,
        longitude = -122.4194
    )
    CitySuggestionItem(
        city = city,
        onItemClick = {}
    )
}
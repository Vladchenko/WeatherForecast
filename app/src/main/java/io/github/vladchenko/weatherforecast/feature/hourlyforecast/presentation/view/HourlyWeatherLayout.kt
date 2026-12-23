package io.github.vladchenko.weatherforecast.feature.hourlyforecast.presentation.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vladchenko.weatherforecast.R
import io.github.vladchenko.weatherforecast.core.domain.model.HourlyItemDomainModel
import io.github.vladchenko.weatherforecast.core.domain.model.HourlyWeather
import io.github.vladchenko.weatherforecast.core.ui.component.ErrorCard
import io.github.vladchenko.weatherforecast.core.ui.component.GradientCard
import io.github.vladchenko.weatherforecast.core.ui.state.WeatherUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Composable function that displays the hourly forecast section.
 *
 * Shows a vertical list of hourly weather data including time, temperature,
 * and weather condition. If the provided [hourlyWeather] is null, nothing is rendered.
 */
@Composable
fun HourlyWeatherLayout(
    hourlyWeather: WeatherUiState<HourlyWeather>?,
) {
    if (hourlyWeather == null) {
        return
    }

    Column(
        modifier = Modifier
            .height(350.dp)
            .fillMaxWidth()
    ) {
        when (hourlyWeather) {
            is WeatherUiState.Error -> {
                ErrorCard(
                    messageId = hourlyWeather.messageId,
                    upperContent = {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            text = stringResource(R.string.hourly_forecast),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                )
            }

            is WeatherUiState.Loading -> {
                val shimmerBrush =
                    rememberHourlyShimmerBrush(shimmerColors = HourlyShimmerDefaults.colors())
                HourlyForecastItemSkeleton(
                    modifier = Modifier.padding(top = 16.dp),
                    shimmerBrush = shimmerBrush
                )
            }

            is WeatherUiState.Success -> {
                GradientCard {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 16.dp),
                        text = stringResource(R.string.hourly_forecast),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(hourlyWeather.data.hourlyForecasts) { forecast ->
                            HourlyForecastItem(
                                forecast
                            )
                        }
                    }
                }
            }

            WeatherUiState.Idle -> {
                // Do nothing
            }
        }
    }

}

/**
 * Private composable that renders a single hourly forecast item as a horizontal row.
 *
 * Displays:
 * - Time (formatted from timestamp)
 * - Temperature in degrees Celsius
 * - Weather description (e.g., "clear sky", "light rain")
 *
 * Each text element uses a weight to distribute space proportionally.
 *
 * @param forecast Domain model containing weather forecast data for one hour
 */
@Composable
private fun HourlyForecastItem(
    forecast: HourlyItemDomainModel
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 64.dp, end = 32.dp),
    ) {
        Text(
            modifier = Modifier.weight(0.8f),
            text = formatTime(forecast.timestamp),
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 18.sp,
        )
        Text(
            modifier = Modifier.weight(0.7f),
            text = forecast.temperature,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 18.sp,
        )
        Text(
            modifier = Modifier.weight(1f),
            text = forecast.weatherDescription,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 14.sp,
        )
    }
}

/**
 * Formats a Unix timestamp into a 24-hour time string (e.g., "14:30").
 *
 * The timestamp is expected to be in seconds, so it's multiplied by 1000 to convert to milliseconds.
 *
 * @param timestamp Unix timestamp in seconds
 * @return Formatted time string in "HH:mm" format using the device's default locale
 */
private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp * 1000))
}

fun Modifier.mask(brush: Brush) = this.then(
    Modifier
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithCache {
            onDrawWithContent {
                drawContent()
                drawRect(brush = brush, blendMode = BlendMode.DstIn)
            }
        }
)
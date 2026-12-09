package io.github.vladchenko.weatherforecast.feature.currentweather.presentation.models

import androidx.compose.runtime.Immutable
import io.github.vladchenko.weatherforecast.core.domain.model.Coordinate

/**
 * Data class representing the weather forecast UI state.
 *
 * Holds all necessary information to display current weather conditions in the UI,
 * including city name, coordinates, date/time, temperature, weather condition,
 * associated icon resource ID, and any server error message.
 *
 * @property city Name of the city for which the forecast is displayed
 * @property coordinate Geographic coordinates (latitude and longitude) of the city
 * @property dateTime Formatted date and time of the forecast
 * @property weatherIconId Id of the weather condition icon (e.g., sunny, rainy)
 * @property temperature Current temperature as a formatted string
 * @property weatherType Description of the weather condition (e.g., "clear sky", "light rain")
 * @property temperatureType Unit of temperature measurement (e.g., "°C", "°F")
 */
@Immutable
data class CurrentWeatherUi(
    val city: String,
    val coordinate: Coordinate,
    val dateTime: String,
    val weatherIconId: Int,
    val temperature: String,
    val weatherType: String,
    val temperatureType: String,
) {
    override fun toString(): String {
        return "WeatherForecastUi(city='$city', coordinate=$coordinate, date='$dateTime', temperature='$temperature', weatherType='$weatherType', temperatureType='$temperatureType')"
    }
}
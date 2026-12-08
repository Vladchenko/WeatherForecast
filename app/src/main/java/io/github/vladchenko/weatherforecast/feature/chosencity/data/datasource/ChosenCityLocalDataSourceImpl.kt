package io.github.vladchenko.weatherforecast.feature.chosencity.data.datasource

import io.github.vladchenko.weatherforecast.core.domain.model.CityLocationModel
import io.github.vladchenko.weatherforecast.feature.chosencity.data.preferences.ChosenCityPreferences

/**
 * [ChosenCityDataSource] implementation
 *
 * @property preferences local storage.
 */
class ChosenCityLocalDataSourceImpl(
    private val preferences: ChosenCityPreferences
) : ChosenCityDataSource {

    override suspend fun loadCity(): CityLocationModel {
        return preferences.loadedCity.value
    }

    override suspend fun saveCity(cityModel: CityLocationModel) {
        return preferences.saveCity(cityModel)
    }

    override suspend fun removeCity() {
        preferences.removeCity()
    }
}
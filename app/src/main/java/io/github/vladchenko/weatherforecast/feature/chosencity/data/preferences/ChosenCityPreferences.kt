package io.github.vladchenko.weatherforecast.feature.chosencity.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.vladchenko.weatherforecast.core.domain.model.CityLocationModel
import io.github.vladchenko.weatherforecast.core.domain.model.Coordinate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChosenCityPreferences(
    private val context: Context,
    private val coroutineScope: CoroutineScope
) {

    val loadedCity: StateFlow<CityLocationModel> = context.dataStore.data
        .map { preferences ->
            val savedCity = preferences[SAVED_CITY_PREFERENCE_KEY].orEmpty()
            val latitude = preferences[SAVED_CITY_LATITUDE_PREFERENCE_KEY]
                ?.toDoubleOrNull() ?: 0.0
            val longitude = preferences[SAVED_CITY_LONGITUDE_PREFERENCE_KEY]
                ?.toDoubleOrNull() ?: 0.0
            CityLocationModel(
                savedCity,
                Coordinate(latitude, longitude)
            )
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.Eagerly,
            initialValue = CityLocationModel("", Coordinate(0.0, 0.0))
        )

    fun saveCity(cityModel: CityLocationModel) {
        coroutineScope.launch {
            context.dataStore.edit { prefs ->
                prefs[SAVED_CITY_PREFERENCE_KEY] = cityModel.city
                prefs[SAVED_CITY_LATITUDE_PREFERENCE_KEY] = cityModel.coordinate.latitude.toString()
                prefs[SAVED_CITY_LONGITUDE_PREFERENCE_KEY] =
                    cityModel.coordinate.longitude.toString()
            }
        }
    }

    fun removeCity() {
        coroutineScope.launch {
            context.dataStore.edit { prefs ->
                prefs[SAVED_CITY_PREFERENCE_KEY] = ""
                prefs[SAVED_CITY_LATITUDE_PREFERENCE_KEY] = "0.0"
                prefs[SAVED_CITY_LONGITUDE_PREFERENCE_KEY] = "0.0"
            }
        }
    }

    companion object {
        private val SAVED_CITY_PREFERENCE_KEY = stringPreferencesKey("Saved_city_argument")
        private val SAVED_CITY_LATITUDE_PREFERENCE_KEY =
            stringPreferencesKey("Saved_city_latitude_argument")
        private val SAVED_CITY_LONGITUDE_PREFERENCE_KEY =
            stringPreferencesKey("Saved_city_longitude_argument")

        /**
         * Extension to obtain DataStore from Context.
         */
        private val Context.dataStore: DataStore<Preferences>
                by preferencesDataStore(name = "chosen_city_preferences")
    }
}
package io.github.vladchenko.weatherforecast.ui.view.activities

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import androidx.work.WorkManager
import dagger.hilt.android.AndroidEntryPoint
import io.github.vladchenko.weatherforecast.core.geolocation.GeoLocationEvent
import io.github.vladchenko.weatherforecast.core.geolocation.GeoLocationEventBus
import io.github.vladchenko.weatherforecast.core.navigation.api.NavigationEvent
import io.github.vladchenko.weatherforecast.core.navigation.api.NavigationEventBus
import io.github.vladchenko.weatherforecast.core.navigation.impl.NavAnimationUtils
import io.github.vladchenko.weatherforecast.core.network.NetworkStateHolder
import io.github.vladchenko.weatherforecast.core.network.connectivity.ConnectivityObserver
import io.github.vladchenko.weatherforecast.core.preferences.PreferencesManager
import io.github.vladchenko.weatherforecast.core.ui.dialog.WeatherDialogController
import io.github.vladchenko.weatherforecast.core.ui.dialog.WeatherDialogControllerImpl
import io.github.vladchenko.weatherforecast.core.ui.event.CityErrorEventBus
import io.github.vladchenko.weatherforecast.core.ui.status.StatusStateHolder
import io.github.vladchenko.weatherforecast.core.ui.systembars.hideBottomNavigationBar
import io.github.vladchenko.weatherforecast.core.ui.systembars.setLightStatusBars
import io.github.vladchenko.weatherforecast.core.ui.systembars.setTransparentSystemBars
import io.github.vladchenko.weatherforecast.feature.currentweather.presentation.CityErrorCoordinator
import io.github.vladchenko.weatherforecast.feature.currentweather.presentation.viewmodel.CurrentWeatherViewModel
import io.github.vladchenko.weatherforecast.feature.geolocation.data.permission.PermissionResolver
import io.github.vladchenko.weatherforecast.feature.geolocation.presentation.viewmodel.GeoLocationViewModel
import io.github.vladchenko.weatherforecast.ui.navigation.WeatherAppNavHost
import io.github.vladchenko.weatherforecast.ui.theme.WeatherForecastTheme
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main activity serving as the entry point to the application.
 *
 * Hosts the navigation graph and manages the system UI appearance.
 *
 * Key features:
 * - Manages [WeatherAppNavHost] for navigation between screens
 * - Coordinates geolocation via [GeoLocationViewModel] and [GeoLocationEventBus]
 * - Handles location permissions via [PermissionResolver]
 * - Triggers weather forecast loading via [CurrentWeatherViewModel] on geolocation events
 * - Configures status and navigation bars appearance
 */
@AndroidEntryPoint
class WeatherActivity : AppCompatActivity() {

    @Inject
    lateinit var workManager: WorkManager

    @Inject
    lateinit var connectivityObserver: ConnectivityObserver

    @Inject
    lateinit var permissionResolver: PermissionResolver

    @Inject
    lateinit var dialogController: WeatherDialogController

    @Inject
    lateinit var statusStateHolder: StatusStateHolder

    @Inject
    lateinit var networkStateHolder: NetworkStateHolder

    @Inject
    lateinit var geoLocationEventBus: GeoLocationEventBus

    @Inject
    lateinit var cityErrorEventBus: CityErrorEventBus

    @Inject
    lateinit var navigationEventBus: NavigationEventBus

    @Inject
    lateinit var preferencesManager: PreferencesManager

    @Inject
    lateinit var cityErrorCoordinator: CityErrorCoordinator

    private val geoLocationViewModel: GeoLocationViewModel by viewModels()

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            permissionResolver.handlePermissionResult(isGranted)
        }

    @ExperimentalMaterial3Api
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        collectGeoLocationEvents()

        // Connect permission resolver to activity result launcher
        permissionResolver.connect(
            launcher = requestPermissionLauncher,
            onPermissionResult = { isGranted ->
                geoLocationViewModel.onPermissionResolution(isGranted)
            }
        )

        // Set Activity context for dialog controller to use AppCompat theme
        (dialogController as WeatherDialogControllerImpl).setActivityContext(this)

        setContent {
            val navController = rememberNavController()
            WeatherForecastTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WeatherAppNavHost(
                        navController = navController,
                        preferencesManager = preferencesManager,
                        navigationEventBus = navigationEventBus,
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        setTransparentSystemBars()
        setLightStatusBars(isLight = isLightTheme())
        hideBottomNavigationBar()
    }

    override fun onStart() {
        super.onStart()
        cityErrorCoordinator.startObserving(lifecycleScope, lifecycle)
    }

    override fun onStop() {
        super.onStop()
        // Observation stops automatically when lifecycle goes to STOPPED state
    }

    private fun isLightTheme(): Boolean {
        val currentNightMode =
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return currentNightMode != Configuration.UI_MODE_NIGHT_YES
    }

    private fun collectGeoLocationEvents() {
        lifecycleScope.launch {
            geoLocationEventBus.geoLocationEventsFlow.collect { event ->
                when (event) {
                    is GeoLocationEvent.RequestPermission -> {
                        permissionResolver.requestLocationPermission()
                    }

                    is GeoLocationEvent.OnPermanentlyDenied,
                    is GeoLocationEvent.OnNegativeNoPermission -> {
                        finishAffinity()
                    }

                    is GeoLocationEvent.OnForecastLoadForLocation -> {
                        navigationEventBus.send(
                            event = NavigationEvent.ShowWeatherFor(
                                city = event.locationModel.city,
                                latitude = event.locationModel.coordinate.latitude.toFloat(),
                                longitude = event.locationModel.coordinate.longitude.toFloat()
                            )
                        )
                    }

                    is GeoLocationEvent.DefineDeviceLocation -> {
                        geoLocationViewModel.defineDeviceGeoLocation()
                    }
                    is GeoLocationEvent.GotoCitySelection -> {
                        navigationEventBus.send(
                            event = NavigationEvent.NavigateToCitySelection(
                                navOptions = NavAnimationUtils.fadeNavOptions()
                            )
                        )
                    }
                }
            }
        }
    }
}
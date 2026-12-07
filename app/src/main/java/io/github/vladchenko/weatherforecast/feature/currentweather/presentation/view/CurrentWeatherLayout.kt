package io.github.vladchenko.weatherforecast.feature.currentweather.presentation.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vladchenko.weatherforecast.R
import io.github.vladchenko.weatherforecast.core.domain.model.CityLocationModel
import io.github.vladchenko.weatherforecast.core.domain.model.Coordinate
import io.github.vladchenko.weatherforecast.core.domain.model.HourlyWeather
import io.github.vladchenko.weatherforecast.core.presentation.models.AppBarUiState
import io.github.vladchenko.weatherforecast.core.ui.component.ShimmerDefaults
import io.github.vladchenko.weatherforecast.core.ui.component.SkeletonLoader
import io.github.vladchenko.weatherforecast.core.ui.state.WeatherUiState
import io.github.vladchenko.weatherforecast.core.ui.status.TextType
import io.github.vladchenko.weatherforecast.core.ui.utils.UiUtils.rememberResolvedColorAttr
import io.github.vladchenko.weatherforecast.core.ui.utils.UiUtils.toToolbarSubtitleFontSize
import io.github.vladchenko.weatherforecast.core.ui.utils.UiUtils.weatherBackgroundBrush
import io.github.vladchenko.weatherforecast.feature.currentweather.presentation.models.CurrentWeatherUi
import io.github.vladchenko.weatherforecast.feature.hourlyforecast.presentation.view.HourlyWeatherLayout
import io.github.vladchenko.weatherforecast.feature.hourlyforecast.presentation.view.cardFadeGradient
import io.github.vladchenko.weatherforecast.feature.hourlyforecast.presentation.view.mask

/**
 * Main weather screen layout.
 *
 * Displays current weather with an optional hourly forecast panel, pull-to-refresh,
 * and a top bar with navigation actions. This is a **pure presentation composable**
 * that does not depend on ViewModels, StateFlow, or navigation logic.
 *
 * ## Architecture
 * - Accepts **immutable** state objects — recomposes only when *new instances* are passed
 * - **Does not depend on ViewModel or StateFlow** — completely decoupled from business logic
 * - All actions are delegated to callback functions provided by parent composables
 * - Uses `AnimatedContent` with sequential enter/exit animations for smooth transitions
 *
 * ## State Behavior
 * - All UI states (`appBarUiState`, `weatherUiState`, `hourlyWeatherUiState`) are collected
 *   and passed down by the parent component (`CurrentWeatherScreen`)
 * - `CurrentWeatherLayout` receives simple immutable objects, making it:
 *   - Fully testable without mocking ViewModel
 *   - Lifecycle-independent (works in `Fragment`, `Dialog`, `ModalBottomSheet`)
 *   - Optimized for recomposition (Compose skips redraw if reference hasn't changed)
 *
 * ## Key Events
 * - Pull-to-refresh triggers [onRefreshWeather]
 * - Toggling hourly forecast triggers [onLoadHourlyWeather] with resolved city location (via [CityLocationModel])
 * - City tap triggers [onNavigateToCitySelection]
 * - "Back" button triggers [onCloseApp]
 *
 * @param onCloseApp app close handler ("Back" button in the bar)
 * @param appBarUiState top bar UI state (title, subtitle, colors, visibility)
 * @param onRefreshWeather refresh event handler
 * @param onNavigateToSettings settings navigation handler
 * @param onNavigateToAiSummary AI analysis navigation handler
 * @param onNavigateToCitySelection city selection navigation handler
 * @param weatherUiState current weather UI state (success/loading/error with data)
 * @param onLoadHourlyWeather callback triggered when hourly forecast is enabled;
 *                            accepts resolved city location
 * @param hourlyWeatherUiState hourly forecast UI state (may be null on initial load)
 */
@ExperimentalMaterial3Api
@Composable
@NonSkippableComposable
fun CurrentWeatherLayout(
    onCloseApp: () -> Unit,
    appBarUiState: AppBarUiState,
    onRefreshWeather: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAiSummary: () -> Unit,
    onNavigateToCitySelection: () -> Unit,
    weatherUiState: WeatherUiState<CurrentWeatherUi>,
    onLoadHourlyWeather: (CityLocationModel) -> Unit,
    hourlyWeatherUiState: WeatherUiState<HourlyWeather>?
) {
    val refreshState = rememberPullToRefreshState()
    var showHourlyForecast by remember { mutableStateOf(false) }

    // Resolve color attribute in the UI layer where proper Context is available
    val statusColor = rememberResolvedColorAttr(appBarUiState.subtitleColorAttr)

    LaunchedEffect(showHourlyForecast) {
        if (!showHourlyForecast) return@LaunchedEffect
        when (weatherUiState) {
            is WeatherUiState.Success -> {
                val city = weatherUiState.data.city
                val coordinate =
                    Coordinate(
                        weatherUiState.data.coordinate.latitude,
                        weatherUiState.data.coordinate.longitude
                    )
                onLoadHourlyWeather(
                    CityLocationModel(
                        city,
                        coordinate
                    )
                )
            }

            else -> return@LaunchedEffect
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            modifier = Modifier.padding(top = 4.dp),
                            text = stringResource(appBarUiState.titleResId),
                        )
                        Text(
                            text = when (appBarUiState.subtitle) {
                                is TextType.Text -> appBarUiState.subtitle.value
                                is TextType.ResId -> {
                                    stringResource(
                                        appBarUiState.subtitle.id,
                                        *appBarUiState.subtitle.args
                                    )
                                }

                                is TextType.Empty -> ""
                            },
                            color = statusColor,
                            fontSize = appBarUiState.subtitleSize.toToolbarSubtitleFontSize(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onCloseApp) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "backIcon",
                        )
                    }
                },
                actions = {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { expanded = true }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "More options",
                            )
                        }
                        DropdownMenu(
                            modifier = Modifier
                                .background(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                            expanded = expanded,
                            shape = RoundedCornerShape(8.dp),
                            tonalElevation = 4.dp,
                            shadowElevation = 0.dp,
                            onDismissRequest = { expanded = false },
                            containerColor = Color.Transparent,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface)
                        ) {
                            DropdownMenuItem(
                                modifier = Modifier
                                    .background(Color.Transparent),
                                onClick = {
                                    showHourlyForecast = !showHourlyForecast
                                    expanded = false
                                },
                                text = {
                                    Text(stringResource(R.string.hourly_forecast))
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Timeline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            )
                            DropdownMenuItem(
                                modifier = Modifier
                                    .background(Color.Transparent),
                                onClick = {
                                    expanded = false
                                    onNavigateToSettings()
                                },
                                text = {
                                    Text(stringResource(R.string.go_to_settings))
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Settings,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            )
                            DropdownMenuItem(
                                modifier = Modifier
                                    .background(Color.Transparent),
                                onClick = {
                                    expanded = false
                                    onNavigateToAiSummary()
                                },
                                text = {
                                    Text(stringResource(R.string.ai_go_to_summary))
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        content = { innerPadding ->
            val weatherType by remember(weatherUiState) {
                derivedStateOf {
                    when (weatherUiState) {
                        is WeatherUiState.Success -> weatherUiState.data.weatherType
                        else -> ""
                    }
                }
            }
            val isManualRefreshing by remember(weatherUiState) {
                derivedStateOf {
                    when (weatherUiState) {
                        is WeatherUiState.Loading -> weatherUiState.isManualRefresh
                        else -> false
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush = weatherBackgroundBrush())
            ) {
                PullToRefreshBox(
                    state = refreshState,
                    isRefreshing = isManualRefreshing,
                    onRefresh = {
                        onRefreshWeather()
                    },
                    modifier = Modifier.fillMaxSize(),
                    indicator = {
                        PullToRefreshDefaults.Indicator(
                            modifier = Modifier
                                .align(Alignment.TopCenter),
                            isRefreshing = isManualRefreshing,
                            state = refreshState
                        )
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        AnimatedContent(
                            targetState = weatherUiState,
                            transitionSpec = {
                                // Old content fades out first, then new content fades in
                                ContentTransform(
                                    targetContentEnter = fadeIn(
                                        animationSpec = tween(
                                            durationMillis = 800,
                                            delayMillis = 800
                                        )
                                    ),
                                    initialContentExit = fadeOut(
                                        animationSpec = tween(durationMillis = 800)
                                    )
                                )
                            },
                            label = "WeatherContent",
                            modifier = Modifier.weight(1f)
                        ) { state ->
                            when (state) {
                                is WeatherUiState.Loading -> {
                                    SkeletonLoader(
                                        modifier = Modifier
                                            .padding(innerPadding)
                                            .padding(16.dp)
                                            .fillMaxSize(),
                                        shimmerColors = ShimmerDefaults.colors(
                                            baseColor = MaterialTheme.colorScheme.onSurface.copy(
                                                alpha = 0.03f
                                            ),
                                            highlightColor = MaterialTheme.colorScheme.onSurface.copy(
                                                alpha = 0.35f
                                            ),
                                            durationMs = 2000,
                                        )
                                    )
                                }

                                is WeatherUiState.Error -> {
                                    Text(
                                        modifier = Modifier.padding(top = 80.dp),
                                        text = stringResource(id = state.messageId),
                                        fontSize = 32.sp,
                                        color = statusColor,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                is WeatherUiState.Success -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(), // Width controlled, height by AnimatedContent
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        MainContent(
                                            onCityClick = onNavigateToCitySelection,
                                            uiState = state
                                        )
                                        AnimatedVisibility(visible = showHourlyForecast) {
                                            HourlyWeatherLayout(
                                                hourlyWeather = hourlyWeatherUiState,
                                            )
                                        }
                                    }
                                }

                                is WeatherUiState.Idle -> {
                                    // Do nothing
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

/**
 * Displays main weather information: city, time, temperature, and weather conditions.
 *
 * City name is clickable and triggers [onCityClick].
 *
 * @param onCityClick callback triggered when city name is clicked
 * @param uiState success state containing current weather data
 */
@Composable
private fun MainContent(
    onCityClick: () -> Unit,
    uiState: WeatherUiState.Success<CurrentWeatherUi>,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .mask(
                brush = cardFadeGradient()
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.padding(top = 32.dp),
                text = uiState.data.dateTime,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .clickable {
                        onCityClick()
                    },
                text = uiState.data.city,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.displaySmall,
                lineHeight = 40.sp,
            )
            Row(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = uiState.data.temperature,
                    style = MaterialTheme.typography.displayLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = uiState.data.temperatureType,
                    style = MaterialTheme.typography.headlineLarge,
                )
                Image(
                    modifier = Modifier.padding(start = 8.dp),
                    painter = painterResource(id = uiState.data.weatherIconId),
                    contentDescription = uiState.data.weatherType
                )
            }
            Text(
                modifier = Modifier.padding(top = 16.dp, bottom = 32.dp),
                text = uiState.data.weatherType,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

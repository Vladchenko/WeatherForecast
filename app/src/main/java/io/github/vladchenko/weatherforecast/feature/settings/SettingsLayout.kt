package io.github.vladchenko.weatherforecast.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vladchenko.weatherforecast.R
import io.github.vladchenko.weatherforecast.core.domain.model.TemperatureUnit
import io.github.vladchenko.weatherforecast.core.preferences.PreferencesManager
import io.github.vladchenko.weatherforecast.core.presentation.models.AppBarUiState
import io.github.vladchenko.weatherforecast.core.ui.status.TextType
import io.github.vladchenko.weatherforecast.core.ui.utils.UiUtils.rememberResolvedColorAttr
import io.github.vladchenko.weatherforecast.core.ui.utils.UiUtils.toToolbarSubtitleFontSize
import io.github.vladchenko.weatherforecast.core.ui.utils.UiUtils.weatherBackgroundBrush
import io.github.vladchenko.weatherforecast.feature.aiweathersummary.domain.models.AiModel

/**
 * App settings screen layout.
 *
 * Displays the settings interface with the user's current preferences
 * (temperature unit) and allows modifying them.
 *
 * ## Supported Features
 * - Temperature unit selection (Celsius/Fahrenheit)
 * - Top app bar with back navigation
 *
 * @param onNavigateUp Callback for navigating up in the navigation hierarchy.
 * @param appBarUiState Top bar UI state (title, subtitle, colors, visibility).
 * @param preferencesManager User preferences manager (e.g., temperature unit).
 */
@ExperimentalMaterial3Api
@Composable
fun SettingsLayout(
    onNavigateUp: () -> Unit,
    appBarUiState: AppBarUiState,
    preferencesManager: PreferencesManager,
) {
    val statusColor = rememberResolvedColorAttr(appBarUiState.subtitleColorAttr)
    val temperatureUnit by preferencesManager.temperatureUnit.collectAsStateWithLifecycle()
    val aiModel by preferencesManager.aiModel.collectAsStateWithLifecycle()
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            modifier = Modifier.padding(top = 4.dp),
                            text = stringResource(appBarUiState.titleResId),
                            color = MaterialTheme.colorScheme.onSurface,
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
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            stringResource(R.string.back_button),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        content = { innerPadding ->
            Box(
                modifier = Modifier
                    .background(brush = weatherBackgroundBrush())
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .padding(32.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            modifier = Modifier.padding(end = 16.dp),
                            text = stringResource(R.string.temperature_unit),
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SettingsDropdownMenu(
                            modifier = Modifier.width(180.dp),
                            textFieldLabel = stringResource(R.string.choose_unit),
                            selectedItem = temperatureUnit.name,
                            itemsNamesList = TemperatureUnit.entries.map { it.name },
                            clickedItem = {
                                preferencesManager.setTemperatureUnit(
                                    TemperatureUnit.valueOf(it)
                                )
                            })
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            modifier = Modifier.padding(end = 16.dp),
                            text = stringResource(R.string.ai_model),
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SettingsDropdownMenu(
                            modifier = Modifier.width(220.dp),
                            textFieldLabel = stringResource(R.string.choose_ai_model),
                            selectedItem = aiModel.displayName,
                            itemsNamesList = AiModel.all.map { it.displayName },
                            clickedItem = { displayName ->
                                val model = AiModel.all.first { it.displayName == displayName }
                                preferencesManager.setAiModel(model)
                            })
                    }
                }
            }
        }
    )
}

/**
 * Dropdown menu for settings selection.
 *
 * Implements an expandable menu with a text field and list of options,
 * using ExposedDropdownMenu from Material 3.
 *
 * @param selectedItem Currently selected item displayed in the text field.
 * @param textFieldLabel Label for the text field.
 * @param itemsNamesList List of item names to display in the menu.
 * @param clickedItem Callback triggered when an item with the selected value is chosen.
 */
@ExperimentalMaterial3Api
@Composable
fun SettingsDropdownMenu(
    modifier: Modifier = Modifier,
    selectedItem: String,
    textFieldLabel: String,
    itemsNamesList: List<String>,
    clickedItem: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable),
            readOnly = true,
            value = selectedItem,
            onValueChange = {},
            label = {
                Text(
                    text = textFieldLabel,
                    fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                disabledContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.onSurface,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface,
                focusedTrailingIconColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurface,
            )
        )

        ExposedDropdownMenu(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                .border(1.dp, MaterialTheme.colorScheme.onSurface),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null,
            expanded = expanded,
            containerColor = Color.Transparent,
            onDismissRequest = { expanded = false },
        ) {
            itemsNamesList.forEach { selectionOption ->
                DropdownMenuItem(
                    text = {
                        Text(
                            modifier = Modifier.padding(start = 12.dp),
                            text = selectionOption,
                        )
                    },
                    onClick = {
                        clickedItem.invoke(selectionOption)
                        expanded = false
                    },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }
    }
}

package io.github.vladchenko.weatherforecast.feature.citysearch.presentation.view

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Reusable search field with clear button and done keyboard action.
 *
 * Supports two visual styles:
 * - [OutlinedTextField] (default: standard text field)
 * - [OutlinedTextField] (when [useOutlined] is `true`)
 *
 * Behavior:
 * - Clear button appears when field is focused and contains non-blank text
 * - Tapping Done on keyboard triggers [onDoneActionClick]
 * - Tapping clear button triggers [onClearClick]
 * - Focus state changes are reported via [onFocusChanged]
 *
 * @param query Current text value
 * @param label Field label (displayed as floating label or placeholder)
 * @param useOutlined Whether to use OutlinedTextField variant
 * @param onDoneActionClick Callback when user taps "Done" on keyboard
 * @param onClearClick Callback when clear button is pressed
 * @param onQueryChanged Callback triggered on each text change
 * @param onFocusChanged Callback triggered when focus state changes (true = focused)
 */
@Composable
fun QuerySearch(
    modifier: Modifier = Modifier,
    query: String,
    label: String,
    useOutlined: Boolean = false,
    onDoneActionClick: () -> Unit = {},
    onClearClick: () -> Unit = {},
    onQueryChanged: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    var showClearButton by remember { mutableStateOf(false) }

    val textFieldColors = TextFieldDefaults.colors(
        disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        errorTextColor = Color.Red,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        errorCursorColor = Color.Red,
        selectionColors = LocalTextSelectionColors.current,
        focusedIndicatorColor = MaterialTheme.colorScheme.onSurface,
        unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        disabledIndicatorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        errorIndicatorColor = Color.Red,
        focusedLabelColor = MaterialTheme.colorScheme.onSurface,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        disabledLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        errorLabelColor = Color.Red,
        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
        disabledPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        errorPlaceholderColor = Color.Red,
        focusedSupportingTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        unfocusedSupportingTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        disabledSupportingTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        errorSupportingTextColor = Color.Red,
        focusedTrailingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        errorTrailingIconColor = Color.Red
    )

    if (useOutlined) {
        OutlinedTextField(
            modifier = modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    showClearButton = focusState.isFocused
                    onFocusChanged(focusState.isFocused)
                },
            value = query,
            onValueChange = onQueryChanged,
            label = { Text(text = label) },
            singleLine = true,
            trailingIcon = {
                if (showClearButton && query.isNotBlank()) {
                    IconButton(onClick = onClearClick) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear")
                    }
                }
            },
            keyboardActions = KeyboardActions(onDone = {onDoneActionClick()}),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Text),
            colors = textFieldColors
        )
    } else {
        TextField(
            modifier = modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    showClearButton = focusState.isFocused
                },
            value = query,
            onValueChange = onQueryChanged,
            label = { Text(text = label) },
            singleLine = true,
            trailingIcon = {
                if (showClearButton && query.isNotBlank()) {
                    IconButton(onClick = onClearClick) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear")
                    }
                }
            },
            keyboardActions = KeyboardActions(onDone = {onDoneActionClick()}),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Text),
            colors = textFieldColors
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Preview(showBackground = true)
@Composable
private fun QuerySearchPreview() {
    QuerySearch(
        query = "New York",
        label = "Enter city name",
        useOutlined = true,
        onQueryChanged = {},
        onClearClick = {},
        onDoneActionClick = {}
    )
}
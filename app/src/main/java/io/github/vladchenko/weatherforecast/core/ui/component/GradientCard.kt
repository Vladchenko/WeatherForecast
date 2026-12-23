package io.github.vladchenko.weatherforecast.core.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.vladchenko.weatherforecast.feature.hourlyforecast.presentation.view.mask

/**
 * Creates a fade gradient for custom content.
 *
 * @param startFadeDp margin from the left edge where fade begins
 * @param endFadeDp margin from the right edge where fade begins
 * @param fadeWidthDp width of the fade zone
 * @return Brush with horizontal gradient from transparent to black and back
 */
@Composable
fun horizontalFadeGradient(
    startFadeDp: Int,
    endFadeDp: Int,
    fadeWidthDp: Int
): Brush {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp
    val screenWidthPx = with(density) { screenWidthDp.dp.toPx() }
    val startFadePx = with(density) { startFadeDp.dp.toPx() }
    val endFadePx = with(density) { endFadeDp.dp.toPx() }
    val fadeWidthPx = with(density) { fadeWidthDp.dp.toPx() }

    // Left gradient start and end positions
    val leftStart = startFadePx / screenWidthPx
    val leftEnd = (startFadePx + fadeWidthPx) / screenWidthPx

    // Right gradient start and end positions
    val rightStart = (screenWidthPx - endFadePx - fadeWidthPx) / screenWidthPx
    val rightEnd = (screenWidthPx - endFadePx) / screenWidthPx

    return Brush.horizontalGradient(
        0f to Color.Transparent,
        leftStart to Color.Transparent,
        leftEnd to Color.Black,
        rightStart to Color.Black,
        rightEnd to Color.Transparent,
        1f to Color.Transparent
    )
}

/**
 * Creates a fade gradient for card-like content with default parameters (12dp margins, 30dp fade width).
 *
 * @return Brush with horizontal gradient from transparent to black and back
 */
@Composable
fun cardFadeGradient(): Brush = horizontalFadeGradient(
    startFadeDp = 12,
    endFadeDp = 12,
    fadeWidthDp = 30
)

@Composable
fun GradientCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .mask(
                brush = cardFadeGradient()
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        )
    ) {
        content.invoke()
    }
}

@Composable
fun GradientCardWithColumn(content: @Composable () -> Unit) {
    GradientCard {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content.invoke()
        }
    }
}

@Composable
fun ErrorCard(
    upperContent: (@Composable () -> Unit)? = null,
    messageId: Int
) {
    GradientCardWithColumn {
        upperContent?.invoke()
        Image(
            modifier = Modifier
                .padding(top = 32.dp)
                .size(80.dp),
            colorFilter = ColorFilter
                .tint(color = MaterialTheme.colorScheme.error),
            imageVector = Icons.Default.WarningAmber,
            contentDescription = null,
        )
        Text(
            modifier = Modifier
                .padding(top = 32.dp, bottom = if (upperContent != null) 16.dp else 32.dp)
                .fillMaxWidth(0.8f),
            text = stringResource(id = messageId),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
    }
}

package com.justweather.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justweather.app.R
import com.justweather.app.data.model.WeatherSnapshot
import com.justweather.app.ui.components.CurrentWeatherCard
import com.justweather.app.ui.components.DailyForecastCard
import com.justweather.app.ui.components.EmptyStatus
import com.justweather.app.ui.components.ErrorStatus
import com.justweather.app.ui.components.HourlyForecastCard
import com.justweather.app.ui.components.LoadingStatus
import com.justweather.app.ui.components.LocationSearch
import com.justweather.app.ui.components.formatFetchedTime

private enum class DetailPanel { NONE, HOURLY, EXTENDED }

@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val uriHandler = LocalUriHandler.current
    val submit = {
        focusManager.clearFocus()
        keyboard?.hide()
        viewModel.submitLocation()
    }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.attribution_by),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        TextButton(
                            onClick = { uriHandler.openUri("https://eriselizabeth.com") },
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.attribution_website),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
            item {
                LocationSearch(
                    query = state.query,
                    onQueryChanged = viewModel::updateQuery,
                    onSubmit = submit,
                    enabled = state.loadState != LoadState.LOADING && !state.isRefreshing,
                )
            }
            if (state.isRefreshing) {
                item {
                    val refreshing = "Updating the forecast"
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = refreshing },
                    )
                }
            }
            when (state.loadState) {
                LoadState.LOADING -> item { LoadingStatus() }
                LoadState.EMPTY -> item { EmptyStatus() }
                LoadState.ERROR -> item {
                    ErrorStatus(
                        message = state.message ?: "Weather could not be loaded.",
                        onRetry = viewModel::retry,
                    )
                }
                LoadState.SUCCESS -> state.forecast?.let { forecast ->
                    item {
                        ForecastContent(
                            forecast = forecast,
                            isFromCache = state.isFromCache,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForecastContent(
    forecast: WeatherSnapshot,
    isFromCache: Boolean,
) {
    var detailPanel by rememberSaveable { mutableStateOf(DetailPanel.NONE) }
    val todayDate = forecast.current.localTime.substringBefore('T')
    val currentHour = forecast.current.localTime.take(13)
    val todaysHours = forecast.hourly.filter { hour ->
        hour.localTime.substringBefore('T') == todayDate && hour.localTime.take(13) >= currentHour
    }

    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
        if (isFromCache) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
                Text(
                    text = stringResource(R.string.saved_forecast),
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }

        CurrentWeatherCard(forecast)

        Text(stringResource(R.string.five_day_forecast), style = MaterialTheme.typography.headlineMedium)
        forecast.daily.take(5).forEach { day ->
            DailyForecastCard(day)
        }

        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outline)

        Text("More details", style = MaterialTheme.typography.headlineMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DetailButton(
                text = stringResource(R.string.today_by_hour),
                selected = detailPanel == DetailPanel.HOURLY,
                onClick = {
                    detailPanel = if (detailPanel == DetailPanel.HOURLY) DetailPanel.NONE else DetailPanel.HOURLY
                },
                modifier = Modifier.weight(1f),
            )
            DetailButton(
                text = stringResource(R.string.extended_forecast),
                selected = detailPanel == DetailPanel.EXTENDED,
                onClick = {
                    detailPanel = if (detailPanel == DetailPanel.EXTENDED) DetailPanel.NONE else DetailPanel.EXTENDED
                },
                modifier = Modifier.weight(1f),
            )
        }

        when (detailPanel) {
            DetailPanel.HOURLY -> {
                Text(stringResource(R.string.today_by_hour), style = MaterialTheme.typography.headlineMedium)
                if (todaysHours.isEmpty()) {
                    Text("No more hourly forecasts are available today.", style = MaterialTheme.typography.bodyLarge)
                } else {
                    todaysHours.forEach { hour -> HourlyForecastCard(hour) }
                }
            }
            DetailPanel.EXTENDED -> {
                Text(stringResource(R.string.extended_forecast), style = MaterialTheme.typography.headlineMedium)
                forecast.daily.drop(5).forEach { day -> DailyForecastCard(day) }
            }
            DetailPanel.NONE -> Unit
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.last_updated, formatFetchedTime(forecast.fetchedAtEpochMillis)),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.data_source),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DetailButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = 76.dp),
        ) {
            Text(text, textAlign = TextAlign.Center)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = 76.dp),
        ) {
            Text(text, textAlign = TextAlign.Center)
        }
    }
}

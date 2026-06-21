package com.justweather.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.justweather.app.data.model.DailyForecast
import com.justweather.app.data.model.HourlyForecast
import com.justweather.app.data.model.WeatherSnapshot
import com.justweather.app.domain.weatherCondition
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CurrentWeatherCard(
    forecast: WeatherSnapshot,
    modifier: Modifier = Modifier,
) {
    val today = forecast.daily.first()
    val temperature = forecast.current.temperatureFahrenheit.roundToInt()
    val high = today.highFahrenheit.roundToInt()
    val low = today.lowFahrenheit.roundToInt()
    val condition = weatherCondition(forecast.current.weatherCode)
    val description = "${forecast.location.displayName}. $temperature degrees. $condition. High $high, low $low."

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = description },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(forecast.location.displayName, style = MaterialTheme.typography.headlineLarge)
            Text("$temperature°", style = MaterialTheme.typography.displayLarge)
            Text(condition, style = MaterialTheme.typography.headlineMedium)
            Text("Today: High $high°  •  Low $low°", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun DailyForecastCard(
    day: DailyForecast,
    modifier: Modifier = Modifier,
) {
    val title = formatDay(day.localDate)
    val high = day.highFahrenheit.roundToInt()
    val low = day.lowFahrenheit.roundToInt()
    val condition = weatherCondition(day.weatherCode)
    val description = "$title. $condition. High $high degrees, low $low degrees."

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = description },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(condition, style = MaterialTheme.typography.bodyLarge)
            Text(
                "High $high°     Low $low°",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun HourlyForecastCard(
    hour: HourlyForecast,
    modifier: Modifier = Modifier,
) {
    val time = formatHour(hour.localTime)
    val temperature = hour.temperatureFahrenheit.roundToInt()
    val condition = weatherCondition(hour.weatherCode)
    val description = "$time. $temperature degrees. $condition."

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = description },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(time, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(condition, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.width(16.dp))
            Text(
                "$temperature°",
                modifier = Modifier.widthIn(min = 72.dp),
                style = MaterialTheme.typography.headlineLarge,
            )
        }
    }
}

fun formatFetchedTime(epochMillis: Long): String {
    val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
    return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(formatter)
}

private fun formatDay(value: String): String = runCatching {
    LocalDate.parse(value).format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))
}.getOrDefault(value)

private fun formatHour(value: String): String = runCatching {
    LocalDateTime.parse(value).format(DateTimeFormatter.ofPattern("h a", Locale.getDefault()))
}.getOrDefault(value.substringAfter('T', value))

package com.justweather.app.domain

import com.justweather.app.data.api.ForecastResponse
import com.justweather.app.data.model.CurrentWeather
import com.justweather.app.data.model.DailyForecast
import com.justweather.app.data.model.HourlyForecast
import com.justweather.app.data.model.ResolvedLocation
import com.justweather.app.data.model.WeatherSnapshot

class ForecastMapper(
    private val clock: () -> Long = System::currentTimeMillis,
) {
    fun map(
        query: String,
        location: ResolvedLocation,
        response: ForecastResponse,
    ): WeatherSnapshot {
        val hourlyCount = minOf(
            response.hourly.time.size,
            response.hourly.temperatures.size,
            response.hourly.weatherCodes.size,
        )
        val dailyCount = minOf(
            response.daily.time.size,
            response.daily.highTemperatures.size,
            response.daily.lowTemperatures.size,
            response.daily.weatherCodes.size,
        )
        require(dailyCount > 0) { "The weather service returned no daily forecast." }

        return WeatherSnapshot(
            searchQuery = query.trim(),
            location = location,
            timezone = response.timezone,
            fetchedAtEpochMillis = clock(),
            current = CurrentWeather(
                localTime = response.current.time,
                temperatureFahrenheit = response.current.temperature,
                weatherCode = response.current.weatherCode,
            ),
            hourly = List(hourlyCount) { index ->
                HourlyForecast(
                    localTime = response.hourly.time[index],
                    temperatureFahrenheit = response.hourly.temperatures[index],
                    weatherCode = response.hourly.weatherCodes[index],
                )
            },
            daily = List(dailyCount) { index ->
                DailyForecast(
                    localDate = response.daily.time[index],
                    highFahrenheit = response.daily.highTemperatures[index],
                    lowFahrenheit = response.daily.lowTemperatures[index],
                    weatherCode = response.daily.weatherCodes[index],
                )
            },
        )
    }
}

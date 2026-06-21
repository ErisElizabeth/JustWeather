package com.justweather.app.data.api

import com.justweather.app.data.model.ResolvedLocation
import retrofit2.HttpException

interface WeatherRemoteDataSource {
    suspend fun resolveLocation(query: String): ResolvedLocation?
    suspend fun getForecast(location: ResolvedLocation): ForecastResponse
}

class OpenMeteoRemoteDataSource(
    private val geocodingApi: GeocodingApi,
    private val postalCodeApi: PostalCodeApi,
    private val forecastApi: ForecastApi,
) : WeatherRemoteDataSource {
    override suspend fun resolveLocation(query: String): ResolvedLocation? {
        return when (val parsedQuery = parseLocationQuery(query)) {
            is LocationQuery.ZipCode -> resolveZipCode(parsedQuery.value)
            is LocationQuery.CityState -> resolveCityState(parsedQuery)
            null -> null
        }
    }

    private suspend fun resolveZipCode(zipCode: String): ResolvedLocation? {
        if (zipCode >= "00801" && zipCode <= "00899") {
            return ResolvedLocation(
                displayName = "US Virgin Islands",
                latitude = 18.3400,
                longitude = -64.9000,
            )
        }
        if (zipCode == "96939") {
            return ResolvedLocation(
                displayName = "Ngerulmud, Palau",
                latitude = 7.1296,
                longitude = 134.8142,
            )
        }

        val countryPaths = if (zipCode.startsWith("00")) listOf("pr", "us") else listOf("us", "pr")
        countryPaths.forEach { countryPath ->
            val response = postalCodeApi.lookup(countryPath, zipCode)
            if (response.isSuccessful) {
                val postalResponse = response.body() ?: return@forEach
                val place = postalResponse.places.firstOrNull() ?: return@forEach
                val latitude = place.latitude.toDoubleOrNull() ?: return@forEach
                val longitude = place.longitude.toDoubleOrNull() ?: return@forEach
                val regionName = when (postalResponse.countryCode.uppercase()) {
                    "PR" -> "Puerto Rico"
                    else -> place.state
                }
                return ResolvedLocation(
                    displayName = "${place.name}, $regionName",
                    latitude = latitude,
                    longitude = longitude,
                )
            }
            if (response.code() != 404) throw HttpException(response)
        }

        val result = geocodingApi.search(zipCode).results.firstOrNull { candidate ->
            candidate.postcodes.any { it.equals(zipCode, ignoreCase = true) }
        } ?: return null
        return result.toResolvedLocation()
    }

    private suspend fun resolveCityState(query: LocationQuery.CityState): ResolvedLocation? {
        val result = geocodingApi.search(query.city).results.firstOrNull { candidate ->
            candidate.name.equals(query.city, ignoreCase = true) &&
                candidate.countryCode.equals(query.region.geocodingCountryCode, ignoreCase = true) &&
                (query.region.geocodingCountryCode != "US" ||
                    candidate.admin1.equals(query.region.displayName, ignoreCase = true))
        } ?: return null
        return result.toResolvedLocation(regionName = query.region.displayName)
    }

    private fun GeocodingResult.toResolvedLocation(regionName: String? = admin1): ResolvedLocation {
        val parts = listOfNotNull(
            name,
            regionName?.takeUnless { it.equals(name, ignoreCase = true) },
            countryCode.takeIf { it.isNotBlank() && it != "US" && regionName == null },
        )
        return ResolvedLocation(
            displayName = parts.joinToString(", "),
            latitude = latitude,
            longitude = longitude,
        )
    }

    override suspend fun getForecast(location: ResolvedLocation): ForecastResponse =
        forecastApi.forecast(location.latitude, location.longitude)
}

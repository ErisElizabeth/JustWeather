package com.justweather.app.data.api

import java.util.Locale

internal sealed interface LocationQuery {
    data class ZipCode(val value: String) : LocationQuery
    data class CityState(val city: String, val region: UsRegion) : LocationQuery
}

internal data class UsRegion(
    val code: String,
    val displayName: String,
    val geocodingCountryCode: String = "US",
)

internal fun parseLocationQuery(input: String): LocationQuery? {
    val cleanInput = input.trim()
    if (FIVE_DIGIT_ZIP.matches(cleanInput)) {
        return LocationQuery.ZipCode(cleanInput)
    }

    val (city, region) = splitCityAndRegion(cleanInput) ?: return null
    return LocationQuery.CityState(city, region)
}

private val FIVE_DIGIT_ZIP = Regex("^[0-9]{5}$")
private val WHITESPACE = Regex("\\s+")

private fun splitCityAndRegion(input: String): Pair<String, UsRegion>? {
    val commaIndex = input.lastIndexOf(',')
    if (commaIndex >= 0) {
        val city = input.substring(0, commaIndex).trim()
        val region = REGION_ALIASES[normalizeRegionAlias(input.substring(commaIndex + 1))]
        return if (city.isNotBlank() && region != null) Pair(city, region) else null
    }

    val words = input.split(WHITESPACE).filter(String::isNotBlank)
    if (words.size < 2) return null
    for (regionWordCount in minOf(3, words.size - 1) downTo 1) {
        val regionText = words.takeLast(regionWordCount).joinToString(" ")
        val region = REGION_ALIASES[normalizeRegionAlias(regionText)] ?: continue
        val city = words.dropLast(regionWordCount).joinToString(" ").trim()
        if (city.isNotBlank()) return Pair(city, region)
    }
    return null
}

private fun normalizeRegionAlias(value: String): String = value
    .trim()
    .lowercase(Locale.US)
    .replace(".", "")
    .replace(WHITESPACE, " ")

private val US_REGIONS = listOf(
    UsRegion("AL", "Alabama"),
    UsRegion("AK", "Alaska"),
    UsRegion("AZ", "Arizona"),
    UsRegion("AR", "Arkansas"),
    UsRegion("CA", "California"),
    UsRegion("CO", "Colorado"),
    UsRegion("CT", "Connecticut"),
    UsRegion("DE", "Delaware"),
    UsRegion("DC", "District of Columbia"),
    UsRegion("FL", "Florida"),
    UsRegion("GA", "Georgia"),
    UsRegion("HI", "Hawaii"),
    UsRegion("ID", "Idaho"),
    UsRegion("IL", "Illinois"),
    UsRegion("IN", "Indiana"),
    UsRegion("IA", "Iowa"),
    UsRegion("KS", "Kansas"),
    UsRegion("KY", "Kentucky"),
    UsRegion("LA", "Louisiana"),
    UsRegion("ME", "Maine"),
    UsRegion("MD", "Maryland"),
    UsRegion("MA", "Massachusetts"),
    UsRegion("MI", "Michigan"),
    UsRegion("MN", "Minnesota"),
    UsRegion("MS", "Mississippi"),
    UsRegion("MO", "Missouri"),
    UsRegion("MT", "Montana"),
    UsRegion("NE", "Nebraska"),
    UsRegion("NV", "Nevada"),
    UsRegion("NH", "New Hampshire"),
    UsRegion("NJ", "New Jersey"),
    UsRegion("NM", "New Mexico"),
    UsRegion("NY", "New York"),
    UsRegion("NC", "North Carolina"),
    UsRegion("ND", "North Dakota"),
    UsRegion("OH", "Ohio"),
    UsRegion("OK", "Oklahoma"),
    UsRegion("OR", "Oregon"),
    UsRegion("PA", "Pennsylvania"),
    UsRegion("RI", "Rhode Island"),
    UsRegion("SC", "South Carolina"),
    UsRegion("SD", "South Dakota"),
    UsRegion("TN", "Tennessee"),
    UsRegion("TX", "Texas"),
    UsRegion("UT", "Utah"),
    UsRegion("VT", "Vermont"),
    UsRegion("VA", "Virginia"),
    UsRegion("WA", "Washington"),
    UsRegion("WV", "West Virginia"),
    UsRegion("WI", "Wisconsin"),
    UsRegion("WY", "Wyoming"),
    UsRegion("AS", "American Samoa", "AS"),
    UsRegion("GU", "Guam", "GU"),
    UsRegion("MP", "Northern Mariana Islands", "MP"),
    UsRegion("PR", "Puerto Rico", "PR"),
    UsRegion("VI", "U.S. Virgin Islands", "VI"),
).associateBy(UsRegion::code)

private val REGION_ALIASES = buildMap {
    US_REGIONS.values.forEach { region ->
        put(normalizeRegionAlias(region.code), region)
        put(normalizeRegionAlias(region.displayName), region)
    }

    fun add(code: String, vararg aliases: String) {
        val region = requireNotNull(US_REGIONS[code])
        aliases.forEach { alias -> put(normalizeRegionAlias(alias), region) }
    }

    add("AL", "Ala")
    add("AZ", "Ariz")
    add("AR", "Ark")
    add("CA", "Calif")
    add("CO", "Colo")
    add("CT", "Conn")
    add("DE", "Del")
    add("FL", "Fla")
    add("IL", "Ill")
    add("IN", "Ind")
    add("KS", "Kan", "Kans")
    add("MA", "Mass")
    add("MI", "Mich")
    add("MN", "Minn")
    add("MS", "Miss")
    add("MT", "Mont")
    add("NE", "Neb", "Nebr")
    add("NV", "Nev")
    add("OK", "Okla")
    add("OR", "Ore", "Oreg")
    add("PA", "Penn", "Penna")
    add("TN", "Tenn")
    add("TX", "Tex")
    add("WA", "Wash")
    add("WV", "WVa", "W Va")
    add("WI", "Wis", "Wisc")
    add("WY", "Wyo")
}

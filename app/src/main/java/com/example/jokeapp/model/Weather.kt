package com.example.jokeapp.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WeatherApiResponse(
    val latitude: Double,
    val longitude: Double,
    @Json(name = "generationtime_ms") val generationTimeMs: Double,
    @Json(name = "utc_offset_seconds") val utcOffsetSeconds: Int,
    val timezone: String,
    @Json(name = "timezone_abbreviation") val timezoneAbbreviation: String,
    val elevation: Double,
    @Json(name = "location_id") val locationId: Int? = null, // Optional field
    @Json(name = "daily_units") val dailyUnits: DailyUnits,
    val daily: DailyWeather
)

@JsonClass(generateAdapter = true)
data class DailyUnits(
    val time: String,
    @Json(name = "weather_code") val weatherCode: String,
    @Json(name = "temperature_2m_max") val temperatureMax: String,
    @Json(name = "temperature_2m_min") val temperatureMin: String,
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: String,
    @Json(name = "cloud_cover_mean") val cloudCoverMean: String
)

@JsonClass(generateAdapter = true)
data class DailyWeather(
    val time: List<String>,
    @Json(name = "weather_code") val weatherCode: List<Int>,
    @Json(name = "temperature_2m_max") val temperatureMax: List<Double>,
    @Json(name = "temperature_2m_min") val temperatureMin: List<Double>,
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int>,
    @Json(name = "cloud_cover_mean") val cloudCoverMean: List<Int>
)

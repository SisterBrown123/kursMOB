package com.example.myapplication.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WeatherResponse(
    @Json(name = "daily") val daily: DailyWeather
)

@JsonClass(generateAdapter = true)
data class DailyWeather(
    @Json(name = "time") val time: List<String>,
    @Json(name = "temperature_2m_max") val temperatureMax: List<Double>,
    @Json(name = "temperature_2m_min") val temperatureMin: List<Double>,
    @Json(name = "precipitation_sum") val precipitationSum: List<Double>,
    @Json(name = "precipitation_probability_max") val precipitationProbability: List<Int>,
    @Json(name = "rain_sum") val rainSum: List<Double>,
    @Json(name = "snowfall_sum") val snowfallSum: List<Double>,
    @Json(name = "windspeed_10m_max") val windSpeedMax: List<Double>,
    @Json(name = "winddirection_10m_dominant") val windDirection: List<Int>,
    @Json(name = "relative_humidity_2m_max") val humidityMax: List<Int>,
    @Json(name = "surface_pressure_max") val pressureMax: List<Double>
)

data class DayWeather(
    val date: String,
    val temperatureMax: Double,
    val temperatureMin: Double,
    val precipitationSum: Double,
    val precipitationProbability: Int,
    val rainSum: Double,
    val snowfallSum: Double,
    val windSpeedMax: Double,
    val windDirection: Int,
    val humidityMax: Int,
    val pressureMax: Double
)

fun WeatherResponse.toDayWeatherList(): List<DayWeather> {
    return daily.time.indices.map { i ->
        DayWeather(
            date = daily.time[i],
            temperatureMax = daily.temperatureMax[i],
            temperatureMin = daily.temperatureMin[i],
            precipitationSum = daily.precipitationSum[i],
            precipitationProbability = daily.precipitationProbability[i],
            rainSum = daily.rainSum[i],
            snowfallSum = daily.snowfallSum[i],
            windSpeedMax = daily.windSpeedMax[i],
            windDirection = daily.windDirection[i],
            humidityMax = daily.humidityMax[i],
            pressureMax = daily.pressureMax[i]
        )
    }
}

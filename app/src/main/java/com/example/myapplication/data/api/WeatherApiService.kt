package com.example.myapplication.data.api

import com.example.myapplication.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String = DAILY_PARAMS,
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7
    ): WeatherResponse

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val DAILY_PARAMS = "temperature_2m_max,temperature_2m_min,precipitation_sum," +
                "precipitation_probability_max,rain_sum,snowfall_sum,windspeed_10m_max," +
                "winddirection_10m_dominant,relative_humidity_2m_max,surface_pressure_max"
    }
}

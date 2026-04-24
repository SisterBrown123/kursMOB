package com.example.myapplication.data.api

import com.example.myapplication.data.model.City
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface CityApiService {

    @GET("v1/city")
    suspend fun searchCity(
        @Query("name") name: String,
        @Header("X-Api-Key") apiKey: String = API_KEY
    ): List<City>

    companion object {
        const val BASE_URL = "https://api.api-ninjas.com/"
        const val API_KEY = "QkRkqiYqDA3GtK1jPjxyyGzm5kia6QEfxA3JIuIt"
    }
}

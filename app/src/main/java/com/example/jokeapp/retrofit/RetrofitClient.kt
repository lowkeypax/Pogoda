package com.example.jokeapp.retrofit

import com.example.jokeapp.model.WeatherApiResponse
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

object RetrofitInstance {
    private const val BASE_URL = "https://api.open-meteo.com/v1/"

    val api: WeatherService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(WeatherService::class.java)
    }
}

interface WeatherService {
    @GET("forecast")
    suspend fun getForecast(
        @Query("latitude") latitudes: String,   // Comma-separated
        @Query("longitude") longitudes: String, // Comma-separated
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,cloud_cover_mean",
        @Query("forecast_days") forecastDays: Int = 16
    ): List<WeatherApiResponse>
}




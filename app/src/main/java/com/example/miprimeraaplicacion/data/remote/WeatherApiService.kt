package com.example.miprimeraaplicacion.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// API externa (Open-Meteo): clima actual para informar sobre el domicilio
interface WeatherApiService {

    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String,
        @Query("timezone") timezone: String
    ): WeatherResponseDto
}

package com.example.miprimeraaplicacion.data.remote

import com.google.gson.annotations.SerializedName

data class WeatherResponseDto(
    val current: CurrentWeatherDto?
)

data class CurrentWeatherDto(
    @SerializedName("temperature_2m")
    val temperature: Double?,

    val precipitation: Double?,

    @SerializedName("weather_code")
    val weatherCode: Int?,

    @SerializedName("wind_speed_10m")
    val windSpeed: Double?
)

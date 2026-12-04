package com.example.miprimeraaplicacion.data.repository

import com.example.miprimeraaplicacion.data.remote.WeatherApiService
import com.example.miprimeraaplicacion.model.WeatherInfo
import com.example.miprimeraaplicacion.util.ApiConfig

class WeatherRepository(
    private val api: WeatherApiService
) {

    suspend fun getCurrentWeather(): WeatherInfo? {
        val current = api.getCurrentWeather(
            latitude = ApiConfig.STORE_LATITUDE,
            longitude = ApiConfig.STORE_LONGITUDE,
            current = "temperature_2m,precipitation,weather_code,wind_speed_10m",
            timezone = "America/Bogota"
        ).current ?: return null

        val temperature = current.temperature ?: return null

        return WeatherInfo(
            temperature = temperature,
            precipitation = current.precipitation ?: 0.0,
            weatherCode = current.weatherCode ?: -1,
            windSpeed = current.windSpeed ?: 0.0
        )
    }
}

package com.example.miprimeraaplicacion.data.remote

import com.example.miprimeraaplicacion.util.ApiConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Cliente de la API propia (MockAPI)
object RetrofitClient {

    private val retrofit: Retrofit =
        Retrofit.Builder()
            .baseUrl(ApiConfig.MOCKAPI_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val api: SupermercadoApiService = retrofit.create(SupermercadoApiService::class.java)
}

// Cliente de la API externa (Open-Meteo)
object WeatherClient {

    private val retrofit: Retrofit =
        Retrofit.Builder()
            .baseUrl(ApiConfig.WEATHER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val api: WeatherApiService = retrofit.create(WeatherApiService::class.java)
}

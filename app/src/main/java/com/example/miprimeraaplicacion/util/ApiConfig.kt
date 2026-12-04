package com.example.miprimeraaplicacion.util

import java.io.IOException

object ApiConfig {

    // 1) API PROPIA (MockAPI): catálogo de productos en línea.
    const val MOCKAPI_BASE_URL = "https://6b106141c997849d0c51bd57.mockapi.io/"

    // 2) API EXTERNA (Open-Meteo): clima de pereira.
    const val WEATHER_BASE_URL = "https://api.open-meteo.com/"
    const val STORE_CITY = "Pereira"
    const val STORE_LATITUDE = 4.79965
    const val STORE_LONGITUDE = -75.70858

    val isMockApiConfigured: Boolean
        get() = !MOCKAPI_BASE_URL.contains("TU_ID_DE_PROYECTO")
}

class ApiNotConfiguredException : IOException(
    "Falta configurar la URL de MockAPI en util/ApiConfig.kt"
)

package com.example.miprimeraaplicacion.model

data class WeatherInfo(
    val temperature: Double,
    val precipitation: Double,
    val weatherCode: Int,
    val windSpeed: Double
) {

    val isRainy: Boolean
        get() = precipitation > 0.0 || weatherCode in 51..67 || weatherCode in 80..99

    val description: String
        get() = when (weatherCode) {
            0 -> "Despejado"
            1, 2 -> "Parcialmente nublado"
            3 -> "Nublado"
            45, 48 -> "Neblina"
            in 51..57 -> "Llovizna"
            in 61..67 -> "Lluvia"
            in 71..77 -> "Nieve"
            in 80..82 -> "Aguaceros"
            in 95..99 -> "Tormenta eléctrica"
            else -> "Clima variable"
        }

    val emoji: String
        get() = when (weatherCode) {
            0 -> "☀️"
            1, 2 -> "⛅"
            3 -> "☁️"
            45, 48 -> "🌫️"
            in 51..67 -> "🌧️"
            in 71..77 -> "❄️"
            in 80..82 -> "🌦️"
            in 95..99 -> "⛈️"
            else -> "🌡️"
        }

    val deliveryMessage: String
        get() = if (isRainy) {
            "Está lloviendo: tu domicilio podría demorar un poco más."
        } else {
            "Buen clima para recibir tu domicilio a tiempo."
        }
}

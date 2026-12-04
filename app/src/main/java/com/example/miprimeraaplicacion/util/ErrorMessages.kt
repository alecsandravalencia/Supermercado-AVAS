package com.example.miprimeraaplicacion.util

import retrofit2.HttpException
import java.io.IOException

fun friendlyError(e: Exception): String {
    return when (e) {
        is ApiNotConfiguredException -> e.message ?: "API sin configurar."
        is HttpException -> "El servidor respondió con un error (código ${e.code()})."
        is IOException -> "No hay conexión a internet o el servidor no responde."
        else -> "Ocurrió un error inesperado. Intenta de nuevo."
    }
}

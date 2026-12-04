package com.example.miprimeraaplicacion.util

import com.example.miprimeraaplicacion.data.local.UserEntity

private const val ADMIN_EMAIL = "alecsandra@avas.com"

fun UserEntity.isAdmin(): Boolean {
    return email.equals(ADMIN_EMAIL, ignoreCase = true)
}
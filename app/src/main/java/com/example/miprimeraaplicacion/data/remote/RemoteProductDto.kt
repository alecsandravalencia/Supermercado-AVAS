package com.example.miprimeraaplicacion.data.remote

data class RemoteProductDto(
    val id: String?,
    val name: String?,
    val category: String?,
    val price: Double?,
    val onSale: Boolean?,
    val emoji: String?
)

data class ProductRequestDto(
    val name: String,
    val category: String,
    val price: Int,
    val onSale: Boolean,
    val emoji: String?
)

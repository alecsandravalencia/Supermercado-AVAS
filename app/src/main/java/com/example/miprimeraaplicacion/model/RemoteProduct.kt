package com.example.miprimeraaplicacion.model

// Producto del catálogo en línea (MockAPI)
data class RemoteProduct(
    val id: String,
    val name: String,
    val category: String,
    val price: Int,
    val onSale: Boolean,
    val emoji: String?
)

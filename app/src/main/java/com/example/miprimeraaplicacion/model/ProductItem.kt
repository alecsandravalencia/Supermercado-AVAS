package com.example.miprimeraaplicacion.model

import com.example.miprimeraaplicacion.data.local.CategoryEntity
import com.example.miprimeraaplicacion.data.local.ProductEntity

data class ProductItem(
    val product: ProductEntity,
    val category: CategoryEntity,
    val isFavorite: Boolean,
    val cartQuantity: Int
)

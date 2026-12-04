package com.example.miprimeraaplicacion.data.repository

import com.example.miprimeraaplicacion.data.remote.ProductRequestDto
import com.example.miprimeraaplicacion.data.remote.RemoteProductDto
import com.example.miprimeraaplicacion.data.remote.SupermercadoApiService
import com.example.miprimeraaplicacion.model.RemoteProduct
import com.example.miprimeraaplicacion.util.ApiConfig
import com.example.miprimeraaplicacion.util.ApiNotConfiguredException
import retrofit2.HttpException
import kotlin.math.roundToInt

// CRUD remoto del catálogo (MockAPI): GET, POST, PUT y DELETE reales con Retrofit
class RemoteProductRepository(
    private val api: SupermercadoApiService
) {

    private fun ensureConfigured() {
        if (!ApiConfig.isMockApiConfigured) throw ApiNotConfiguredException()
    }

    // GET
    suspend fun getProducts(): List<RemoteProduct> {
        ensureConfigured()

        return api.getProducts().mapNotNull { dto -> dto.toModel() }
    }

    // POST
    suspend fun createProduct(
        name: String,
        category: String,
        price: Int,
        onSale: Boolean,
        emoji: String?
    ) {
        ensureConfigured()

        api.createProduct(
            ProductRequestDto(
                name = name.trim(),
                category = category,
                price = price,
                onSale = onSale,
                emoji = emoji?.trim()?.ifBlank { null }
            )
        )
    }

    // PUT
    suspend fun updateProduct(
        id: String,
        name: String,
        category: String,
        price: Int,
        onSale: Boolean,
        emoji: String?
    ) {
        ensureConfigured()

        api.updateProduct(
            id = id,
            product = ProductRequestDto(
                name = name.trim(),
                category = category,
                price = price,
                onSale = onSale,
                emoji = emoji?.trim()?.ifBlank { null }
            )
        )
    }

    // DELETE
    suspend fun deleteProduct(id: String) {
        ensureConfigured()

        val response = api.deleteProduct(id)

        if (!response.isSuccessful) throw HttpException(response)
    }

    private fun RemoteProductDto.toModel(): RemoteProduct? {
        val safeId = id ?: return null
        val safeName = name?.trim().orEmpty()

        if (safeName.isBlank()) return null

        return RemoteProduct(
            id = safeId,
            name = safeName,
            category = category?.trim().orEmpty().ifBlank { "Despensa" },
            price = (price ?: 0.0).roundToInt(),
            onSale = onSale ?: false,
            emoji = emoji?.trim()?.ifBlank { null }
        )
    }
}

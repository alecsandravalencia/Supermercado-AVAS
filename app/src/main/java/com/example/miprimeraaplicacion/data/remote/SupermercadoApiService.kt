package com.example.miprimeraaplicacion.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SupermercadoApiService {

    // GET: consultar
    @GET("products")
    suspend fun getProducts(): List<RemoteProductDto>

    // POST: crear
    @POST("products")
    suspend fun createProduct(
        @Body product: ProductRequestDto
    ): RemoteProductDto

    // PUT: actualizar
    @PUT("products/{id}")
    suspend fun updateProduct(
        @Path("id") id: String,
        @Body product: ProductRequestDto
    ): RemoteProductDto

    // DELETE: eliminar
    @DELETE("products/{id}")
    suspend fun deleteProduct(
        @Path("id") id: String
    ): Response<Unit>
}

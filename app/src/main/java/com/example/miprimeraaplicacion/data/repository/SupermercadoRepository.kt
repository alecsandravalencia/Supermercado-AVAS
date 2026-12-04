package com.example.miprimeraaplicacion.data.repository

import androidx.room.withTransaction
import com.example.miprimeraaplicacion.data.local.CartItemEntity
import com.example.miprimeraaplicacion.data.local.CategoryEntity
import com.example.miprimeraaplicacion.data.local.CouponEntity
import com.example.miprimeraaplicacion.data.local.FavoriteEntity
import com.example.miprimeraaplicacion.data.local.OrderEntity
import com.example.miprimeraaplicacion.data.local.OrderItemEntity
import com.example.miprimeraaplicacion.data.local.OrderWithItems
import com.example.miprimeraaplicacion.data.local.ProductEntity
import com.example.miprimeraaplicacion.data.local.SupermercadoDatabase
import com.example.miprimeraaplicacion.model.ProductItem
import com.example.miprimeraaplicacion.util.calculateTotals
import com.example.miprimeraaplicacion.util.deletePhotoFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

enum class ImportResult { ADDED, DUPLICATE, INVALID }

class SupermercadoRepository(
    private val database: SupermercadoDatabase
) {

    private val productDao = database.productDao()
    private val categoryDao = database.categoryDao()
    private val couponDao = database.couponDao()
    private val orderDao = database.orderDao()
    private val favoriteDao = database.favoriteDao()
    private val cartDao = database.cartDao()


    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()

    val coupons: Flow<List<CouponEntity>> = couponDao.observeAll()

    fun observeProducts(userId: Int?): Flow<List<ProductItem>> {
        val uid = userId ?: NO_USER

        return combine(
            productDao.observeAll(),
            favoriteDao.observeProductIds(uid),
            cartDao.observeItems(uid)
        ) { products, favoriteIds, cartItems ->
            val favorites = favoriteIds.toSet()
            val quantities = cartItems.associate { it.productId to it.quantity }

            products.map { row ->
                ProductItem(
                    product = row.product,
                    category = row.category,
                    isFavorite = row.product.id in favorites,
                    cartQuantity = quantities[row.product.id] ?: 0
                )
            }
        }
    }

    fun observeOrders(userId: Int?): Flow<List<OrderWithItems>> {
        return orderDao.observeByUser(userId ?: NO_USER)
    }

    // ---------- PRODUCTOS (CRUD) ----------

    suspend fun addProduct(
        name: String,
        categoryId: Int,
        price: Int,
        onSale: Boolean,
        emoji: String?,
        photoPath: String?
    ) {
        val cleanName = name.trim()

        if (cleanName.isBlank() || price <= 0) return

        productDao.insert(
            ProductEntity(
                name = cleanName,
                categoryId = categoryId,
                price = price,
                onSale = onSale,
                emoji = emoji?.trim()?.ifBlank { null },
                photoPath = photoPath
            )
        )
    }

    suspend fun updateProduct(
        productId: Int,
        name: String,
        categoryId: Int,
        price: Int,
        onSale: Boolean,
        emoji: String?,
        photoPath: String?
    ) {
        val entity = productDao.findById(productId) ?: return

        val cleanName = name.trim()

        if (cleanName.isBlank() || price <= 0) return

        productDao.update(
            entity.copy(
                name = cleanName,
                categoryId = categoryId,
                price = price,
                onSale = onSale,
                emoji = emoji?.trim()?.ifBlank { null },
                photoPath = photoPath
            )
        )

        if (entity.photoPath != null && entity.photoPath != photoPath) {
            deletePhotoFile(entity.photoPath)
        }
    }

    suspend fun deleteProduct(productId: Int) {
        val entity = productDao.findById(productId) ?: return

        // Los favoritos y carritos de ese producto se eliminan solos (ON DELETE CASCADE)
        productDao.delete(entity)

        deletePhotoFile(entity.photoPath)
    }

    suspend fun importRemoteProduct(
        name: String,
        categoryName: String,
        price: Int,
        onSale: Boolean,
        emoji: String?
    ): ImportResult {
        val cleanName = name.trim()

        if (cleanName.isBlank() || price <= 0) return ImportResult.INVALID

        if (productDao.findByName(cleanName) != null) return ImportResult.DUPLICATE

        val allCategories = categoryDao.getAll()

        if (allCategories.isEmpty()) return ImportResult.INVALID

        val category = allCategories.firstOrNull {
            it.name.equals(categoryName.trim(), ignoreCase = true)
        } ?: allCategories.firstOrNull {
            it.name == "Despensa"
        } ?: allCategories.first()

        productDao.insert(
            ProductEntity(
                name = cleanName,
                categoryId = category.id,
                price = price,
                onSale = onSale,
                emoji = emoji?.trim()?.ifBlank { null }
            )
        )

        return ImportResult.ADDED
    }

    // ---------- FAVORITOS ----------

    suspend fun toggleFavorite(userId: Int, productId: Int) {
        database.withTransaction {
            if (favoriteDao.count(userId, productId) > 0) {
                favoriteDao.delete(userId, productId)
            } else {
                favoriteDao.insert(FavoriteEntity(userId, productId))
            }
        }
    }

    // ---------- CARRITO ----------

    suspend fun increaseQuantity(userId: Int, productId: Int) {
        database.withTransaction {
            val current = cartDao.quantityOf(userId, productId) ?: 0

            cartDao.upsert(CartItemEntity(userId, productId, current + 1))
        }
    }

    suspend fun decreaseQuantity(userId: Int, productId: Int) {
        database.withTransaction {
            val current = cartDao.quantityOf(userId, productId) ?: return@withTransaction

            if (current <= 1) {
                cartDao.remove(userId, productId)
            } else {
                cartDao.upsert(CartItemEntity(userId, productId, current - 1))
            }
        }
    }

    suspend fun clearCart(userId: Int) {
        cartDao.clear(userId)
    }

    // ---------- CUPONES ----------

    suspend fun findActiveCoupon(code: String): CouponEntity? {
        val cleanCode = code.trim()

        if (cleanCode.isBlank()) return null

        return couponDao.findActiveByCode(cleanCode)
    }


    suspend fun addCoupon(code: String, discountPercent: Int): Boolean {
        val cleanCode = code.trim().uppercase()

        if (cleanCode.isBlank() || discountPercent !in 1..100) return false

        val id = couponDao.insert(
            CouponEntity(
                code = cleanCode,
                discountPercent = discountPercent
            )
        )

        return id != -1L
    }

    suspend fun toggleCoupon(coupon: CouponEntity) {
        couponDao.update(
            coupon.copy(isActive = !coupon.isActive)
        )
    }

    suspend fun deleteCoupon(coupon: CouponEntity) {
        couponDao.delete(coupon)
    }

    suspend fun checkout(userId: Int, coupon: CouponEntity?): Int? {
        return database.withTransaction {
            val cartItems = cartDao.getItems(userId)

            val lines = cartItems.mapNotNull { item ->
                productDao.findById(item.productId)?.let { product ->
                    product to item.quantity
                }
            }

            if (lines.isEmpty()) return@withTransaction null

            val subtotal = lines.sumOf { (product, quantity) -> product.price * quantity }
            val totals = calculateTotals(
                subtotal = subtotal,
                discountPercent = coupon?.discountPercent ?: 0
            )

            val orderId = orderDao.insertOrder(
                OrderEntity(
                    userId = userId,
                    createdAt = System.currentTimeMillis(),
                    itemCount = lines.sumOf { (_, quantity) -> quantity },
                    subtotal = totals.subtotal,
                    discount = totals.discount,
                    shipping = totals.shipping,
                    total = totals.total,
                    couponCode = coupon?.code
                )
            ).toInt()

            orderDao.insertItems(
                lines.map { (product, quantity) ->
                    OrderItemEntity(
                        orderId = orderId,
                        productName = product.name,
                        unitPrice = product.price,
                        quantity = quantity
                    )
                }
            )

            cartDao.clear(userId)

            totals.total
        }
    }

    private companion object {
        const val NO_USER = -1
    }
}

package com.example.miprimeraaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miprimeraaplicacion.data.local.CouponEntity
import com.example.miprimeraaplicacion.data.repository.ImportResult
import com.example.miprimeraaplicacion.data.repository.SupermercadoRepository
import com.example.miprimeraaplicacion.model.ProductItem
import com.example.miprimeraaplicacion.model.RemoteProduct
import com.example.miprimeraaplicacion.util.CartTotals
import com.example.miprimeraaplicacion.util.calculateTotals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OrderStats(
    val orderCount: Int = 0,
    val totalSpent: Int = 0,
    val averageOrder: Int = 0,
    val biggestOrder: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class SupermercadoViewModel(
    private val repository: SupermercadoRepository
) : ViewModel() {

    // ---------- USUARIO ACTIVO ----------
    private val _userId = MutableStateFlow<Int?>(null)

    fun setUser(userId: Int?) {
        if (_userId.value == userId) return

        _userId.value = userId
        _budget.value = null
        _searchQuery.value = ""
        _selectedCategoryId.value = null
        _appliedCoupon.value = null
        _couponError.value = false
        _lastOrderTotal.value = null
        _isCheckingOut.value = false
    }

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    // ---------- DATOS DE ROOM ----------

    val products: StateFlow<List<ProductItem>> = _userId
        .flatMapLatest { userId -> repository.observeProducts(userId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val categories = repository.categories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val coupons = repository.coupons.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val orders = _userId
        .flatMapLatest { userId -> repository.observeOrders(userId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ---------- BÚSQUEDA Y FILTRO POR CATEGORÍA ----------

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId = _selectedCategoryId.asStateFlow()

    fun changeSearch(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    val filteredProducts = combine(
        products,
        _searchQuery,
        _selectedCategoryId
    ) { list, query, categoryId ->
        list.filter { item ->
            val matchesSearch = item.product.name.contains(query.trim(), ignoreCase = true)
            val matchesCategory = categoryId == null || item.product.categoryId == categoryId

            matchesSearch && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    // ---------- FAVORITOS ----------

    val favoriteProducts = products.map { list ->
        list.filter { item -> item.isFavorite }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun toggleFavorite(productId: Int) {
        val userId = _userId.value ?: return

        viewModelScope.launch {
            repository.toggleFavorite(userId, productId)
        }
    }

    // ---------- CARRITO ----------

    val cartProducts = products.map { list ->
        list.filter { item -> item.cartQuantity > 0 }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val cartCount = products.map { list ->
        list.sumOf { item -> item.cartQuantity }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0
    )

    fun increaseQuantity(productId: Int) {
        val userId = _userId.value ?: return

        viewModelScope.launch {
            repository.increaseQuantity(userId, productId)
        }
    }

    fun decreaseQuantity(productId: Int) {
        val userId = _userId.value ?: return

        viewModelScope.launch {
            repository.decreaseQuantity(userId, productId)
        }
    }

    fun clearCart() {
        val userId = _userId.value ?: return

        viewModelScope.launch {
            repository.clearCart(userId)
            resetCoupon()
        }
    }

    // ---------- CUPÓN APLICADO EN EL CARRITO ----------

    private val _appliedCoupon = MutableStateFlow<CouponEntity?>(null)
    val appliedCoupon = _appliedCoupon.asStateFlow()

    private val _couponError = MutableStateFlow(false)
    val couponError = _couponError.asStateFlow()

    fun applyCoupon(code: String) {
        viewModelScope.launch {
            val coupon = repository.findActiveCoupon(code)

            _appliedCoupon.value = coupon
            _couponError.value = coupon == null
        }
    }

    fun clearCouponError() {
        _couponError.value = false
    }

    private fun resetCoupon() {
        _appliedCoupon.value = null
        _couponError.value = false
    }

    // ---------- PRESUPUESTO DEL CARRITO ----------

    private val _budget = MutableStateFlow<Int?>(null)
    val budget = _budget.asStateFlow()

    fun setBudget(amount: Int?) {
        _budget.value = amount?.takeIf { it > 0 }
    }

    val cartTotals: StateFlow<CartTotals> = combine(
        cartProducts,
        _appliedCoupon
    ) { cart, coupon ->
        val subtotal = cart.sumOf { item -> item.product.price * item.cartQuantity }

        calculateTotals(
            subtotal = subtotal,
            discountPercent = coupon?.discountPercent ?: 0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CartTotals(0, 0, 0)
    )

    // ---------- FINALIZAR COMPRA ----------

    private val _lastOrderTotal = MutableStateFlow<Int?>(null)
    val lastOrderTotal = _lastOrderTotal.asStateFlow()

    // Evita pedidos duplicados por doble toque en "Finalizar compra"
    private val _isCheckingOut = MutableStateFlow(false)
    val isCheckingOut = _isCheckingOut.asStateFlow()

    fun checkout() {
        val userId = _userId.value ?: return

        if (_isCheckingOut.value) return

        _isCheckingOut.value = true

        viewModelScope.launch {
            try {
                val total = repository.checkout(userId, _appliedCoupon.value)

                // Si mientras tanto cambió el usuario, no se muestra nada del anterior
                if (total != null && _userId.value == userId) {
                    _lastOrderTotal.value = total
                    resetCoupon()
                }
            } finally {
                _isCheckingOut.value = false
            }
        }
    }

    fun dismissOrderDialog() {
        _lastOrderTotal.value = null
    }

    // ---------- HISTORIAL Y ESTADÍSTICAS ----------

    val orderStats = orders.map { list ->
        if (list.isEmpty()) {
            OrderStats()
        } else {
            val totals = list.map { it.order.total }

            OrderStats(
                orderCount = list.size,
                totalSpent = totals.sum(),
                averageOrder = totals.sum() / list.size,
                biggestOrder = totals.max()
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OrderStats()
    )

    // ---------- GESTIÓN DE PRODUCTOS ----------

    fun addProduct(
        name: String,
        categoryId: Int,
        price: Int,
        onSale: Boolean,
        emoji: String?,
        photoPath: String?
    ) {
        viewModelScope.launch {
            repository.addProduct(name, categoryId, price, onSale, emoji, photoPath)
        }
    }

    fun updateProduct(
        productId: Int,
        name: String,
        categoryId: Int,
        price: Int,
        onSale: Boolean,
        emoji: String?,
        photoPath: String?
    ) {
        viewModelScope.launch {
            repository.updateProduct(productId, name, categoryId, price, onSale, emoji, photoPath)
        }
    }

    fun deleteProduct(productId: Int) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }

    // ---------- IMPORTAR DESDE EL CATÁLOGO EN LÍNEA (MockAPI → Room) ----------

    fun importRemoteProduct(remote: RemoteProduct) {
        viewModelScope.launch {
            val result = repository.importRemoteProduct(
                name = remote.name,
                categoryName = remote.category,
                price = remote.price,
                onSale = remote.onSale,
                emoji = remote.emoji
            )

            _events.tryEmit(
                when (result) {
                    ImportResult.ADDED -> "✅ \"${remote.name}\" se agregó a tu catálogo local"
                    ImportResult.DUPLICATE -> "\"${remote.name}\" ya existe en tu catálogo local"
                    ImportResult.INVALID -> "No se pudo importar \"${remote.name}\" (datos incompletos)"
                }
            )
        }
    }

    fun importRemoteProducts(list: List<RemoteProduct>) {
        viewModelScope.launch {
            var added = 0
            var duplicated = 0

            list.forEach { remote ->
                when (
                    repository.importRemoteProduct(
                        name = remote.name,
                        categoryName = remote.category,
                        price = remote.price,
                        onSale = remote.onSale,
                        emoji = remote.emoji
                    )
                ) {
                    ImportResult.ADDED -> added++
                    ImportResult.DUPLICATE -> duplicated++
                    ImportResult.INVALID -> Unit
                }
            }

            _events.tryEmit("⬇️ Importados: $added nuevos, $duplicated ya existían")
        }
    }

    // ---------- GESTIÓN DE CUPONES ----------

    fun addCoupon(
        code: String,
        discountPercent: Int,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.addCoupon(code, discountPercent))
        }
    }

    fun toggleCoupon(coupon: CouponEntity) {
        viewModelScope.launch {
            repository.toggleCoupon(coupon)

            if (_appliedCoupon.value?.id == coupon.id) {
                resetCoupon()
            }
        }
    }

    fun deleteCoupon(coupon: CouponEntity) {
        viewModelScope.launch {
            repository.deleteCoupon(coupon)

            if (_appliedCoupon.value?.id == coupon.id) {
                resetCoupon()
            }
        }
    }
}

class SupermercadoViewModelFactory(
    private val repository: SupermercadoRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(SupermercadoViewModel::class.java))

        return SupermercadoViewModel(repository) as T
    }
}

package com.example.miprimeraaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miprimeraaplicacion.data.repository.RemoteProductRepository
import com.example.miprimeraaplicacion.model.RemoteProduct
import com.example.miprimeraaplicacion.util.friendlyError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RemoteProductViewModel(
    private val repository: RemoteProductRepository
) : ViewModel() {

    private var loadJob: Job? = null

    private val _products = MutableStateFlow<List<RemoteProduct>>(emptyList())
    val products: StateFlow<List<RemoteProduct>> = _products.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    // GET
    fun loadProducts() {
        if (_isSaving.value) return

        loadJob?.cancel()

        _isLoading.value = true
        _errorMessage.value = null

        loadJob = viewModelScope.launch {
            try {
                _products.value = repository.getProducts()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = friendlyError(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // POST
    fun createProduct(
        name: String,
        category: String,
        price: Int,
        onSale: Boolean,
        emoji: String?
    ) {
        if (name.isBlank() || price <= 0) return

        executeOperation("☁️ Producto creado en el servidor") {
            repository.createProduct(name, category, price, onSale, emoji)
        }
    }

    // PUT
    fun updateProduct(
        id: String,
        name: String,
        category: String,
        price: Int,
        onSale: Boolean,
        emoji: String?
    ) {
        if (name.isBlank() || price <= 0) return

        executeOperation("☁️ Producto actualizado en el servidor") {
            repository.updateProduct(id, name, category, price, onSale, emoji)
        }
    }

    // DELETE
    fun deleteProduct(id: String) {
        executeOperation("🗑️ Producto eliminado del servidor") {
            repository.deleteProduct(id)
        }
    }

    private fun executeOperation(
        successMessage: String,
        operation: suspend () -> Unit
    ) {
        if (_isSaving.value || _isLoading.value) return

        _isSaving.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                operation()
                _events.tryEmit(successMessage)

                try {
                    _products.value = repository.getProducts()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _errorMessage.value =
                        "La operación se realizó, pero no se pudo actualizar la lista. " +
                                friendlyError(e)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = "No fue posible completar la operación. " + friendlyError(e)
            } finally {
                _isSaving.value = false
            }
        }
    }
}

class RemoteProductViewModelFactory(
    private val repository: RemoteProductRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(RemoteProductViewModel::class.java))

        return RemoteProductViewModel(repository) as T
    }
}

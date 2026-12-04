package com.example.miprimeraaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miprimeraaplicacion.data.local.UserEntity
import com.example.miprimeraaplicacion.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

class SessionViewModel(
    repository: UserRepository
) : ViewModel() {

    val users: StateFlow<List<UserEntity>?> = repository.users.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()

    fun login(user: UserEntity) {
        val selected = users.value?.firstOrNull { it.id == user.id } ?: return

        _currentUser.value = selected
    }

    fun logout() {
        _currentUser.value = null
    }
}

class SessionViewModelFactory(
    private val repository: UserRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(SessionViewModel::class.java))

        return SessionViewModel(repository) as T
    }
}

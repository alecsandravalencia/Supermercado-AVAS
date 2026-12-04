package com.example.miprimeraaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miprimeraaplicacion.data.repository.WeatherRepository
import com.example.miprimeraaplicacion.model.WeatherInfo
import com.example.miprimeraaplicacion.util.friendlyError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Estados de la consulta a la API externa
sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val info: WeatherInfo) : WeatherUiState
    data object Empty : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _state = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        load()
    }

    fun load() {
        job?.cancel()

        _state.value = WeatherUiState.Loading

        job = viewModelScope.launch {
            try {
                val info = repository.getCurrentWeather()

                _state.value = if (info == null) {
                    WeatherUiState.Empty
                } else {
                    WeatherUiState.Success(info)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = WeatherUiState.Error(friendlyError(e))
            }
        }
    }
}

class WeatherViewModelFactory(
    private val repository: WeatherRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(WeatherViewModel::class.java))

        return WeatherViewModel(repository) as T
    }
}

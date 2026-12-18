package com.example.drivenext.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.CarRepositoryImpl
import com.example.drivenext.domain.Car
import com.example.drivenext.domain.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val repository: CarRepository = CarRepositoryImpl()

    private val _state = MutableStateFlow<HomeState>(HomeState.Loading)
    val state = _state.asStateFlow()

    init { loadCars() } // стартуем сразу при создании экрана

    fun loadCars() {
        viewModelScope.launch {
            _state.value = HomeState.Loading
            try {
                _state.value = HomeState.Loaded(repository.loadCars())
            } catch (_: Exception) {
                _state.value = HomeState.Error
            }
        }
    }
}

sealed interface HomeState {
    data object Loading : HomeState
    data class Loaded(val cars: List<Car>) : HomeState
    data object Error : HomeState // текст ошибки фиксированный, лежит в strings
}
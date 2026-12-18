package com.example.drivenext.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.CarRepositoryImpl
import com.example.drivenext.domain.Car
import com.example.drivenext.domain.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {

    private val repository: CarRepository = CarRepositoryImpl()

    private val _state = MutableStateFlow<SearchState>(SearchState.Loading)
    val state = _state.asStateFlow()

    // query передаёт фрагмент; retry вызывает этот же метод повторно.
    fun search(query: String) {
        viewModelScope.launch {
            _state.value = SearchState.Loading
            try {
                _state.value = SearchState.Loaded(repository.searchCars(query))
            } catch (_: Exception) {
                _state.value = SearchState.Error
            }
        }
    }
}

sealed interface SearchState {
    data object Loading : SearchState
    data class Loaded(val cars: List<Car>) : SearchState
    data object Error : SearchState
}
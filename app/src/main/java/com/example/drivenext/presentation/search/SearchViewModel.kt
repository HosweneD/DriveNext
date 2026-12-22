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

    private var currentQuery: String = ""

    /** Запуск поиска по строке. Пустой запрос = все автомобили. */
    fun search(query: String) {
        currentQuery = query.trim()
        viewModelScope.launch {
            _state.value = SearchState.Loading
            try {
                val cars = if (currentQuery.isEmpty()) {
                    repository.getCars()
                } else {
                    repository.searchCars(currentQuery)
                }
                _state.value = SearchState.Loaded(cars)
            } catch (e: Exception) {
                _state.value = SearchState.Error(
                    isSearch = currentQuery.isNotEmpty(),
                    message = e.message
                )
            }
        }
    }

    fun retry() {
        search(currentQuery)
    }
}

sealed interface SearchState {
    data object Loading : SearchState
    data class Loaded(val cars: List<Car>) : SearchState
    data class Error(val isSearch: Boolean, val message: String? = null) : SearchState
}
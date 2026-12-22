package com.example.drivenext.presentation.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.FavoritesRepositoryImpl
import com.example.drivenext.domain.Car
import com.example.drivenext.domain.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FavoritesRepository =
        FavoritesRepositoryImpl(application.applicationContext)

    private val _state = MutableStateFlow<FavoritesState>(FavoritesState.Loading)
    val state = _state.asStateFlow()

    fun loadFavorites() {
        viewModelScope.launch {
            _state.value = FavoritesState.Loading
            try {
                _state.value = FavoritesState.Loaded(repository.getFavorites())
            } catch (e: Exception) {
                _state.value = FavoritesState.Error(e.message)
            }
        }
    }
}

sealed interface FavoritesState {
    data object Loading : FavoritesState
    data class Loaded(val cars: List<Car>) : FavoritesState
    data class Error(val message: String?) : FavoritesState
}
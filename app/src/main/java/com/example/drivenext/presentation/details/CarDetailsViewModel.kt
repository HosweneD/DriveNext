package com.example.drivenext.presentation.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.CarRepositoryImpl
import com.example.drivenext.data.FavoritesRepositoryImpl
import com.example.drivenext.domain.Car
import com.example.drivenext.domain.CarRepository
import com.example.drivenext.domain.FavoritesRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CarDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val carRepository: CarRepository = CarRepositoryImpl()
    private val favoritesRepository: FavoritesRepository =
        FavoritesRepositoryImpl(application.applicationContext)

    private val _state = MutableStateFlow<CarDetailsState>(CarDetailsState.Loading)
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<CarDetailsEvent>()
    val events = _events.asSharedFlow()

    private var carId: String? = null
    private var isFavoriteUpdating = false

    fun load(id: String) {
        carId = id
        viewModelScope.launch {
            _state.value = CarDetailsState.Loading
            try {
                val car = carRepository.getCarById(id)
                val favorite = favoritesRepository.isFavorite(id)
                _state.value = CarDetailsState.Loaded(car = car, isFavorite = favorite)
            } catch (e: Exception) {
                _state.value = CarDetailsState.Error
            }
        }
    }

    fun retry() {
        carId?.let { load(it) }
    }

    fun toggleFavorite() {
        val current = _state.value as? CarDetailsState.Loaded ?: return
        if (isFavoriteUpdating) return

        viewModelScope.launch {
            isFavoriteUpdating = true
            try {
                if (current.isFavorite) {
                    favoritesRepository.removeFavorite(current.car.id)
                } else {
                    favoritesRepository.addFavorite(current.car)
                }
                _state.value = current.copy(isFavorite = !current.isFavorite)
            } catch (e: Exception) {
                _events.emit(CarDetailsEvent.FavoriteError)
            } finally {
                isFavoriteUpdating = false
            }
        }
    }
}

sealed interface CarDetailsState {
    data object Loading : CarDetailsState
    data class Loaded(val car: Car, val isFavorite: Boolean) : CarDetailsState
    data object Error : CarDetailsState
}

sealed interface CarDetailsEvent {
    data object FavoriteError : CarDetailsEvent
}
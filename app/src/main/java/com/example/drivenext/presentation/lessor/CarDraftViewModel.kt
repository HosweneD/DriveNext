package com.example.drivenext.presentation.lessor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.CarRepositoryImpl
import com.example.drivenext.domain.Car
import com.example.drivenext.domain.CarDraft
import com.example.drivenext.domain.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CarDraftViewModel : ViewModel() {

    private val repository: CarRepository = CarRepositoryImpl()

    var draft: CarDraft = CarDraft()
        private set

    private val _submitState = MutableStateFlow<AddCarSubmitState>(AddCarSubmitState.Idle)
    val submitState = _submitState.asStateFlow()

    fun setAddress(address: String) {
        draft = draft.copy(address = address.trim())
    }

    fun setDetails(
        year: Int,
        brand: String,
        model: String,
        transmission: String,
        fuel: String,
        mileage: Int,
        pricePerDay: Int,
        description: String
    ) {
        draft = draft.copy(
            year = year,
            brand = brand.trim(),
            model = model.trim(),
            transmission = transmission,
            fuel = fuel,
            mileage = mileage,
            pricePerDay = pricePerDay,
            description = description.trim()
        )
    }

    fun setPhotos(uris: List<String>) {
        draft = draft.copy(photoUris = uris)
    }

    fun submitCar(photoBytes: List<ByteArray>) {
        val current = draft
        if (current.address.isBlank() ||
            current.brand.isBlank() ||
            current.model.isBlank() ||
            current.year == null ||
            current.transmission.isBlank() ||
            current.fuel.isBlank() ||
            current.mileage == null ||
            current.pricePerDay == null ||
            current.description.isBlank() ||
            photoBytes.isEmpty()
        ) {
            _submitState.value = AddCarSubmitState.Error("Заполните все поля и добавьте фотографии")
            return
        }

        viewModelScope.launch {
            _submitState.value = AddCarSubmitState.Submitting
            try {
                val car = repository.addCar(current, photoBytes)
                _submitState.value = AddCarSubmitState.Success(car)
            } catch (e: Exception) {
                _submitState.value = AddCarSubmitState.Error(
                    e.message ?: "Не удалось добавить автомобиль"
                )
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = AddCarSubmitState.Idle
    }

    fun reset() {
        draft = CarDraft()
        _submitState.value = AddCarSubmitState.Idle
    }
}

sealed interface AddCarSubmitState {
    data object Idle : AddCarSubmitState
    data object Submitting : AddCarSubmitState
    data class Success(val car: Car) : AddCarSubmitState
    data class Error(val message: String) : AddCarSubmitState
}
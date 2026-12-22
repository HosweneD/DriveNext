package com.example.drivenext.presentation.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.BookingRepositoryImpl
import com.example.drivenext.domain.Booking
import com.example.drivenext.domain.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookingsViewModel : ViewModel() {

    private val repository: BookingRepository = BookingRepositoryImpl()

    private val _state = MutableStateFlow<BookingsState>(BookingsState.Loading)
    val state = _state.asStateFlow()

    fun loadBookings() {
        viewModelScope.launch {
            _state.value = BookingsState.Loading
            try {
                _state.value = BookingsState.Loaded(repository.getUserBookings())
            } catch (e: Exception) {
                _state.value = BookingsState.Error(e.message)
            }
        }
    }
}

sealed interface BookingsState {
    data object Loading : BookingsState
    data class Loaded(val bookings: List<Booking>) : BookingsState
    data class Error(val message: String?) : BookingsState
}
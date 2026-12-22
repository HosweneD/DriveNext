package com.example.drivenext.presentation.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.BookingRepositoryImpl
import com.example.drivenext.domain.Booking
import com.example.drivenext.domain.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookingDetailsViewModel : ViewModel() {

    private val repository: BookingRepository = BookingRepositoryImpl()

    private val _state = MutableStateFlow<BookingDetailsState>(BookingDetailsState.Loading)
    val state = _state.asStateFlow()

    private var bookingId: String? = null
    private var lastBooking: Booking? = null

    fun load(id: String) {
        bookingId = id
        viewModelScope.launch {
            _state.value = BookingDetailsState.Loading
            try {
                val booking = repository.getBookingById(id)
                lastBooking = booking
                _state.value = BookingDetailsState.Loaded(booking)
            } catch (e: Exception) {
                _state.value = BookingDetailsState.Error(e.message)
            }
        }
    }

    fun retry() {
        bookingId?.let { load(it) }
    }

    fun cancelBooking() {
        val current = lastBooking ?: return
        viewModelScope.launch {
            _state.value = BookingDetailsState.Cancelling
            try {
                repository.cancelBooking(current.id)
                _state.value = BookingDetailsState.Cancelled
            } catch (e: Exception) {
                _state.value = BookingDetailsState.CancelError(e.message)
            }
        }
    }

    fun dismissCancelError() {
        lastBooking?.let { _state.value = BookingDetailsState.Loaded(it) }
    }
}

sealed interface BookingDetailsState {
    data object Loading : BookingDetailsState
    data class Loaded(val booking: Booking) : BookingDetailsState
    data object Cancelling : BookingDetailsState
    data object Cancelled : BookingDetailsState
    data class Error(val message: String? = null) : BookingDetailsState
    data class CancelError(val message: String? = null) : BookingDetailsState
}
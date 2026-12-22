package com.example.drivenext.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.BookingRepositoryImpl
import com.example.drivenext.data.CarRepositoryImpl
import com.example.drivenext.data.CheckoutConstants
import com.example.drivenext.domain.Booking
import com.example.drivenext.domain.BookingRepository
import com.example.drivenext.domain.Car
import com.example.drivenext.domain.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

class CheckoutViewModel : ViewModel() {

    private val carRepository: CarRepository = CarRepositoryImpl()
    private val bookingRepository: BookingRepository = BookingRepositoryImpl()

    private val _state = MutableStateFlow<CheckoutState>(CheckoutState.Loading)
    val state = _state.asStateFlow()

    private var carId: String? = null
    private var car: Car? = null

    private var startDateTime: LocalDateTime = LocalDateTime.now()
        .withHour(8).withMinute(0).withSecond(0).withNano(0)
    private var endDateTime: LocalDateTime = startDateTime.plusDays(1)

    fun load(id: String) {
        carId = id
        viewModelScope.launch {
            _state.value = CheckoutState.Loading
            try {
                val loadedCar = carRepository.getCarById(id)
                car = loadedCar
                emitLoaded()
            } catch (e: Exception) {
                _state.value = CheckoutState.Error
            }
        }
    }

    fun retry() {
        carId?.let { load(it) }
    }

    fun setStartDate(date: LocalDate) {
        startDateTime = LocalDateTime.of(date, LocalTime.of(8, 0))
        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = startDateTime.plusDays(1)
        }
        emitLoaded()
    }

    fun setEndDate(date: LocalDate) {
        endDateTime = LocalDateTime.of(date, LocalTime.of(8, 0))
        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = startDateTime.plusDays(1)
        }
        emitLoaded()
    }

    private fun calculateDays(): Int {
        val diff = ChronoUnit.DAYS.between(startDateTime, endDateTime)
        return if (diff > 0) diff.toInt() else 1
    }

    private fun emitLoaded() {
        val currentCar = car ?: return
        val days = calculateDays()
        val rentTotal = currentCar.pricePerDay * days
        val insuranceTotal = CheckoutConstants.INSURANCE_PER_DAY * days
        _state.value = CheckoutState.Loaded(
            car = currentCar,
            startDateTime = startDateTime,
            endDateTime = endDateTime,
            days = days,
            rentTotal = rentTotal,
            insuranceTotal = insuranceTotal,
            total = rentTotal + insuranceTotal,
            deposit = CheckoutConstants.DEPOSIT
        )
    }

    /** Оформление бронирования и переход на экран успеха. */
    fun continueBooking() {
        val currentCar = car ?: return
        val loaded = _state.value as? CheckoutState.Loaded ?: return
        if (!loaded.endDateTime.isAfter(loaded.startDateTime)) {
            _state.value = loaded.copy(errorMessage = CheckoutError.DATES_INVALID)
            return
        }

        viewModelScope.launch {
            _state.value = CheckoutState.Submitting
            try {
                val booking = bookingRepository.createBooking(
                    car = currentCar,
                    startDateIso = loaded.startDateTime.toString(),
                    endDateIso = loaded.endDateTime.toString(),
                    days = loaded.days,
                    totalPrice = loaded.total
                )
                _state.value = CheckoutState.Success(booking)
            } catch (e: Exception) {
                // Если таблица bookings ещё не создана/нет сети — всё равно
                // переходим на экран успеха по требованию, но можно показать ошибку.
                _state.value = CheckoutState.Error
            }
        }
    }

    fun clearError() {
        val current = _state.value as? CheckoutState.Loaded ?: return
        if (current.errorMessage != null) {
            _state.value = current.copy(errorMessage = null)
        }
    }
}

sealed interface CheckoutState {
    data object Loading : CheckoutState
    data class Loaded(
        val car: Car,
        val startDateTime: LocalDateTime,
        val endDateTime: LocalDateTime,
        val days: Int,
        val rentTotal: Int,
        val insuranceTotal: Int,
        val total: Int,
        val deposit: Int,
        val errorMessage: CheckoutError? = null
    ) : CheckoutState
    data object Submitting : CheckoutState
    data class Success(val booking: Booking) : CheckoutState
    data object Error : CheckoutState
}

enum class CheckoutError { DATES_INVALID }
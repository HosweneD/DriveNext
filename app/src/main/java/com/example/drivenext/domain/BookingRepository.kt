package com.example.drivenext.domain

interface BookingRepository {
    suspend fun createBooking(
        car: Car,
        startDateIso: String,
        endDateIso: String,
        days: Int,
        totalPrice: Int
    ): Booking

    suspend fun getUserBookings(): List<Booking>
    suspend fun getBookingById(id: String): Booking
    suspend fun cancelBooking(id: String)
}
package com.example.drivenext.domain

data class Booking(
    val id: String,
    val userId: String,
    val carId: String,
    val brand: String,
    val model: String,
    val startDateIso: String,
    val endDateIso: String,
    val days: Int,
    val pricePerDay: Int,
    val insurancePerDay: Int,
    val totalPrice: Int,
    val deposit: Int,
    val address: String,
    val status: String,
    val createdAtIso: String? = null,
    val carImageUrl: String? = null,
    val driverName: String = "",
    val licenseNumber: String = ""
) {
    val isActive: Boolean
        get() = status.equals("active", ignoreCase = true) ||
                status.equals("approved", ignoreCase = true)

    val isCancelled: Boolean
        get() = status.equals("cancelled", ignoreCase = true) ||
                status.equals("canceled", ignoreCase = true)

    val isCompleted: Boolean
        get() = !isActive && !isCancelled

    val carTitle: String
        get() = listOf(brand, model)
            .filter { it.isNotBlank() }
            .joinToString(" ")
}
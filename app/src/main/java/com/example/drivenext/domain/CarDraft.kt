package com.example.drivenext.domain

data class CarDraft(
    val address: String = "",
    val brand: String = "",
    val model: String = "",
    val year: Int? = null,
    val mileage: Int? = null,
    val transmission: String = "",
    val fuel: String = "",
    val pricePerDay: Int? = null,
    val description: String = "",
    val photoUris: List<String> = emptyList()
)
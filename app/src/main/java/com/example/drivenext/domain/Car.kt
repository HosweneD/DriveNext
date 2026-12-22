package com.example.drivenext.domain

data class Car(
    val id: String,
    val brand: String,
    val model: String,
    val pricePerDay: Int,
    val transmission: String,
    val fuel: String,
    val imageUrl: String? = null,
    val year: Int? = null,
    val address: String = "",
    val description: String = ""
) {
    val title: String
        get() = listOfNotNull(brand, model, year?.toString())
            .filter { it.isNotBlank() }
            .joinToString(" ")
}
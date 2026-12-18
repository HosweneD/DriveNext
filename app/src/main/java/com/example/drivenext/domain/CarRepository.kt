package com.example.drivenext.domain

data class Car(
    val id: Long,
    val brand: String,
    val model: String,
    val pricePerDay: Int,
    val transmission: String,
    val fuel: String,
    val imageUrl: String?,
    val isAvailable: Boolean = true
)

interface CarRepository {
    suspend fun loadCars(): List<Car>
    suspend fun searchCars(query: String): List<Car>
    suspend fun loadCar(id: Long): Car
}
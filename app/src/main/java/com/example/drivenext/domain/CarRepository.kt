package com.example.drivenext.domain

interface CarRepository {
    suspend fun getCars(): List<Car>
    suspend fun searchCars(query: String): List<Car>
    suspend fun getCarById(id: String): Car
    suspend fun addCar(draft: CarDraft, photoBytes: List<ByteArray>): Car
}
package com.example.drivenext.domain

interface FavoritesRepository {
    suspend fun isFavorite(carId: String): Boolean
    suspend fun addFavorite(car: Car)
    suspend fun removeFavorite(carId: String)
    suspend fun getFavorites(): List<Car>
}
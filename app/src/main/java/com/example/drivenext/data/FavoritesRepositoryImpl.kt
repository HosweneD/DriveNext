package com.example.drivenext.data

import android.content.Context
import com.example.drivenext.domain.Car
import com.example.drivenext.domain.FavoritesRepository
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import androidx.core.content.edit

class FavoritesRepositoryImpl(context: Context) : FavoritesRepository {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override suspend fun isFavorite(carId: String): Boolean {
        return getFavoritesInternal().any { it.id == carId }
    }

    override suspend fun addFavorite(car: Car) {
        val current = getFavoritesInternal().toMutableList()
        current.removeAll { it.id == car.id }
        current.add(0, car)
        saveFavorites(current)
    }

    override suspend fun removeFavorite(carId: String) {
        val current = getFavoritesInternal().filterNot { it.id == carId }
        saveFavorites(current)
    }

    override suspend fun getFavorites(): List<Car> = getFavoritesInternal()

    private fun getFavoritesInternal(): List<Car> {
        val raw = prefs.getString(KEY_FAVORITES, null) ?: return emptyList()
        return try {
            Json.parseToJsonElement(raw).jsonArray
                .mapNotNull { it.jsonObject.toCar() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveFavorites(cars: List<Car>) {
        val jsonArray = buildJsonArray {
            cars.forEach { car ->
                add(buildJsonObject {
                    put("id", car.id)
                    put("brand", car.brand)
                    put("model", car.model)
                    put("pricePerDay", car.pricePerDay)
                    put("transmission", car.transmission)
                    put("fuel", car.fuel)
                    put("imageUrl", car.imageUrl)
                    put("year", car.year)
                    put("address", car.address)
                    put("description", car.description)
                })
            }
        }
        prefs.edit { putString(KEY_FAVORITES, jsonArray.toString()) }
    }

    private fun JsonObject.toCar(): Car? {
        val id = this["id"]?.jsonPrimitive?.contentOrNull ?: return null
        return Car(
            id = id,
            brand = this["brand"]?.jsonPrimitive?.contentOrNull ?: "",
            model = this["model"]?.jsonPrimitive?.contentOrNull ?: "",
            pricePerDay = this["pricePerDay"]?.jsonPrimitive?.intOrNull ?: 0,
            transmission = this["transmission"]?.jsonPrimitive?.contentOrNull ?: "",
            fuel = this["fuel"]?.jsonPrimitive?.contentOrNull ?: "",
            imageUrl = this["imageUrl"]?.jsonPrimitive?.contentOrNull,
            year = this["year"]?.jsonPrimitive?.intOrNull,
            address = this["address"]?.jsonPrimitive?.contentOrNull ?: "",
            description = this["description"]?.jsonPrimitive?.contentOrNull ?: ""
        )
    }

    companion object {
        private const val PREFS_NAME = "favorites_prefs"
        private const val KEY_FAVORITES = "favorite_cars_json"
    }
}
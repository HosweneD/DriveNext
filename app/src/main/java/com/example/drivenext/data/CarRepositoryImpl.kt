package com.example.drivenext.data

import com.example.drivenext.domain.Car
import com.example.drivenext.domain.CarRepository
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class CarRepositoryImpl : CarRepository {

    private val client = SupabaseModule.client

    override suspend fun getCars(): List<Car> {
        val response = client.postgrest["cars"].select()
        val arr = Json.parseToJsonElement(response.data).jsonArray
        return arr.mapNotNull { it.jsonObject.toCar() }
    }

    override suspend fun searchCars(query: String): List<Car> {
        val pattern = "%${query.trim()}%"
        val response = client.postgrest["cars"].select {
            filter {
                or {
                    ilike("brand", pattern)
                    ilike("model", pattern)
                }
            }
        }
        val arr = Json.parseToJsonElement(response.data).jsonArray
        return arr.mapNotNull { it.jsonObject.toCar() }
    }

    override suspend fun getCarById(id: String): Car {
        val response = client.postgrest["cars"].select {
            filter { eq("id", id) }
        }
        val row = Json.parseToJsonElement(response.data)
            .jsonArray.firstOrNull()?.jsonObject
            ?: error("Автомобиль не найден")
        return row.toCar() ?: error("Автомобиль не найден")
    }

    private fun JsonObject.toCar(): Car? {
        val id = this["id"]?.jsonPrimitive?.contentOrNull ?: return null
        return Car(
            id = id,
            brand = this["brand"]?.jsonPrimitive?.contentOrNull ?: "",
            model = this["model"]?.jsonPrimitive?.contentOrNull ?: "",
            pricePerDay = this["price_per_day"]?.jsonPrimitive?.intOrNull ?: 0,
            transmission = this["transmission"]?.jsonPrimitive?.contentOrNull ?: "",
            fuel = this["fuel"]?.jsonPrimitive?.contentOrNull ?: "",
            imageUrl = this["image_url"]?.jsonPrimitive?.contentOrNull,
            year = this["year"]?.jsonPrimitive?.intOrNull,
            address = this["address"]?.jsonPrimitive?.contentOrNull ?: "",
            description = this["description"]?.jsonPrimitive?.contentOrNull ?: ""
        )
    }
}
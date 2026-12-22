package com.example.drivenext.data

import com.example.drivenext.domain.Car
import com.example.drivenext.domain.CarDraft
import com.example.drivenext.domain.CarRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.UUID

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

    override suspend fun addCar(draft: CarDraft, photoBytes: List<ByteArray>): Car {
        val user = client.auth.currentUserOrNull() ?: error("Пользователь не авторизован")
        val carId = UUID.randomUUID().toString()

        val urls = mutableListOf<String>()
        photoBytes.forEachIndexed { index, bytes ->
            if (bytes.isNotEmpty()) {
                val path = "${user.id}/$carId/photo_$index.jpg"
                client.storage.from("car_images").upload(path, bytes) { upsert = true }
                urls.add(client.storage.from("car_images").publicUrl(path))
            }
        }

        val price = draft.pricePerDay ?: error("Не указана цена аренды")
        val fuel = draft.fuel.ifBlank { error("Не указан тип топлива") }
        val firstUrl = urls.firstOrNull()

        val payload = buildJsonObject {
            put("id", carId)
            put("owner_id", user.id)
            put("brand", draft.brand)
            put("model", draft.model)
            put("price_per_day", price)
            put("transmission", draft.transmission)
            put("fuel", fuel)
            put("image_urls", buildJsonArray { urls.forEach { add(it) } })
            put("address", draft.address)
            put("description", draft.description)
            if (firstUrl != null) put("image_url", firstUrl)
            draft.year?.let { put("year", it) }
            draft.mileage?.let { put("mileage", it) }
        }

        client.postgrest["cars"].insert(payload)

        return Car(
            id = carId,
            brand = draft.brand,
            model = draft.model,
            pricePerDay = price,
            transmission = draft.transmission,
            fuel = fuel,
            imageUrl = firstUrl,
            year = draft.year,
            address = draft.address,
            description = draft.description
        )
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
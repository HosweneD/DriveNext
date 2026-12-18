package com.example.drivenext.data

import com.example.drivenext.domain.Car
import com.example.drivenext.domain.CarRepository
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.boolean

class CarRepositoryImpl : CarRepository {

    private val client = SupabaseModule.client

    override suspend fun loadCars(): List<Car> {
        // select без filter = "выбрать все строки". order — сортировка,
        // чтобы машины всегда шли в одинаковом порядке.
        val result = client.postgrest["cars"]
            .select { order("created_at", Order.ASCENDING) }
        return parseCars(result.data)
    }

    override suspend fun searchCars(query: String): List<Car> {
        // ilike — поиск без учёта регистра; % по краям = "слово где угодно".
        // or { ... } — условие "ИЛИ": совпало в марке ИЛИ в модели.
        val pattern = "%$query%"
        val result = client.postgrest["cars"]
            .select {
                filter {
                    or {
                        ilike("brand", pattern)
                        ilike("model", pattern)
                    }
                }
                order("created_at", Order.ASCENDING)
            }
        return parseCars(result.data)
    }

    override suspend fun loadCar(id: Long): Car {
        val result = client.postgrest["cars"].select { filter { eq("id", id) } }
        return parseCars(result.data).firstOrNull() ?: error("Автомобиль не найден")
    }

    // Превращает JSON-текст ответа в список машин.
    private fun parseCars(json: String): List<Car> {
        return Json.parseToJsonElement(json).jsonArray.map { element ->
            val o = element.jsonObject
            Car(
                id = o["id"]!!.jsonPrimitive.long,
                brand = o["brand"]?.jsonPrimitive?.contentOrNull ?: "",
                model = o["model"]?.jsonPrimitive?.contentOrNull ?: "",
                pricePerDay = o["price_per_day"]?.jsonPrimitive?.int ?: 0,
                transmission = o["transmission"]?.jsonPrimitive?.contentOrNull ?: "A/T",
                fuel = o["fuel"]?.jsonPrimitive?.contentOrNull ?: "Бензин",
                imageUrl = o["image_url"]?.jsonPrimitive?.contentOrNull,
                isAvailable = o["is_available"]?.jsonPrimitive?.boolean ?: true
            )
        }
    }
}
package com.example.drivenext.data

import com.example.drivenext.domain.Booking
import com.example.drivenext.domain.BookingRepository
import com.example.drivenext.domain.Car
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.time.Instant
import java.util.UUID

class BookingRepositoryImpl : BookingRepository {

    private val client = SupabaseModule.client

    override suspend fun createBooking(
        car: Car,
        startDateIso: String,
        endDateIso: String,
        days: Int,
        totalPrice: Int
    ): Booking {
        val user = client.auth.currentUserOrNull() ?: error("Пользователь не авторизован")
        val bookingId = UUID.randomUUID().toString()
        val createdAt = Instant.now().toString()

        val profileResponse = client.postgrest["profiles"].select {
            filter { eq("id", user.id) }
        }
        val profileRow = Json.parseToJsonElement(profileResponse.data)
            .jsonArray.firstOrNull()?.jsonObject

        val firstName = profileRow?.get("first_name")?.jsonPrimitive?.contentOrNull ?: ""
        val lastName = profileRow?.get("last_name")?.jsonPrimitive?.contentOrNull ?: ""
        val driverName = listOf(firstName, lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        val licenseNumber = profileRow?.get("license_number")?.jsonPrimitive?.contentOrNull ?: ""

        client.postgrest["bookings"].insert(buildJsonObject {
            put("id", bookingId)
            put("user_id", user.id)
            put("car_id", car.id)
            put("brand", car.brand)
            put("model", car.model)
            put("car_image_url", car.imageUrl)
            put("start_date", startDateIso)
            put("end_date", endDateIso)
            put("days", days)
            put("price_per_day", car.pricePerDay)
            put("insurance_per_day", CheckoutConstants.INSURANCE_PER_DAY)
            put("total_price", totalPrice)
            put("deposit", CheckoutConstants.DEPOSIT)
            put("address", car.address)
            put("driver_name", driverName)
            put("license_number", licenseNumber)
            put("status", "active")
            put("created_at", createdAt)
        })

        return Booking(
            id = bookingId,
            userId = user.id,
            carId = car.id,
            brand = car.brand,
            model = car.model,
            startDateIso = startDateIso,
            endDateIso = endDateIso,
            days = days,
            pricePerDay = car.pricePerDay,
            insurancePerDay = CheckoutConstants.INSURANCE_PER_DAY,
            totalPrice = totalPrice,
            deposit = CheckoutConstants.DEPOSIT,
            address = car.address,
            status = "active",
            createdAtIso = createdAt,
            carImageUrl = car.imageUrl,
            driverName = driverName,
            licenseNumber = licenseNumber
        )
    }

    override suspend fun getUserBookings(): List<Booking> {
        val user = client.auth.currentUserOrNull() ?: error("Пользователь не авторизован")
        val response = client.postgrest["bookings"].select {
            filter { eq("user_id", user.id) }
        }
        val arr = Json.parseToJsonElement(response.data).jsonArray
        return arr.mapNotNull { it.jsonObject.toBooking() }
            .sortedByDescending { it.startDateIso }
    }

    override suspend fun getBookingById(id: String): Booking {
        val response = client.postgrest["bookings"].select {
            filter { eq("id", id) }
        }
        val row = Json.parseToJsonElement(response.data)
            .jsonArray.firstOrNull()?.jsonObject
            ?: error("Бронирование не найдено")
        return row.toBooking() ?: error("Бронирование не найдено")
    }

    override suspend fun cancelBooking(id: String) {
        client.postgrest["bookings"].update(
            buildJsonObject { put("status", "cancelled") }
        ) {
            filter { eq("id", id) }
        }
    }

    private fun JsonObject.toBooking(): Booking? {
        val id = this["id"]?.jsonPrimitive?.contentOrNull ?: return null
        return Booking(
            id = id,
            userId = this["user_id"]?.jsonPrimitive?.contentOrNull ?: "",
            carId = this["car_id"]?.jsonPrimitive?.contentOrNull ?: "",
            brand = this["brand"]?.jsonPrimitive?.contentOrNull ?: "",
            model = this["model"]?.jsonPrimitive?.contentOrNull ?: "",
            startDateIso = this["start_date"]?.jsonPrimitive?.contentOrNull ?: "",
            endDateIso = this["end_date"]?.jsonPrimitive?.contentOrNull ?: "",
            days = this["days"]?.jsonPrimitive?.intOrNull ?: 0,
            pricePerDay = this["price_per_day"]?.jsonPrimitive?.intOrNull ?: 0,
            insurancePerDay = this["insurance_per_day"]?.jsonPrimitive?.intOrNull ?: 0,
            totalPrice = this["total_price"]?.jsonPrimitive?.intOrNull ?: 0,
            deposit = this["deposit"]?.jsonPrimitive?.intOrNull ?: 0,
            address = this["address"]?.jsonPrimitive?.contentOrNull ?: "",
            status = this["status"]?.jsonPrimitive?.contentOrNull ?: "active",
            createdAtIso = this["created_at"]?.jsonPrimitive?.contentOrNull,
            carImageUrl = this["car_image_url"]?.jsonPrimitive?.contentOrNull,
            driverName = this["driver_name"]?.jsonPrimitive?.contentOrNull ?: "",
            licenseNumber = this["license_number"]?.jsonPrimitive?.contentOrNull ?: ""
        )
    }
}

object CheckoutConstants {
    const val INSURANCE_PER_DAY = 300
    const val DEPOSIT = 15_000
}
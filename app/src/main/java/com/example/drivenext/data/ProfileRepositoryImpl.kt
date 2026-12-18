package com.example.drivenext.data

import com.example.drivenext.domain.Profile
import com.example.drivenext.domain.ProfileRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.time.Instant
import kotlin.time.ExperimentalTime

class ProfileRepositoryImpl : ProfileRepository {

    private val client = SupabaseModule.client

    @OptIn(ExperimentalTime::class)
    override suspend fun loadProfile(): Profile {
        val user = client.auth.currentUserOrNull() ?: error("Пользователь не авторизован")
        val response = client.postgrest["profiles"]
            .select { filter { eq("id", user.id) } }
        val row = Json.parseToJsonElement(response.data)
            .jsonArray.firstOrNull()?.jsonObject

        val googleEmail = user.identities
            ?.firstOrNull { it.provider == "google" }
            ?.identityData?.get("email")?.jsonPrimitive?.contentOrNull

        return Profile(
            userId = user.id,
            email = user.email ?: "",
            firstName = row?.get("first_name")?.jsonPrimitive?.contentOrNull ?: "",
            lastName = row?.get("last_name")?.jsonPrimitive?.contentOrNull ?: "",
            middleName = row?.get("middle_name")?.jsonPrimitive?.contentOrNull ?: "",
            avatarUrl = row?.get("avatar_url")?.jsonPrimitive?.contentOrNull,
            gender = row?.get("gender")?.jsonPrimitive?.contentOrNull ?: "",
            googleEmail = googleEmail,
            createdAtIso = user.createdAt?.toString()
        )
    }

    override suspend fun updateAvatar(newAvatar: ByteArray): Profile {
        val current = loadProfile()

        val path = "${current.userId}/avatar_${System.currentTimeMillis()}.jpg"
        client.storage.from("avatars").upload(path, newAvatar) { upsert = true }
        val url = client.storage.from("avatars").publicUrl(path)

        client.postgrest["profiles"].upsert(buildJsonObject {
            put("id", current.userId)
            put("avatar_url", url)
            put("updated_at", Instant.now().toString())
        })

        return current.copy(avatarUrl = url)
    }

    override suspend fun changePassword(newPassword: String) {
        client.auth.updateUser { password = newPassword }
    }
}
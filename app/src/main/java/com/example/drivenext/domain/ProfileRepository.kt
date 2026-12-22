package com.example.drivenext.domain

data class Profile(
    val userId: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val middleName: String,
    val avatarUrl: String?,
    val gender: String = "",
    val createdAtIso: String? = null
) {
    val fullName: String
        get() = listOf(firstName, lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "Пользователь" }
}

interface ProfileRepository {
    suspend fun loadProfile(): Profile
    suspend fun updateAvatar(newAvatar: ByteArray): Profile
    suspend fun changePassword(newPassword: String)
}
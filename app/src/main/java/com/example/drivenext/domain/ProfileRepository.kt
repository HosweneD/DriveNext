package com.example.drivenext.domain

// data class — "коробка с данными". Добавились пол, почта Google и дата
// регистрации: их показывает макет профиля.
// Значения по умолчанию (= "") позволяют не передавать все поля сразу.
data class Profile(
    val userId: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val middleName: String,
    val avatarUrl: String?,
    val gender: String = "",
    val googleEmail: String? = null,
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
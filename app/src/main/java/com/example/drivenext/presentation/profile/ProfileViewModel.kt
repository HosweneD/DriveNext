package com.example.drivenext.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.ProfileRepositoryImpl
import com.example.drivenext.data.SupabaseModule
import com.example.drivenext.domain.Profile
import com.example.drivenext.domain.ProfileRepository
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val repository: ProfileRepository = ProfileRepositoryImpl()

    private val _state = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val state = _state.asStateFlow()

    private var currentProfile: Profile? = null

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = ProfileState.Loading
            try {
                val profile = repository.loadProfile()
                currentProfile = profile
                _state.value = ProfileState.Loaded(profile)
            } catch (e: Exception) {
                _state.value = ProfileState.Error(e.message ?: "Не удалось загрузить профиль")
            }
        }
    }

    fun uploadAvatar(bytes: ByteArray) {
        viewModelScope.launch {
            _state.value = ProfileState.SavingAvatar
            try {
                val updated = repository.updateAvatar(bytes)
                currentProfile = updated
                _state.value = ProfileState.AvatarSaved(updated)
            } catch (e: Exception) {
                _state.value = ProfileState.Error(e.message ?: "Не удалось загрузить аватар")
            }
        }
    }

    fun changePassword(newPassword: String) {
        viewModelScope.launch {
            try {
                repository.changePassword(newPassword)
                val profile = currentProfile
                _state.value = if (profile != null) {
                    ProfileState.PasswordChanged(profile)
                } else {
                    ProfileState.PasswordChanged(repository.loadProfile())
                }
            } catch (e: Exception) {
                _state.value = ProfileState.Error(e.message ?: "Не удалось сменить пароль")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                SupabaseModule.client.auth.signOut()
                _state.value = ProfileState.LoggedOut
            } catch (e: Exception) {
                _state.value = ProfileState.Error(e.message ?: "Не удалось выйти из аккаунта")
            }
        }
    }
}

sealed interface ProfileState {
    data object Loading : ProfileState
    data class Loaded(val profile: Profile) : ProfileState
    data object SavingAvatar : ProfileState
    data class AvatarSaved(val profile: Profile) : ProfileState
    data class PasswordChanged(val profile: Profile) : ProfileState
    data object LoggedOut : ProfileState
    data class Error(val message: String) : ProfileState
}
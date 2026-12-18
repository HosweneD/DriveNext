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

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = ProfileState.Loading
            try {
                _state.value = ProfileState.Loaded(repository.loadProfile())
            } catch (e: Exception) {
                _state.value = ProfileState.Error(e.message ?: "Не удалось загрузить профиль")
            }
        }
    }

    // Загрузка аватара запускается сразу после выбора фото — кнопки
    // "Сохранить" в макете нет, значит сохраняем автоматически.
    fun uploadAvatar(bytes: ByteArray) {
        viewModelScope.launch {
            _state.value = ProfileState.SavingAvatar
            try {
                _state.value = ProfileState.AvatarSaved(repository.updateAvatar(bytes))
            } catch (e: Exception) {
                _state.value = ProfileState.Error(e.message ?: "Не удалось загрузить аватар")
            }
        }
    }

    fun changePassword(newPassword: String) {
        viewModelScope.launch {
            try {
                repository.changePassword(newPassword)
                _state.value = ProfileState.PasswordChanged
            } catch (e: Exception) {
                _state.value = ProfileState.Error(e.message ?: "Не удалось сменить пароль")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                // signOut() удаляет сессию с устройства и отзывает токен.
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
    data object PasswordChanged : ProfileState
    data object LoggedOut : ProfileState
    data class Error(val message: String) : ProfileState
}
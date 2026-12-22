package com.example.drivenext.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.ProfileRepositoryImpl
import com.example.drivenext.domain.Profile
import com.example.drivenext.domain.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {

    private val repository: ProfileRepository = ProfileRepositoryImpl()

    private val _state = MutableStateFlow<SettingsState>(SettingsState.Loading)
    val state = _state.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            if (_state.value !is SettingsState.Loaded) {
                _state.value = SettingsState.Loading
            }
            try {
                _state.value = SettingsState.Loaded(repository.loadProfile())
            } catch (e: Exception) {
                _state.value = SettingsState.Error(e.message ?: "Не удалось загрузить профиль")
            }
        }
    }
}

sealed interface SettingsState {
    data object Loading : SettingsState
    data class Loaded(val profile: Profile) : SettingsState
    data class Error(val message: String) : SettingsState
}
package com.example.drivenext.presentation.no_connection

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.NetworkChecker
import com.example.drivenext.data.OnboardingRepositoryImpl
import com.example.drivenext.domain.OnboardingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NoConnectionViewModel(
    private val networkChecker: NetworkChecker,
    private val onboardingRepository: OnboardingRepository,
    private val returnToCaller: Boolean = false
) : ViewModel() {

    enum class Navigation { Onboarding, Main, Back, Error }

    private val _navigation = MutableStateFlow<Navigation?>(null)
    val navigation = _navigation.asStateFlow()

    fun retry() {
        viewModelScope.launch {
            _navigation.value = if (networkChecker.isNetworkAvailable()) {
                when {
                    returnToCaller -> Navigation.Back
                    onboardingRepository.isOnboardingCompleted() -> Navigation.Main
                    else -> Navigation.Onboarding
                }
            } else {
                Navigation.Error
            }
        }
    }

    fun clearNavigation() {
        _navigation.value = null
    }
}

class NoConnectionViewModelFactory(
    private val context: Context,
    private val returnToCaller: Boolean = false
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NoConnectionViewModel(
            NetworkChecker(context),
            OnboardingRepositoryImpl(context),
            returnToCaller
        ) as T
    }
}
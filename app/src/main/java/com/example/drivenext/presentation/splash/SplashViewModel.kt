package com.example.drivenext.presentation.splash

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.drivenext.data.NetworkChecker
import com.example.drivenext.data.OnboardingRepositoryImpl
import com.example.drivenext.domain.OnboardingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

sealed interface SplashState {
    data object Loading : SplashState
    data object NoConnection : SplashState
    data object Onboarding : SplashState
    data object Main : SplashState
}

class SplashViewModel(
    private val networkChecker: NetworkChecker,
    private val onboardingRepository: OnboardingRepository
) : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Loading)
    val state = _state.asStateFlow()

    fun init() {
        viewModelScope.launch {
            delay(2.seconds) // Задержка 2 секунды для отображения сплэша
            _state.value = when {
                !networkChecker.isNetworkAvailable() -> SplashState.NoConnection
                onboardingRepository.isOnboardingCompleted() -> SplashState.Main
                else -> SplashState.Onboarding
            }
        }
    }
}

class SplashViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SplashViewModel(
            NetworkChecker(context),
            OnboardingRepositoryImpl(context)
        ) as T
    }
}
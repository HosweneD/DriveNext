package com.example.drivenext.presentation.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.drivenext.data.OnboardingRepositoryImpl
import com.example.drivenext.domain.OnboardingRepository

class OnboardingViewModel(
    private val repository: OnboardingRepository
) : ViewModel() {

    fun completeOnboarding() {
        repository.setOnboardingCompleted()
    }
}

class OnboardingViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OnboardingViewModel(OnboardingRepositoryImpl(context)) as T
    }
}
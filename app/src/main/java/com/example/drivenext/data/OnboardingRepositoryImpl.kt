package com.example.drivenext.data

import android.content.Context
import com.example.drivenext.domain.OnboardingRepository
import androidx.core.content.edit

class OnboardingRepositoryImpl(context: Context) : OnboardingRepository {
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    override fun isOnboardingCompleted(): Boolean =
        prefs.getBoolean("onboarding_completed", false)

    override fun setOnboardingCompleted() {
        prefs.edit { putBoolean("onboarding_completed", true) }
    }
}
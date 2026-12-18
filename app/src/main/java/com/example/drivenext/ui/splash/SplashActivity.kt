package com.example.drivenext.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.example.drivenext.R
import com.example.drivenext.presentation.splash.SplashState
import com.example.drivenext.presentation.splash.SplashViewModel
import com.example.drivenext.presentation.splash.SplashViewModelFactory
import com.example.drivenext.ui.main.MainActivity
import com.example.drivenext.ui.no_connection.NoConnectionActivity
import com.example.drivenext.ui.onboarding.OnboardingActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private val viewModel: SplashViewModel by viewModels {
        SplashViewModelFactory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        viewModel.init()

        lifecycleScope.launch {
            val state = viewModel.state.first { it != SplashState.Loading }
            val intent = when (state) {
                SplashState.NoConnection -> Intent(this@SplashActivity, NoConnectionActivity::class.java)
                SplashState.Onboarding -> Intent(this@SplashActivity, OnboardingActivity::class.java)
                SplashState.Main -> Intent(this@SplashActivity, MainActivity::class.java)
                else -> return@launch
            }
            startActivity(intent)
            finish()
        }
    }
}
package com.example.drivenext.ui.no_connection

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.drivenext.R
import com.example.drivenext.presentation.no_connection.NoConnectionViewModel
import com.example.drivenext.presentation.no_connection.NoConnectionViewModelFactory
import com.example.drivenext.ui.main.MainActivity
import com.example.drivenext.ui.onboarding.OnboardingActivity
import kotlinx.coroutines.launch

class NoConnectionActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_RETURN_TO_CALLER = "return_to_caller"
    }

    private val viewModel: NoConnectionViewModel by viewModels {
        NoConnectionViewModelFactory(
            applicationContext,
            intent.getBooleanExtra(EXTRA_RETURN_TO_CALLER, false)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_no_connection)

        findViewById<android.view.View>(R.id.btnRetry).setOnClickListener {
            viewModel.retry()
        }

        lifecycleScope.launch {
            viewModel.navigation.collect { nav ->
                when (nav) {
                    NoConnectionViewModel.Navigation.Onboarding -> {
                        startActivity(Intent(this@NoConnectionActivity, OnboardingActivity::class.java))
                        finish()
                    }
                    NoConnectionViewModel.Navigation.Main -> {
                        startActivity(Intent(this@NoConnectionActivity, MainActivity::class.java))
                        finish()
                    }
                    NoConnectionViewModel.Navigation.Back -> finish()
                    NoConnectionViewModel.Navigation.Error -> {
                        AlertDialog.Builder(this@NoConnectionActivity)
                            .setTitle(R.string.no_connection_title)
                            .setMessage(R.string.no_connection_subtitle)
                            .setPositiveButton(android.R.string.ok, null)
                            .show()
                        viewModel.clearNavigation()
                    }
                    null -> Unit
                }
            }
        }
    }
}
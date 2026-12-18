package com.example.drivenext.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.drivenext.R
import com.example.drivenext.data.NetworkChecker
import com.example.drivenext.presentation.login.LoginState
import com.example.drivenext.presentation.login.LoginViewModel
import com.example.drivenext.ui.main.MainActivity
import com.example.drivenext.ui.no_connection.NoConnectionActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val tilEmail = findViewById<TextInputLayout>(R.id.tilEmail)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        fun validateFields() {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            var isEmailValid = false

            if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = getString(R.string.error_email_invalid)
            } else {
                tilEmail.error = null
                isEmailValid = email.isNotEmpty()
            }

            var isPasswordValid = false
            if (password.isNotEmpty() && password.length < 6) {
                tilPassword.error = getString(R.string.error_password_short)
            } else {
                tilPassword.error = null
                isPasswordValid = password.isNotEmpty()
            }

            btnLogin.isEnabled = isEmailValid && isPasswordValid
        }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateFields()
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        etEmail.addTextChangedListener(textWatcher)
        etPassword.addTextChangedListener(textWatcher)

        validateFields()

        btnLogin.setOnClickListener {
            if (!NetworkChecker(this).isNetworkAvailable()) {
                startActivity(
                    Intent(this, NoConnectionActivity::class.java)
                        .putExtra(NoConnectionActivity.EXTRA_RETURN_TO_CALLER, true)
                )
                return@setOnClickListener
            }

            viewModel.login(etEmail.text.toString().trim(), etPassword.text.toString())
        }

        findViewById<TextView>(R.id.tvGoToRegister).setOnClickListener {
            startActivity(Intent(this, RegistrationStep1Activity::class.java))
        }

        lifecycleScope.launch {
            viewModel.loginState.collect { state ->
                when (state) {
                    is LoginState.Success -> {
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))

                        finishAffinity()
                    }

                    is LoginState.Loading -> {
                        btnLogin.isEnabled = false
                        btnLogin.text = getString(R.string.loading)
                    }

                    is LoginState.Error -> {
                        btnLogin.isEnabled = true
                        btnLogin.text = getString(R.string.btn_login)

                        AlertDialog.Builder(this@LoginActivity)
                            .setTitle(getString(R.string.error_title))
                            .setMessage(state.message)
                            .setPositiveButton(android.R.string.ok, null)
                            .show()
                    }

                    else -> Unit
                }
            }
        }
    }
}
package com.example.drivenext.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class RegistrationStep1Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration_step1)

        val tilEmail = findViewById<TextInputLayout>(R.id.tilEmail)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)

        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)

        val tilConfirmPassword = findViewById<TextInputLayout>(R.id.tilConfirmPassword)
        val etConfirmPassword = findViewById<TextInputEditText>(R.id.etConfirmPassword)

        val cbTerms = findViewById<CheckBox>(R.id.cbTerms)
        val btnNext = findViewById<Button>(R.id.btnNext)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        fun updateButtonState() {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()
            val isPasswordValid = password.length >= 6
            val isPasswordsMatch = password == confirmPassword && password.isNotEmpty()

            btnNext.isEnabled = isEmailValid && isPasswordValid && isPasswordsMatch && cbTerms.isChecked
        }

        etEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val email = s.toString().trim()
                if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    tilEmail.error = "Введите корректный адрес электронной почты"
                } else {
                    tilEmail.error = null
                }
                updateButtonState()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val password = s.toString()
                if (password.isNotEmpty() && password.length < 6) {
                    tilPassword.error = "Пароль должен содержать минимум 6 символов"
                } else {
                    tilPassword.error = null
                }

                val confirm = etConfirmPassword.text.toString()
                if (confirm.isNotEmpty()) {
                    if (confirm != password) {
                        tilConfirmPassword.error = "Пароли не совпадают"
                    } else {
                        tilConfirmPassword.error = null
                    }
                }
                updateButtonState()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        etConfirmPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val confirm = s.toString()
                val password = etPassword.text.toString()
                // Показываем ошибку, если поле заполнено, но пароли не совпадают
                if (confirm.isNotEmpty() && confirm != password) {
                    tilConfirmPassword.error = "Пароли не совпадают"
                } else {
                    tilConfirmPassword.error = null
                }
                updateButtonState()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        cbTerms.setOnCheckedChangeListener { _, _ ->
            updateButtonState()
        }

        btnNext.setOnClickListener {
            val intent = Intent(this, RegistrationStep2Activity::class.java).apply {
                putExtra("EXTRA_EMAIL", etEmail.text.toString().trim())
                putExtra("EXTRA_PASSWORD", etPassword.text.toString())
            }
            startActivity(intent)
        }
    }
}
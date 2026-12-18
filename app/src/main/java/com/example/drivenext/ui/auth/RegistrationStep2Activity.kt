package com.example.drivenext.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.R
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.*

class RegistrationStep2Activity : AppCompatActivity() {

    private var selectedDateMillis: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration_step2)

        val tilLastName = findViewById<TextInputLayout>(R.id.tilLastName)
        val etLastName = findViewById<TextInputEditText>(R.id.etLastName)

        val tilFirstName = findViewById<TextInputLayout>(R.id.tilFirstName)
        val etFirstName = findViewById<TextInputEditText>(R.id.etFirstName)

        val etMiddleName = findViewById<TextInputEditText>(R.id.etMiddleName)

        val tilBirthDate = findViewById<TextInputLayout>(R.id.tilBirthDate)
        val etBirthDate = findViewById<TextInputEditText>(R.id.etBirthDate)

        val rgGender = findViewById<RadioGroup>(R.id.rgGender)
        val btnNext = findViewById<Button>(R.id.btnNext)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Выберите дату рождения")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            selectedDateMillis = selection
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            formatter.timeZone = TimeZone.getTimeZone("UTC")
            etBirthDate.setText(formatter.format(Date(selection)))
            tilBirthDate.error = null // Убираем ошибку, так как дата выбрана
            updateButtonState(tilLastName, tilFirstName, tilBirthDate, rgGender, btnNext)
        }

        etBirthDate.setOnClickListener {
            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty()) {
                    tilLastName.error = null
                    tilFirstName.error = null
                }
                updateButtonState(tilLastName, tilFirstName, tilBirthDate, rgGender, btnNext)
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        etLastName.addTextChangedListener(textWatcher)
        etFirstName.addTextChangedListener(textWatcher)

        val focusChangeListener = View.OnFocusChangeListener { view, hasFocus ->
            if (!hasFocus) {
                if (view == etLastName && etLastName.text.isNullOrEmpty()) {
                    tilLastName.error = "Введите фамилию"
                } else if (view == etFirstName && etFirstName.text.isNullOrEmpty()) {
                    tilFirstName.error = "Введите имя"
                }
            }
        }
        etLastName.onFocusChangeListener = focusChangeListener
        etFirstName.onFocusChangeListener = focusChangeListener

        rgGender.setOnCheckedChangeListener { _, _ ->
            updateButtonState(tilLastName, tilFirstName, tilBirthDate, rgGender, btnNext)
        }

        btnNext.setOnClickListener {
            val intent = Intent(this, RegistrationStep3Activity::class.java).apply {
                putExtras(intent.extras ?: Bundle())
                putExtra("LAST_NAME", etLastName.text.toString())
                putExtra("FIRST_NAME", etFirstName.text.toString())
                putExtra("MIDDLE_NAME", etMiddleName.text.toString())
                putExtra("BIRTH_DATE", etBirthDate.text.toString())
                putExtra("GENDER", if (rgGender.checkedRadioButtonId == R.id.rbMale) "Мужской" else "Женский")
            }
            startActivity(intent)
        }
    }

    private fun updateButtonState(
        tilLastName: TextInputLayout,
        tilFirstName: TextInputLayout,
        tilBirthDate: TextInputLayout,
        rgGender: RadioGroup,
        btnNext: Button
    ) {
        val isLastNameFilled = !tilLastName.editText?.text.isNullOrEmpty()
        val isFirstNameFilled = !tilFirstName.editText?.text.isNullOrEmpty()
        val isDateSelected = selectedDateMillis != null
        val isGenderSelected = rgGender.checkedRadioButtonId != -1

        btnNext.isEnabled = isLastNameFilled && isFirstNameFilled && isDateSelected && isGenderSelected
    }
}
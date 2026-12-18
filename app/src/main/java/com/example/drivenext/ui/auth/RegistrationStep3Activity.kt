package com.example.drivenext.ui.auth

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.drivenext.R
import com.example.drivenext.data.NetworkChecker
import com.example.drivenext.data.SupabaseModule
import com.example.drivenext.ui.no_connection.NoConnectionActivity
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class RegistrationStep3Activity : AppCompatActivity() {

    private var licenseUri: Uri? = null
    private var passportUri: Uri? = null
    private var profilePhotoUri: Uri? = null

    private var selectedIssueDateMillis: Long? = null

    private var pendingSlot: PhotoSlot? = null
    private var pendingCameraUri: Uri? = null

    private enum class PhotoSlot { PROFILE, LICENSE, PASSPORT }

    private lateinit var etLicenseNumber: TextInputEditText
    private lateinit var etIssueDate: TextInputEditText
    private lateinit var tilLicense: TextInputLayout
    private lateinit var tilIssueDate: TextInputLayout
    private lateinit var btnNext: Button
    private lateinit var ivProfilePhoto: ImageView
    private lateinit var tvUploadLicense: TextView
    private lateinit var tvUploadPassport: TextView

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) pendingSlot?.let { applyPhoto(it, uri) }
    }

    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingCameraUri
        val slot = pendingSlot
        if (success && uri != null && slot != null) applyPhoto(slot, uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration_step3)

        etLicenseNumber = findViewById(R.id.etLicenseNumber)
        etIssueDate = findViewById(R.id.etIssueDate)
        tilLicense = findViewById(R.id.tilLicenseNumber)
        tilIssueDate = findViewById(R.id.tilIssueDate)
        btnNext = findViewById(R.id.btnNext)
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto)
        tvUploadLicense = findViewById(R.id.tvUploadLicenseLabel)
        tvUploadPassport = findViewById(R.id.tvUploadPassportLabel)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        ivProfilePhoto.setOnClickListener { showPhotoChooser(PhotoSlot.PROFILE) }
        findViewById<LinearLayout>(R.id.btnUploadLicense).setOnClickListener { showPhotoChooser(PhotoSlot.LICENSE) }
        findViewById<LinearLayout>(R.id.btnUploadPassport).setOnClickListener { showPhotoChooser(PhotoSlot.PASSPORT) }

        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Дата выдачи ВУ")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()
        datePicker.addOnPositiveButtonClickListener { selection ->
            selectedIssueDateMillis = selection
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            formatter.timeZone = TimeZone.getTimeZone("UTC")
            etIssueDate.setText(formatter.format(Date(selection)))
            tilIssueDate.error = null
            checkFields()
        }
        etIssueDate.setOnClickListener { datePicker.show(supportFragmentManager, "DATE_PICKER") }

        etLicenseNumber.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { checkFields() }
            override fun afterTextChanged(s: Editable?) {}
        })

        checkFields()

        btnNext.setOnClickListener {
            if (!validateAndShowErrors()) return@setOnClickListener

            if (!NetworkChecker(this).isNetworkAvailable()) {
                startActivity(
                    Intent(this, NoConnectionActivity::class.java)
                        .putExtra(NoConnectionActivity.EXTRA_RETURN_TO_CALLER, true)
                )
                return@setOnClickListener
            }

            val email = intent.getStringExtra("EXTRA_EMAIL") ?: ""
            val password = intent.getStringExtra("EXTRA_PASSWORD") ?: ""

            btnNext.isEnabled = false
            btnNext.text = getString(R.string.loading)

            lifecycleScope.launch {
                try {
                    SupabaseModule.client.auth.signUpWith(Email) {
                        this.email = email
                        this.password = password
                        data = buildJsonObject {
                            put("first_name", intent.getStringExtra("FIRST_NAME") ?: "")
                            put("last_name", intent.getStringExtra("LAST_NAME") ?: "")
                            put("middle_name", intent.getStringExtra("MIDDLE_NAME") ?: "")
                            put("birth_date", intent.getStringExtra("BIRTH_DATE"))
                            put("gender", intent.getStringExtra("GENDER"))
                            put("license_number", etLicenseNumber.text.toString().trim())
                            put("license_issue_date", etIssueDate.text.toString().trim())
                        }
                    }

                    startActivity(Intent(this@RegistrationStep3Activity, SuccessRegistrationActivity::class.java))
                    finishAffinity()
                } catch (e: Exception) {
                    val message = e.message ?: ""
                    val text = if (message.contains("already", true) || message.contains("registered", true)) {
                        getString(R.string.error_user_exists)
                    } else {
                        getString(R.string.error_registration, message)
                    }
                    Toast.makeText(this@RegistrationStep3Activity, text, Toast.LENGTH_LONG).show()
                    btnNext.isEnabled = true
                    btnNext.text = getString(R.string.next)
                }
            }
        }
    }

    private fun showPhotoChooser(slot: PhotoSlot) {
        pendingSlot = slot
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.photo_source_title))
            .setItems(arrayOf(getString(R.string.photo_source_gallery), getString(R.string.photo_source_camera))) { _, which ->
                if (which == 0) {
                    pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                } else {
                    val uri = createCameraUri()
                    pendingCameraUri = uri
                    takePhoto.launch(uri)
                }
            }
            .show()
    }

    private fun createCameraUri(): Uri {
        val dir = File(cacheDir, "images")
        dir.mkdirs()
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
    }

    private fun applyPhoto(slot: PhotoSlot, uri: Uri) {
        when (slot) {
            PhotoSlot.PROFILE -> {
                profilePhotoUri = uri
                ivProfilePhoto.setImageURI(uri)
            }
            PhotoSlot.LICENSE -> {
                licenseUri = uri
                Toast.makeText(this, "Фото ВУ загружено", Toast.LENGTH_SHORT).show()
            }
            PhotoSlot.PASSPORT -> {
                passportUri = uri
                Toast.makeText(this, "Фото паспорта загружено", Toast.LENGTH_SHORT).show()
            }
        }
        checkFields()
    }

    private fun validateAndShowErrors(): Boolean {
        val number = etLicenseNumber.text.toString().trim()
        val dateText = etIssueDate.text.toString().trim()

        if (number.isEmpty() || dateText.isEmpty()) {
            Toast.makeText(this, R.string.error_fields_empty, Toast.LENGTH_SHORT).show()
            return false
        }
        if (number.length != 10 || !number.all { it.isDigit() }) {
            tilLicense.error = getString(R.string.error_license_number)
            Toast.makeText(this, R.string.error_fields_empty, Toast.LENGTH_SHORT).show()
            return false
        }
        if (!isIssueDateValid(dateText)) {
            tilIssueDate.error = getString(R.string.error_issue_date)
            Toast.makeText(this, R.string.error_issue_date, Toast.LENGTH_SHORT).show()
            return false
        }
        if (licenseUri == null || passportUri == null) {
            Toast.makeText(this, R.string.error_photos_missing, Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun isIssueDateValid(text: String): Boolean {
        return try {
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            formatter.isLenient = false
            val date = formatter.parse(text) ?: return false
            val now = Date()
            val min = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse("01/01/1900")!!
            !date.after(now) && !date.before(min)
        } catch (_: Exception) {
            false
        }
    }

    private fun checkFields() {
        val number = etLicenseNumber.text.toString().trim()
        val isNumberValid = number.length == 10 && number.all { it.isDigit() }
        val isDateValid = selectedIssueDateMillis != null && isIssueDateValid(etIssueDate.text.toString().trim())
        val isLicenseUploaded = licenseUri != null
        val isPassportUploaded = passportUri != null

        tilLicense.error = if (number.isNotEmpty() && !isNumberValid) getString(R.string.error_license_number) else null
        tilIssueDate.error = if (etIssueDate.text.toString().isNotEmpty() && !isDateValid) getString(R.string.error_issue_date) else null

        tvUploadLicense.setTextColor(ContextCompat.getColor(this, if (isLicenseUploaded) R.color.black else R.color.gray))
        tvUploadPassport.setTextColor(ContextCompat.getColor(this, if (isPassportUploaded) R.color.black else R.color.gray))

        btnNext.isEnabled = isNumberValid && isDateValid && isLicenseUploaded && isPassportUploaded
    }
}
package com.example.drivenext.ui.profile

import android.content.Intent
import android.graphics.Outline
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import coil.load
import com.example.drivenext.R
import com.example.drivenext.domain.Profile
import com.example.drivenext.presentation.profile.ProfileState
import com.example.drivenext.presentation.profile.ProfileViewModel
import com.example.drivenext.ui.auth.LoginActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId

class ProfileFragment : Fragment() {

    private val viewModel: ProfileViewModel by lazy {
        ViewModelProvider(this)[ProfileViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val avatarContainer = view.findViewById<View>(R.id.avatarContainer)
        // Обрезаем фото в круг системными средствами (без Coil-трансформаций).
        view.findViewById<ImageView>(R.id.ivAvatar).clipToCircle()

        // --- 1. Аватар: нажатие открывает галерею, выбор сразу загружает фото ---
        // GetContent() — готовый контракт "выбрать файл"; лямбда получает Uri или null.
        val pickAvatar = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                viewLifecycleOwner.lifecycleScope.launch {
                    // Читаем байты файла в фоновом потоке (Dispatchers.IO).
                    val bytes = withContext(Dispatchers.IO) {
                        requireContext().contentResolver.openInputStream(uri)?.readBytes()
                    }
                    if (bytes != null) {
                        // Мгновенное превью выбранного фото, пока идёт загрузка.
                        view.findViewById<ImageView>(R.id.ivAvatarPlaceholder).visibility = View.GONE
                        view.findViewById<ImageView>(R.id.ivAvatar).load(uri) { crossfade(true) }
                        viewModel.uploadAvatar(bytes)
                    }
                }
            }
        }
        avatarContainer.setOnClickListener { pickAvatar.launch("image/*") }

        // --- 2. Смена пароля и выход ---
        view.findViewById<LinearLayout>(R.id.rowPassword).setOnClickListener {
            showChangePasswordDialog()
        }
        view.findViewById<LinearLayout>(R.id.rowLogout).setOnClickListener {
            viewModel.logout()
        }

        // --- 3. Реакция на состояния ViewModel ---
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is ProfileState.Loaded -> {
                        avatarContainer.isEnabled = true
                        render(view, state.profile)
                    }
                    is ProfileState.AvatarSaved -> {
                        avatarContainer.isEnabled = true
                        render(view, state.profile)
                        Toast.makeText(requireContext(), R.string.avatar_updated, Toast.LENGTH_SHORT).show()
                    }
                    ProfileState.SavingAvatar -> avatarContainer.isEnabled = false
                    ProfileState.PasswordChanged ->
                        Toast.makeText(requireContext(), R.string.password_changed, Toast.LENGTH_SHORT).show()
                    ProfileState.LoggedOut -> {
                        // FLAG_ACTIVITY_NEW_TASK | CLEAR_TASK — полностью очищаем
                        // стек: кнопка "Назад" на экране входа не вернёт в приложение.
                        val intent = Intent(requireContext(), LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        requireActivity().finish()
                    }
                    is ProfileState.Error -> {
                        avatarContainer.isEnabled = true
                        AlertDialog.Builder(requireContext())
                            .setTitle(getString(R.string.error_title))
                            .setMessage(state.message)
                            .setPositiveButton("ОК", null)
                            .show()
                    }
                    ProfileState.Loading -> avatarContainer.isEnabled = false
                }
            }
        }
    }

    // Заполняет все тексты и аватар данными профиля.
    private fun render(view: View, profile: Profile) {
        view.findViewById<TextView>(R.id.tvName).text = profile.fullName
        view.findViewById<TextView>(R.id.tvEmail).text = profile.email
        view.findViewById<TextView>(R.id.tvGender).text =
            profile.gender.ifBlank { getString(R.string.gender_unknown) }
        view.findViewById<TextView>(R.id.tvGoogle).text =
            profile.googleEmail ?: getString(R.string.google_not_linked)

        val joined = view.findViewById<TextView>(R.id.tvJoined)
        val joinedText = formatJoinedDate(profile.createdAtIso)
        if (joinedText != null) {
            joined.visibility = View.VISIBLE
            joined.text = joinedText
        } else {
            joined.visibility = View.GONE
        }

        val ivAvatar = view.findViewById<ImageView>(R.id.ivAvatar)
        val ivPlaceholder = view.findViewById<ImageView>(R.id.ivAvatarPlaceholder)
        val url = profile.avatarUrl
        if (url != null) {
            ivPlaceholder.visibility = View.GONE
            ivAvatar.load(url) { crossfade(true) }
        } else {
            ivAvatar.setImageDrawable(null)
            ivPlaceholder.visibility = View.VISIBLE
        }
    }

    // "2024-07-15T10:15:30Z" -> "Присоединился в июле 2024".
    private fun formatJoinedDate(iso: String?): String? {
        if (iso == null) return null
        return try {
            val date = Instant.parse(iso).atZone(ZoneId.systemDefault())
            val months = resources.getStringArray(R.array.months_prepositional)
            getString(R.string.joined_format, months[date.monthValue - 1], date.year)
        } catch (_: Exception) {
            null // непонятный формат даты — просто не показываем строку
        }
    }

    // Окно смены пароля: два поля + проверка "минимум 6 символов и совпадают".
    private fun showChangePasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_change_password, null)
        val tilNew = dialogView.findViewById<TextInputLayout>(R.id.tilNewPassword)
        val etNew = dialogView.findViewById<TextInputEditText>(R.id.etNewPassword)
        val tilConfirm = dialogView.findViewById<TextInputLayout>(R.id.tilConfirmPassword)
        val etConfirm = dialogView.findViewById<TextInputEditText>(R.id.etConfirmPassword)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.change_password_title))
            .setView(dialogView)
            // Передаём null: свой обработчик поставим ниже, чтобы окно
            // НЕ закрывалось автоматически при ошибке ввода.
            .setPositiveButton(getString(R.string.change_password_confirm), null)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val password = etNew.text.toString()
                val confirm = etConfirm.text.toString()
                var isValid = true

                if (password.length < 6) {
                    tilNew.error = getString(R.string.error_password_short)
                    isValid = false
                } else tilNew.error = null

                if (confirm != password) {
                    tilConfirm.error = getString(R.string.error_passwords_mismatch)
                    isValid = false
                } else tilConfirm.error = null

                if (isValid) {
                    viewModel.changePassword(password)
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    // Круглая обрезка картинки средствами Android: outline описывает овал,
    // clipToOutline заставляет view рисовать содержимое только внутри него.
    private fun ImageView.clipToCircle() {
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(0, 0, view.width, view.height)
            }
        }
        clipToOutline = true
    }
}
package com.example.drivenext.ui.settings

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
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import coil.load
import com.example.drivenext.R
import com.example.drivenext.presentation.settings.SettingsState
import com.example.drivenext.presentation.settings.SettingsViewModel
import com.example.drivenext.ui.bookings.BookingsFragment
import com.example.drivenext.ui.main.MainActivity
import com.example.drivenext.ui.profile.ProfileFragment
import kotlinx.coroutines.launch
import com.example.drivenext.ui.lessor.BecomeLessorFragment

class SettingsFragment : Fragment() {

    private val viewModel: SettingsViewModel by lazy {
        ViewModelProvider(this)[SettingsViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_settings, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivAvatar = view.findViewById<ImageView>(R.id.ivAvatar)
        val ivAvatarPlaceholder = view.findViewById<ImageView>(R.id.ivAvatarPlaceholder)
        val tvName = view.findViewById<TextView>(R.id.tvName)
        val tvEmail = view.findViewById<TextView>(R.id.tvEmail)

        ivAvatar.clipToCircle()

        // Профиль
        view.findViewById<LinearLayout>(R.id.rowProfile).setOnClickListener {
            openSubScreen(ProfileFragment())
        }

        // Мои бронирования (из настроек)
        view.findViewById<LinearLayout>(R.id.rowBookings).setOnClickListener {
            openSubScreen(BookingsFragment.newInstance(showBack = true))
        }

        // Подключить свой автомобиль -> экран "Стать арендодателем"
        view.findViewById<LinearLayout>(R.id.rowConnectCar).setOnClickListener {
            openSubScreen(BecomeLessorFragment())
        }


        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is SettingsState.Loaded -> {
                        tvName.text = state.profile.fullName
                        tvEmail.text = state.profile.email

                        val url = state.profile.avatarUrl
                        if (!url.isNullOrBlank()) {
                            ivAvatarPlaceholder.visibility = View.GONE
                            ivAvatar.load(url) { crossfade(true) }
                        } else {
                            ivAvatar.setImageDrawable(null)
                            ivAvatarPlaceholder.visibility = View.VISIBLE
                        }
                    }
                    is SettingsState.Error ->
                        Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                    SettingsState.Loading -> Unit
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadProfile()
    }

    private fun openSubScreen(fragment: Fragment) {
        val activity = requireActivity()
        if (activity is MainActivity) {
            activity.openSubScreen(fragment)
        } else {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }
    }

    private fun ImageView.clipToCircle() {
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(0, 0, view.width, view.height)
            }
        }
        clipToOutline = true
    }
}
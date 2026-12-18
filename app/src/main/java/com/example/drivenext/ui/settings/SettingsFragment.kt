package com.example.drivenext.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.example.drivenext.R
import com.example.drivenext.presentation.settings.SettingsState
import com.example.drivenext.presentation.settings.SettingsViewModel
import com.example.drivenext.ui.profile.ProfileFragment
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private val viewModel: SettingsViewModel by lazy {
        ViewModelProvider(this)[SettingsViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivAvatar = view.findViewById<ImageView>(R.id.ivAvatar)
        val ivAvatarPlaceholder = view.findViewById<ImageView>(R.id.ivAvatarPlaceholder)
        val tvName = view.findViewById<TextView>(R.id.tvName)
        val tvEmail = view.findViewById<TextView>(R.id.tvEmail)

        view.findViewById<LinearLayout>(R.id.rowProfile).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ProfileFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<LinearLayout>(R.id.rowInvite).setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getString(R.string.invite_text))
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.invite_chooser)))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is SettingsState.Loaded -> {
                        tvName.text = state.profile.fullName
                        tvEmail.text = state.profile.email

                        val url = state.profile.avatarUrl
                        if (url != null) {
                            ivAvatarPlaceholder.visibility = View.GONE
                            ivAvatar.load(url) {
                                crossfade(true)
                                transformations(CircleCropTransformation())
                            }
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
}
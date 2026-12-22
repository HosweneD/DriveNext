package com.example.drivenext.ui.lessor

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.drivenext.R
import com.example.drivenext.presentation.lessor.CarDraftViewModel
import com.example.drivenext.ui.main.MainActivity

class AddCarStep1Fragment : Fragment() {

    private val draftViewModel: CarDraftViewModel by lazy {
        ViewModelProvider(requireActivity())[CarDraftViewModel::class.java]
    }

    private lateinit var etAddress: EditText
    private lateinit var btnNext: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_add_car_step1, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etAddress = view.findViewById(R.id.etAddress)
        btnNext = view.findViewById(R.id.btnNext)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val saved = draftViewModel.draft.address
        if (saved.isNotEmpty()) {
            etAddress.setText(saved)
            etAddress.setSelection(saved.length)
        }
        updateButtonState()

        etAddress.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateButtonState()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnNext.setOnClickListener {
            val address = etAddress.text.toString().trim()
            if (address.isEmpty()) return@setOnClickListener
            draftViewModel.setAddress(address)

            val fragment = AddCarStep2Fragment()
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
    }

    private fun updateButtonState() {
        btnNext.isEnabled = etAddress.text.toString().trim().isNotEmpty()
    }
}
package com.example.drivenext.ui.lessor

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.drivenext.R
import com.example.drivenext.presentation.lessor.CarDraftViewModel
import com.example.drivenext.ui.main.MainActivity

class AddCarStep2Fragment : Fragment() {

    private val draftViewModel: CarDraftViewModel by lazy {
        ViewModelProvider(requireActivity())[CarDraftViewModel::class.java]
    }

    private lateinit var etYear: EditText
    private lateinit var etBrand: EditText
    private lateinit var etModel: EditText
    private lateinit var etMileage: EditText
    private lateinit var etPrice: EditText
    private lateinit var etDescription: EditText
    private lateinit var spinnerTransmission: Spinner
    private lateinit var spinnerFuel: Spinner
    private lateinit var btnSubmit: TextView

    private var selectedTransmission: String? = null
    private var selectedFuel: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_add_car_step2, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etYear = view.findViewById(R.id.etYear)
        etBrand = view.findViewById(R.id.etBrand)
        etModel = view.findViewById(R.id.etModel)
        etMileage = view.findViewById(R.id.etMileage)
        etPrice = view.findViewById(R.id.etPrice)
        etDescription = view.findViewById(R.id.etDescription)
        spinnerTransmission = view.findViewById(R.id.spinnerTransmission)
        spinnerFuel = view.findViewById(R.id.spinnerFuel)
        btnSubmit = view.findViewById(R.id.btnSubmit)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        setupSpinner(
            spinner = spinnerTransmission,
            hint = getString(R.string.add_car_transmission_hint),
            options = listOf(
                getString(R.string.add_car_transmission_at),
                getString(R.string.add_car_transmission_mt)
            )
        ) { value -> selectedTransmission = value }

        setupSpinner(
            spinner = spinnerFuel,
            hint = getString(R.string.add_car_fuel_hint),
            options = listOf(
                getString(R.string.fuel_petrol),
                getString(R.string.fuel_diesel),
                getString(R.string.fuel_electric),
                getString(R.string.fuel_gas)
            )
        ) { value -> selectedFuel = value }

        restoreDraft()
        setupWatchers()

        btnSubmit.setOnClickListener {
            val year = etYear.text.toString().trim().toIntOrNull() ?: return@setOnClickListener
            val mileage = etMileage.text.toString().trim().toIntOrNull() ?: return@setOnClickListener
            val price = etPrice.text.toString().trim().toIntOrNull() ?: return@setOnClickListener
            val transmission = selectedTransmission ?: return@setOnClickListener
            val fuel = selectedFuel ?: return@setOnClickListener

            draftViewModel.setDetails(
                year = year,
                brand = etBrand.text.toString(),
                model = etModel.text.toString(),
                transmission = transmission,
                fuel = fuel,
                mileage = mileage,
                pricePerDay = price,
                description = etDescription.text.toString()
            )

            val fragment = AddCarPhotosFragment()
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

    private fun setupSpinner(
        spinner: Spinner,
        hint: String,
        options: List<String>,
        onSelected: (String?) -> Unit
    ) {
        val all = listOf(hint) + options

        val adapter = object : ArrayAdapter<String>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            all
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                val isHint = position == 0
                v.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        if (isHint) R.color.soft_blue_gray else R.color.black
                    )
                )
                v.textSize = 16f
                v.typeface = resources.getFont(R.font.montserrat_regular)
                return v
            }
        }.apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                onSelected(if (position == 0) null else all[position])
                updateSubmitState()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                onSelected(null)
                updateSubmitState()
            }
        }
    }

    private fun restoreDraft() {
        val d = draftViewModel.draft
        if (d.year != null) etYear.setText(d.year.toString())
        if (d.brand.isNotEmpty()) etBrand.setText(d.brand)
        if (d.model.isNotEmpty()) etModel.setText(d.model)
        if (d.mileage != null) etMileage.setText(d.mileage.toString())
        if (d.pricePerDay != null) etPrice.setText(d.pricePerDay.toString())
        if (d.description.isNotEmpty()) etDescription.setText(d.description)

        if (d.transmission.isNotEmpty()) {
            val all = listOf(
                getString(R.string.add_car_transmission_hint),
                getString(R.string.add_car_transmission_at),
                getString(R.string.add_car_transmission_mt)
            )
            val index = all.indexOf(d.transmission).takeIf { it > 0 } ?: 0
            spinnerTransmission.setSelection(index)
        }

        if (d.fuel.isNotEmpty()) {
            val all = listOf(
                getString(R.string.add_car_fuel_hint),
                getString(R.string.fuel_petrol),
                getString(R.string.fuel_diesel),
                getString(R.string.fuel_electric),
                getString(R.string.fuel_gas)
            )
            val index = all.indexOf(d.fuel).takeIf { it > 0 } ?: 0
            spinnerFuel.setSelection(index)
        }
    }

    private fun setupWatchers() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateSubmitState()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        etYear.addTextChangedListener(watcher)
        etBrand.addTextChangedListener(watcher)
        etModel.addTextChangedListener(watcher)
        etMileage.addTextChangedListener(watcher)
        etPrice.addTextChangedListener(watcher)
        etDescription.addTextChangedListener(watcher)
    }

    private fun updateSubmitState() {
        val year = etYear.text.toString().trim().toIntOrNull()
        val brandOk = etBrand.text.toString().trim().isNotEmpty()
        val modelOk = etModel.text.toString().trim().isNotEmpty()
        val mileage = etMileage.text.toString().trim().toIntOrNull()
        val price = etPrice.text.toString().trim().toIntOrNull()
        val descOk = etDescription.text.toString().trim().isNotEmpty()

        btnSubmit.isEnabled =
            year != null && year in 1900..2100 &&
                    brandOk &&
                    modelOk &&
                    selectedTransmission != null &&
                    selectedFuel != null &&
                    mileage != null && mileage >= 0 &&
                    price != null && price > 0 &&
                    descOk
    }
}
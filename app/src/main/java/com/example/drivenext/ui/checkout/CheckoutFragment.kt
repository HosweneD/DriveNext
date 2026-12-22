package com.example.drivenext.ui.checkout

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import coil.load
import com.example.drivenext.R
import com.example.drivenext.domain.Car
import com.example.drivenext.presentation.checkout.CheckoutError
import com.example.drivenext.presentation.checkout.CheckoutState
import com.example.drivenext.presentation.checkout.CheckoutViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.example.drivenext.data.CheckoutConstants
import android.graphics.Paint

class CheckoutFragment : Fragment() {

    private val viewModel: CheckoutViewModel by lazy {
        ViewModelProvider(this)[CheckoutViewModel::class.java]
    }

    private lateinit var contentContainer: View
    private lateinit var loadingContainer: View
    private lateinit var errorContainer: View
    private lateinit var progressContainer: View

    private lateinit var ivCar: ImageView
    private lateinit var tvModel: TextView
    private lateinit var tvBrand: TextView
    private lateinit var tvPricePerDay: TextView
    private lateinit var tvStartDate: TextView
    private lateinit var tvEndDate: TextView
    private lateinit var tvAddress: TextView
    private lateinit var tvRentRow: TextView
    private lateinit var tvInsuranceRow: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvDeposit: TextView
    private lateinit var btnContinue: TextView

    private var currentStart: LocalDateTime? = null
    private var currentEnd: LocalDateTime? = null

    private val dateFormatter =
        DateTimeFormatter.ofPattern("HH:mm, d MMMM yyyy", Locale.forLanguageTag("ru"))

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_checkout, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contentContainer = view.findViewById(R.id.contentContainer)
        loadingContainer = view.findViewById(R.id.loadingContainer)
        errorContainer = view.findViewById(R.id.errorContainer)
        progressContainer = view.findViewById(R.id.progressContainer)

        ivCar = view.findViewById(R.id.ivCar)
        tvModel = view.findViewById(R.id.tvModel)
        tvBrand = view.findViewById(R.id.tvBrand)
        tvPricePerDay = view.findViewById(R.id.tvPricePerDay)
        tvStartDate = view.findViewById(R.id.tvStartDate)
        tvEndDate = view.findViewById(R.id.tvEndDate)
        tvAddress = view.findViewById(R.id.tvAddress)
        tvRentRow = view.findViewById(R.id.tvRentRow)
        tvInsuranceRow = view.findViewById(R.id.tvInsuranceRow)
        tvTotal = view.findViewById(R.id.tvTotal)
        tvDeposit = view.findViewById(R.id.tvDeposit)
        view.findViewById<TextView>(R.id.tvDepositLabel).apply {
            paintFlags = paintFlags or Paint.UNDERLINE_TEXT_FLAG
        }
        btnContinue = view.findViewById(R.id.btnContinue)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<View>(R.id.btnRetry).setOnClickListener {
            viewModel.retry()
        }

        view.findViewById<View>(R.id.rowStartDate).setOnClickListener {
            currentStart?.let { showDatePicker(it, isStart = true) }
        }
        view.findViewById<View>(R.id.rowEndDate).setOnClickListener {
            currentEnd?.let { showDatePicker(it, isStart = false) }
        }

        btnContinue.setOnClickListener {
            viewModel.continueBooking()
        }

        val carId = arguments?.getString(ARG_CAR_ID).orEmpty()
        if (savedInstanceState == null) {
            viewModel.load(carId)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state -> render(state) }
        }
    }

    private fun render(state: CheckoutState) {
        when (state) {
            CheckoutState.Loading -> {
                loadingContainer.visibility = View.VISIBLE
                errorContainer.visibility = View.GONE
                contentContainer.visibility = View.GONE
                progressContainer.visibility = View.GONE
            }
            is CheckoutState.Loaded -> {
                loadingContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                progressContainer.visibility = View.GONE
                contentContainer.visibility = View.VISIBLE

                currentStart = state.startDateTime
                currentEnd = state.endDateTime

                bindCar(state.car)

                tvStartDate.text = state.startDateTime.format(dateFormatter)
                tvEndDate.text = state.endDateTime.format(dateFormatter)
                tvAddress.text = state.car.address.ifBlank { "—" }

                tvRentRow.text = getString(
                    R.string.checkout_rent_row,
                    state.days,
                    state.car.pricePerDay
                )
                tvInsuranceRow.text = getString(
                    R.string.checkout_insurance_row,
                    state.days,
                    CheckoutConstants.INSURANCE_PER_DAY
                )
                tvTotal.text = getString(R.string.total_format, state.total)
                tvDeposit.text = getString(R.string.total_format, state.deposit)

                if (state.errorMessage == CheckoutError.DATES_INVALID) {
                    Toast.makeText(
                        requireContext(),
                        R.string.error_end_before_start,
                        Toast.LENGTH_SHORT
                    ).show()
                    viewModel.clearError()
                }
            }
            CheckoutState.Submitting -> {
                progressContainer.visibility = View.VISIBLE
                btnContinue.isEnabled = false
            }
            is CheckoutState.Success -> {
                progressContainer.visibility = View.GONE
                openSuccessScreen()
            }
            CheckoutState.Error -> {
                loadingContainer.visibility = View.GONE
                progressContainer.visibility = View.GONE
                contentContainer.visibility = View.GONE
                errorContainer.visibility = View.VISIBLE
            }
        }
    }

    private fun bindCar(car: Car) {
        tvModel.text = car.model
        tvBrand.text = car.brand
        tvPricePerDay.text = getString(R.string.price_format, car.pricePerDay)
        if (!car.imageUrl.isNullOrBlank()) {
            ivCar.load(car.imageUrl) { crossfade(true) }
        } else {
            ivCar.setImageResource(R.drawable.ic_car_placeholder)
        }
    }

    private fun showDatePicker(base: LocalDateTime, isStart: Boolean) {
        val dialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val pickedDate = LocalDateTime.of(year, month + 1, dayOfMonth, 8, 0)
                if (isStart) viewModel.setStartDate(pickedDate.toLocalDate())
                else viewModel.setEndDate(pickedDate.toLocalDate())
            },
            base.year,
            base.monthValue - 1,
            base.dayOfMonth
        )
        dialog.show()
    }

    private fun openSuccessScreen() {
        val intent = Intent(requireContext(), BookingSuccessActivity::class.java)
        // Очищаем стек навигации по требованию
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    companion object {
        private const val ARG_CAR_ID = "arg_car_id"

        fun newInstance(carId: String): CheckoutFragment =
            CheckoutFragment().apply {
                arguments = Bundle().apply { putString(ARG_CAR_ID, carId) }
            }
    }
}
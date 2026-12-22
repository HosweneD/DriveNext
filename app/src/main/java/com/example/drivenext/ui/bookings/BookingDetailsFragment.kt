package com.example.drivenext.ui.bookings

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
import com.example.drivenext.domain.Booking
import com.example.drivenext.presentation.bookings.BookingDetailsState
import com.example.drivenext.presentation.bookings.BookingDetailsViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class BookingDetailsFragment : Fragment() {

    private val viewModel: BookingDetailsViewModel by lazy {
        ViewModelProvider(this)[BookingDetailsViewModel::class.java]
    }

    private lateinit var contentScroll: View
    private lateinit var loadingContainer: View
    private lateinit var errorContainer: View
    private lateinit var progressContainer: View
    private lateinit var btnCancel: TextView

    private lateinit var tvTitle: TextView
    private lateinit var ivCar: ImageView
    private lateinit var tvModel: TextView
    private lateinit var tvBrand: TextView
    private lateinit var tvPricePerDay: TextView
    private lateinit var tvAddress: TextView
    private lateinit var tvStart: TextView
    private lateinit var tvEnd: TextView
    private lateinit var tvDriverName: TextView
    private lateinit var tvLicense: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvRentRow: TextView
    private lateinit var tvRentPrice: TextView
    private lateinit var tvInsuranceRow: TextView
    private lateinit var tvInsurancePrice: TextView
    private lateinit var tvTotal: TextView

    private var cancelHandled = false

    private val dateTimeFmt =
        DateTimeFormatter.ofPattern("HH:mm, d MMMM yyyy", Locale.forLanguageTag("ru"))

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_booking_details, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contentScroll = view.findViewById(R.id.contentScroll)
        loadingContainer = view.findViewById(R.id.loadingContainer)
        errorContainer = view.findViewById(R.id.errorContainer)
        progressContainer = view.findViewById(R.id.progressContainer)
        btnCancel = view.findViewById(R.id.btnCancel)

        tvTitle = view.findViewById(R.id.tvTitle)
        ivCar = view.findViewById(R.id.ivCar)
        tvModel = view.findViewById(R.id.tvModel)
        tvBrand = view.findViewById(R.id.tvBrand)
        tvPricePerDay = view.findViewById(R.id.tvPricePerDay)
        tvAddress = view.findViewById(R.id.tvAddress)
        tvStart = view.findViewById(R.id.tvStart)
        tvEnd = view.findViewById(R.id.tvEnd)
        tvDriverName = view.findViewById(R.id.tvDriverName)
        tvLicense = view.findViewById(R.id.tvLicense)
        tvStatus = view.findViewById(R.id.tvStatus)
        tvRentRow = view.findViewById(R.id.tvRentRow)
        tvRentPrice = view.findViewById(R.id.tvRentPrice)
        tvInsuranceRow = view.findViewById(R.id.tvInsuranceRow)
        tvInsurancePrice = view.findViewById(R.id.tvInsurancePrice)
        tvTotal = view.findViewById(R.id.tvTotal)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<View>(R.id.btnRetry).setOnClickListener {
            viewModel.retry()
        }
        btnCancel.setOnClickListener {
            viewModel.cancelBooking()
        }

        val bookingId = arguments?.getString(ARG_BOOKING_ID).orEmpty()
        if (savedInstanceState == null) {
            viewModel.load(bookingId)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state -> render(state) }
        }
    }

    private fun render(state: BookingDetailsState) {
        when (state) {
            BookingDetailsState.Loading -> {
                loadingContainer.visibility = View.VISIBLE
                errorContainer.visibility = View.GONE
                contentScroll.visibility = View.GONE
                progressContainer.visibility = View.GONE
                btnCancel.visibility = View.GONE
            }
            is BookingDetailsState.Loaded -> {
                loadingContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                progressContainer.visibility = View.GONE
                contentScroll.visibility = View.VISIBLE
                btnCancel.isEnabled = true
                btnCancel.visibility = if (state.booking.isActive) View.VISIBLE else View.GONE
                bindBooking(state.booking)
            }
            BookingDetailsState.Cancelling -> {
                progressContainer.visibility = View.VISIBLE
                btnCancel.isEnabled = false
            }
            BookingDetailsState.Cancelled -> {
                progressContainer.visibility = View.GONE
                if (!cancelHandled) {
                    cancelHandled = true
                    Toast.makeText(requireContext(), R.string.booking_cancelled, Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            }
            is BookingDetailsState.Error -> {
                loadingContainer.visibility = View.GONE
                progressContainer.visibility = View.GONE
                contentScroll.visibility = View.GONE
                btnCancel.visibility = View.GONE
                errorContainer.visibility = View.VISIBLE
            }
            is BookingDetailsState.CancelError -> {
                progressContainer.visibility = View.GONE
                btnCancel.isEnabled = true
                Toast.makeText(requireContext(), R.string.error_cancel_booking, Toast.LENGTH_SHORT).show()
                viewModel.dismissCancelError()
            }
        }
    }

    private fun bindBooking(booking: Booking) {
        val number = booking.id.filter { it.isDigit() }
            .takeLast(6)
            .ifBlank { booking.id.takeLast(6) }
            .uppercase()
        tvTitle.text = getString(R.string.booking_details_title_format, number)

        tvModel.text = booking.model.ifBlank { "—" }
        tvBrand.text = booking.brand
        tvPricePerDay.text = getString(R.string.price_format, booking.pricePerDay)

        if (!booking.carImageUrl.isNullOrBlank()) {
            ivCar.load(booking.carImageUrl) { crossfade(true) }
        } else {
            ivCar.setImageResource(R.drawable.ic_car_placeholder)
        }

        tvAddress.text = booking.address.ifBlank { "—" }
        tvStart.text = formatDate(booking.startDateIso)
        tvEnd.text = formatDate(booking.endDateIso)
        tvDriverName.text = booking.driverName.ifBlank { "—" }
        tvLicense.text = booking.licenseNumber.ifBlank { "—" }
        tvStatus.text = formatStatus(booking.status)

        tvRentRow.text = getString(R.string.booking_rent_row_details, booking.days)
        tvRentPrice.text = getString(R.string.price_per_day_format, booking.pricePerDay)

        tvInsuranceRow.text = getString(R.string.booking_insurance_row_details, booking.days)
        tvInsurancePrice.text = getString(R.string.price_per_day_format, booking.insurancePerDay)

        tvTotal.text = getString(R.string.total_format, booking.totalPrice)
    }

    private fun formatDate(iso: String?): String {
        if (iso.isNullOrBlank()) return "—"
        return parseDateTime(iso)?.format(dateTimeFmt) ?: iso
    }

    private fun parseDateTime(iso: String?): LocalDateTime? {
        if (iso.isNullOrBlank()) return null
        return try {
            LocalDateTime.parse(iso)
        } catch (_: Exception) {
            try {
                Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDateTime()
            } catch (_: Exception) {
                try {
                    LocalDate.parse(iso).atStartOfDay()
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    private fun formatStatus(status: String): String = when (status.lowercase()) {
        "active", "approved" -> getString(R.string.status_approved)
        "cancelled", "canceled" -> getString(R.string.status_cancelled)
        "completed", "finished" -> getString(R.string.status_completed)
        else -> status.ifBlank { getString(R.string.status_approved) }
    }

    companion object {
        private const val ARG_BOOKING_ID = "arg_booking_id"

        fun newInstance(bookingId: String): BookingDetailsFragment =
            BookingDetailsFragment().apply {
                arguments = Bundle().apply { putString(ARG_BOOKING_ID, bookingId) }
            }
    }
}
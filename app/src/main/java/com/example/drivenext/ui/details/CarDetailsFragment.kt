package com.example.drivenext.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import coil.load
import com.example.drivenext.R
import com.example.drivenext.presentation.details.CarDetailsEvent
import com.example.drivenext.presentation.details.CarDetailsState
import com.example.drivenext.presentation.details.CarDetailsViewModel
import kotlinx.coroutines.launch
import com.example.drivenext.ui.checkout.CheckoutFragment
import com.example.drivenext.ui.main.MainActivity

class CarDetailsFragment : Fragment() {

    private val viewModel: CarDetailsViewModel by lazy {
        ViewModelProvider(this)[CarDetailsViewModel::class.java]
    }

    private lateinit var contentScroll: View
    private lateinit var loadingContainer: View
    private lateinit var errorContainer: View
    private lateinit var ivCarImage: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var tvAddress: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvPrice: TextView
    private lateinit var ivFavorite: ImageView
    private lateinit var btnBook: View
    private lateinit var btnBack: View

    private var currentCarIdForBooking: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_car_details, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contentScroll = view.findViewById(R.id.contentScroll)
        loadingContainer = view.findViewById(R.id.loadingContainer)
        errorContainer = view.findViewById(R.id.errorContainer)
        ivCarImage = view.findViewById(R.id.ivCarImage)
        tvTitle = view.findViewById(R.id.tvTitle)
        tvAddress = view.findViewById(R.id.tvAddress)
        tvDescription = view.findViewById(R.id.tvDescription)
        tvPrice = view.findViewById(R.id.tvPrice)
        ivFavorite = view.findViewById(R.id.ivFavorite)
        btnBook = view.findViewById(R.id.btnBook)
        btnBack = view.findViewById(R.id.btnBack)

        val carId = arguments?.getString(ARG_CAR_ID).orEmpty()

        btnBack.setOnClickListener { parentFragmentManager.popBackStack() }

        ivFavorite.setOnClickListener { viewModel.toggleFavorite() }

        btnBook.setOnClickListener {
            val id = currentCarIdForBooking ?: return@setOnClickListener
            val fragment = CheckoutFragment.newInstance(id)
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

        view.findViewById<View>(R.id.btnRetry).setOnClickListener {
            viewModel.retry()
        }

        if (savedInstanceState == null) {
            viewModel.load(carId)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state -> render(state) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.events.collect { event ->
                when (event) {
                    CarDetailsEvent.FavoriteError ->
                        Toast.makeText(
                            requireContext(),
                            R.string.error_add_favorite,
                            Toast.LENGTH_SHORT
                        ).show()
                }
            }
        }
    }

    private fun render(state: CarDetailsState) {
        when (state) {
            CarDetailsState.Loading -> {
                loadingContainer.visibility = View.VISIBLE
                errorContainer.visibility = View.GONE
                contentScroll.visibility = View.GONE
                ivFavorite.isEnabled = false
            }
            is CarDetailsState.Loaded -> {
                loadingContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                contentScroll.visibility = View.VISIBLE
                ivFavorite.isEnabled = true

                val car = state.car
                currentCarIdForBooking = car.id

                tvTitle.text = car.title
                tvAddress.text = car.address.ifBlank { "—" }
                tvDescription.text = car.description.ifBlank { "—" }
                tvPrice.text = getString(R.string.price_per_day_format, car.pricePerDay)

                if (!car.imageUrl.isNullOrBlank()) {
                    ivCarImage.load(car.imageUrl) { crossfade(true) }
                } else {
                    ivCarImage.setImageResource(R.drawable.ic_car_placeholder)
                }

                updateFavoriteIcon(state.isFavorite)
            }
            CarDetailsState.Error -> {
                loadingContainer.visibility = View.GONE
                contentScroll.visibility = View.GONE
                errorContainer.visibility = View.VISIBLE
                ivFavorite.isEnabled = false
            }
        }
    }

    private fun updateFavoriteIcon(isFavorite: Boolean) {
        ivFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_favorite_filled
            else R.drawable.ic_favorite_outline
        )
        ivFavorite.setColorFilter(
            ContextCompat.getColor(
                requireContext(),
                if (isFavorite) R.color.purple else R.color.purple
            )
        )
        ivFavorite.contentDescription = getString(
            if (isFavorite) R.string.remove_from_favorites
            else R.string.add_to_favorites
        )
    }

    companion object {
        private const val ARG_CAR_ID = "arg_car_id"

        fun newInstance(carId: String): CarDetailsFragment =
            CarDetailsFragment().apply {
                arguments = Bundle().apply { putString(ARG_CAR_ID, carId) }
            }
    }
}
package com.example.drivenext.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drivenext.R
import com.example.drivenext.domain.Car
import com.example.drivenext.presentation.favorites.FavoritesState
import com.example.drivenext.presentation.favorites.FavoritesViewModel
import com.example.drivenext.ui.checkout.CheckoutFragment
import com.example.drivenext.ui.details.CarDetailsFragment
import com.example.drivenext.ui.home.CarAdapter
import com.example.drivenext.ui.main.MainActivity
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment() {

    private val viewModel: FavoritesViewModel by lazy {
        ViewModelProvider(this)[FavoritesViewModel::class.java]
    }

    private lateinit var adapter: CarAdapter
    private lateinit var rvFavorites: RecyclerView
    private lateinit var loadingContainer: View
    private lateinit var emptyContainer: View
    private lateinit var errorContainer: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_favorites, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvFavorites = view.findViewById(R.id.rvFavorites)
        loadingContainer = view.findViewById(R.id.loadingContainer)
        emptyContainer = view.findViewById(R.id.emptyContainer)
        errorContainer = view.findViewById(R.id.errorContainer)

        adapter = CarAdapter(
            onBook = { car -> openBooking(car) },
            onDetails = { car -> openDetails(car) }
        )
        rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        rvFavorites.adapter = adapter

        view.findViewById<View>(R.id.btnRetry).setOnClickListener {
            viewModel.loadFavorites()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state -> render(state) }
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем список при каждом возврате на вкладку
        viewModel.loadFavorites()
    }

    private fun render(state: FavoritesState) {
        when (state) {
            FavoritesState.Loading -> {
                loadingContainer.visibility = View.VISIBLE
                emptyContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                rvFavorites.visibility = View.GONE
            }
            is FavoritesState.Loaded -> {
                loadingContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                if (state.cars.isEmpty()) {
                    emptyContainer.visibility = View.VISIBLE
                    rvFavorites.visibility = View.GONE
                } else {
                    emptyContainer.visibility = View.GONE
                    rvFavorites.visibility = View.VISIBLE
                    adapter.submitList(state.cars)
                }
            }
            is FavoritesState.Error -> {
                loadingContainer.visibility = View.GONE
                emptyContainer.visibility = View.GONE
                rvFavorites.visibility = View.GONE
                errorContainer.visibility = View.VISIBLE
            }
        }
    }

    private fun openBooking(car: Car) {
        val fragment = CheckoutFragment.newInstance(car.id)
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

    private fun openDetails(car: Car) {
        val fragment = CarDetailsFragment.newInstance(car.id)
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
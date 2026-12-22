package com.example.drivenext.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drivenext.R
import com.example.drivenext.domain.Car
import com.example.drivenext.presentation.home.HomeState
import com.example.drivenext.presentation.home.HomeViewModel
import com.example.drivenext.ui.main.MainActivity
import com.example.drivenext.ui.search.SearchResultsFragment
import kotlinx.coroutines.launch
import android.widget.SearchView
import com.example.drivenext.ui.details.CarDetailsFragment
import com.example.drivenext.ui.checkout.CheckoutFragment

class HomeFragment : Fragment() {

    private val viewModel: HomeViewModel by lazy {
        ViewModelProvider(this)[HomeViewModel::class.java]
    }

    private lateinit var adapter: CarAdapter

    private lateinit var rvCars: RecyclerView
    private lateinit var loadingContainer: View
    private lateinit var errorContainer: View
    private lateinit var tvError: TextView
    private lateinit var searchView: SearchView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCars = view.findViewById(R.id.rvCars)
        loadingContainer = view.findViewById(R.id.loadingContainer)
        errorContainer = view.findViewById(R.id.errorContainer)
        tvError = view.findViewById(R.id.tvError)

        adapter = CarAdapter(
            onBook = { car -> openBooking(car) },
            onDetails = { car -> openDetails(car) }
        )
        rvCars.layoutManager = LinearLayoutManager(requireContext())
        rvCars.adapter = adapter

        view.findViewById<View>(R.id.btnRetry).setOnClickListener {
            viewModel.loadCars()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state -> render(state) }
        }

        searchView = view.findViewById(R.id.searchView)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                val q = query?.trim().orEmpty()
                if (q.isNotEmpty()) {
                    openSearchResults(q)
                }
                searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean = false
        })
    }

    private fun render(state: HomeState) {
        when (state) {
            HomeState.Loading -> {
                loadingContainer.visibility = View.VISIBLE
                errorContainer.visibility = View.GONE
                rvCars.visibility = View.GONE
            }
            is HomeState.Loaded -> {
                loadingContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                rvCars.visibility = View.VISIBLE
                adapter.submitList(state.cars)
            }
            is HomeState.Error -> {
                loadingContainer.visibility = View.GONE
                rvCars.visibility = View.GONE
                errorContainer.visibility = View.VISIBLE
                tvError.text = state.message.ifBlank { getString(R.string.error_load) }
            }
        }
    }

    private fun openSearchResults(query: String) {
        val fragment = SearchResultsFragment().apply {
            arguments = Bundle().apply { putString(ARG_SEARCH_QUERY, query) }
        }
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

    companion object {
        const val ARG_SEARCH_QUERY = "arg_search_query"
    }
}
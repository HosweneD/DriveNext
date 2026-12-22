package com.example.drivenext.ui.search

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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drivenext.R
import com.example.drivenext.domain.Car
import com.example.drivenext.presentation.search.SearchState
import com.example.drivenext.presentation.search.SearchViewModel
import com.example.drivenext.ui.home.CarAdapter
import kotlinx.coroutines.launch
import com.example.drivenext.ui.details.CarDetailsFragment
import com.example.drivenext.ui.main.MainActivity
import com.example.drivenext.ui.checkout.CheckoutFragment

class SearchResultsFragment : Fragment() {

    private val viewModel: SearchViewModel by lazy {
        ViewModelProvider(this)[SearchViewModel::class.java]
    }

    private lateinit var adapter: CarAdapter
    private lateinit var rvResults: RecyclerView
    private lateinit var loadingContainer: View
    private lateinit var emptyContainer: View
    private lateinit var errorContainer: View
    private lateinit var tvError: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_search_results, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvResults = view.findViewById(R.id.rvSearchResults)
        loadingContainer = view.findViewById(R.id.loadingContainer)
        emptyContainer = view.findViewById(R.id.emptyContainer)
        errorContainer = view.findViewById(R.id.errorContainer)
        tvError = view.findViewById(R.id.tvError)

        val query = arguments?.getString(ARG_SEARCH_QUERY).orEmpty()

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        adapter = CarAdapter(
            onBook = { car -> openBooking(car) },
            onDetails = { car -> openDetails(car) }
        )
        rvResults.layoutManager = LinearLayoutManager(requireContext())
        rvResults.adapter = adapter

        view.findViewById<View>(R.id.btnRetry).setOnClickListener {
            viewModel.retry()
        }

        // Загружаем при первом создании экрана (в т.ч. после перезапуска приложения)
        if (savedInstanceState == null) {
            viewModel.search(query)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state -> render(state) }
        }
    }

    private fun render(state: SearchState) {
        when (state) {
            SearchState.Loading -> {
                loadingContainer.visibility = View.VISIBLE
                emptyContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                rvResults.visibility = View.GONE
            }
            is SearchState.Loaded -> {
                loadingContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                if (state.cars.isEmpty()) {
                    emptyContainer.visibility = View.VISIBLE
                    rvResults.visibility = View.GONE
                } else {
                    emptyContainer.visibility = View.GONE
                    rvResults.visibility = View.VISIBLE
                    adapter.submitList(state.cars)
                }
            }
            is SearchState.Error -> {
                loadingContainer.visibility = View.GONE
                emptyContainer.visibility = View.GONE
                rvResults.visibility = View.GONE
                errorContainer.visibility = View.VISIBLE
                tvError.text = state.message?.takeIf { it.isNotBlank() } ?: getString(
                    if (state.isSearch) R.string.error_search else R.string.error_load
                )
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

    companion object {
        const val ARG_SEARCH_QUERY = "arg_search_query"

        fun newInstance(query: String): SearchResultsFragment =
            SearchResultsFragment().apply {
                arguments = Bundle().apply { putString(ARG_SEARCH_QUERY, query) }
            }
    }
}
package com.example.drivenext.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drivenext.R
import com.example.drivenext.presentation.search.SearchState
import com.example.drivenext.presentation.search.SearchViewModel
import com.example.drivenext.ui.home.CarAdapter
import com.example.drivenext.ui.main.MainActivity
import kotlinx.coroutines.launch

class SearchResultsFragment : Fragment() {

    private val viewModel: SearchViewModel by lazy {
        ViewModelProvider(this)[SearchViewModel::class.java]
    }

    private val query: String
        get() = arguments?.getString(ARG_QUERY) ?: ""

    companion object {
        private const val ARG_QUERY = "query"
        fun newInstance(query: String) = SearchResultsFragment().apply {
            arguments = Bundle().apply { putString(ARG_QUERY, query) }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_search_results, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val contentLayer = view.findViewById<View>(R.id.contentLayer)
        val loadingLayer = view.findViewById<View>(R.id.loadingLayer)
        val rvCars = view.findViewById<RecyclerView>(R.id.rvCars)
        val llError = view.findViewById<LinearLayout>(R.id.llError)
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmpty)

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        rvCars.layoutManager = LinearLayoutManager(requireContext())
        rvCars.adapter = CarAdapter()

        view.findViewById<View>(R.id.btnRetry).setOnClickListener { viewModel.search(query) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is SearchState.Loading -> {
                        contentLayer.visibility = View.GONE
                        loadingLayer.visibility = View.VISIBLE
                        (activity as? MainActivity)?.setBottomNavigationVisible(false)
                    }
                    is SearchState.Loaded -> {
                        loadingLayer.visibility = View.GONE
                        contentLayer.visibility = View.VISIBLE
                        (activity as? MainActivity)?.setBottomNavigationVisible(true)
                        llError.visibility = View.GONE
                        if (state.cars.isEmpty()) {
                            rvCars.visibility = View.GONE
                            tvEmpty.visibility = View.VISIBLE
                        } else {
                            tvEmpty.visibility = View.GONE
                            rvCars.visibility = View.VISIBLE
                            (rvCars.adapter as CarAdapter).submit(state.cars)
                        }
                    }
                    is SearchState.Error -> {
                        loadingLayer.visibility = View.GONE
                        contentLayer.visibility = View.VISIBLE
                        (activity as? MainActivity)?.setBottomNavigationVisible(true)
                        rvCars.visibility = View.GONE
                        tvEmpty.visibility = View.GONE
                        llError.visibility = View.VISIBLE
                    }
                }
            }
        }

        viewModel.search(query) // каждый вход на экран = свежий запрос к серверу
    }

    // Если пользователь ушёл назад прямо во время загрузки — вернём панель.
    override fun onDestroyView() {
        (activity as? MainActivity)?.setBottomNavigationVisible(true)
        super.onDestroyView()
    }
}
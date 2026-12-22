package com.example.drivenext.ui.bookings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drivenext.R
import com.example.drivenext.presentation.bookings.BookingsState
import com.example.drivenext.presentation.bookings.BookingsViewModel
import kotlinx.coroutines.launch
import com.example.drivenext.ui.main.MainActivity

class BookingsFragment : Fragment() {

    private val viewModel: BookingsViewModel by lazy {
        ViewModelProvider(this)[BookingsViewModel::class.java]
    }

    private lateinit var adapter: BookingsAdapter
    private lateinit var rvBookings: RecyclerView
    private lateinit var loadingContainer: View
    private lateinit var emptyContainer: View
    private lateinit var errorContainer: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_bookings, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvBookings = view.findViewById(R.id.rvBookings)
        loadingContainer = view.findViewById(R.id.loadingContainer)
        emptyContainer = view.findViewById(R.id.emptyContainer)
        errorContainer = view.findViewById(R.id.errorContainer)

        val showBack = arguments?.getBoolean(ARG_SHOW_BACK, false) ?: false
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        if (showBack) {
            btnBack.visibility = View.VISIBLE
            btnBack.setOnClickListener { parentFragmentManager.popBackStack() }
        } else {
            btnBack.visibility = View.GONE
        }

        adapter = BookingsAdapter { booking ->
            val fragment = BookingDetailsFragment.newInstance(booking.id)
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
        rvBookings.layoutManager = LinearLayoutManager(requireContext())
        rvBookings.adapter = adapter

        view.findViewById<View>(R.id.btnRetry).setOnClickListener {
            viewModel.loadBookings()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state -> render(state) }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadBookings()
    }

    private fun render(state: BookingsState) {
        when (state) {
            BookingsState.Loading -> {
                loadingContainer.visibility = View.VISIBLE
                emptyContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                rvBookings.visibility = View.GONE
            }
            is BookingsState.Loaded -> {
                loadingContainer.visibility = View.GONE
                errorContainer.visibility = View.GONE
                if (state.bookings.isEmpty()) {
                    emptyContainer.visibility = View.VISIBLE
                    rvBookings.visibility = View.GONE
                } else {
                    emptyContainer.visibility = View.GONE
                    rvBookings.visibility = View.VISIBLE
                    adapter.submitList(state.bookings)
                }
            }
            is BookingsState.Error -> {
                loadingContainer.visibility = View.GONE
                emptyContainer.visibility = View.GONE
                rvBookings.visibility = View.GONE
                errorContainer.visibility = View.VISIBLE
            }
        }
    }

    companion object {
        const val ARG_SHOW_BACK = "arg_show_back"

        fun newInstance(showBack: Boolean): BookingsFragment =
            BookingsFragment().apply {
                arguments = Bundle().apply { putBoolean(ARG_SHOW_BACK, showBack) }
            }
    }
}
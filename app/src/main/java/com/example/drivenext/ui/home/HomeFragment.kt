package com.example.drivenext.ui.home

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drivenext.R
import com.example.drivenext.presentation.home.HomeState
import com.example.drivenext.presentation.home.HomeViewModel
import com.example.drivenext.ui.main.MainActivity
import com.example.drivenext.ui.search.SearchResultsFragment
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class HomeFragment : Fragment() {

    private val viewModel: HomeViewModel by lazy {
        ViewModelProvider(this)[HomeViewModel::class.java]
    }

    // Job — "ручка" запущенной корутины поиска: новую откладываем,
    // предыдущую отменяем (это и есть дебаунс — поиск через паузу после ввода).
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (activity as? MainActivity)?.setBottomNavigationVisible(true)
        super.onViewCreated(view, savedInstanceState)

        val rvCars = view.findViewById<RecyclerView>(R.id.rvCars)
        val pbLoading = view.findViewById<ProgressBar>(R.id.pbLoading)
        val llError = view.findViewById<LinearLayout>(R.id.llError)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)

        // LinearLayoutManager = список столбиком. Адаптеру отдаём действия:
        // пока экранов аренды/деталей нет — показываем сообщение.
        rvCars.layoutManager = LinearLayoutManager(requireContext())
        rvCars.adapter = CarAdapter()

        view.findViewById<View>(R.id.btnRetry).setOnClickListener {
            viewModel.loadCars() // повторная попытка загрузки
        }

        // Поиск: ждём паузу в наборе текста (700 мс) и открываем результаты.
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                scheduleSearch(s.toString(), immediate = false)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Кнопка "Поиск" на клавиатуре срабатывает сразу, без паузы.
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                scheduleSearch(etSearch.text.toString(), immediate = true)
                true
            } else false
        }

        // Реакция на состояния: показываем нужный слой (список/загрузка/ошибка).
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is HomeState.Loading -> {
                        pbLoading.visibility = View.VISIBLE
                        rvCars.visibility = View.GONE
                        llError.visibility = View.GONE
                    }
                    is HomeState.Loaded -> {
                        pbLoading.visibility = View.GONE
                        rvCars.visibility = View.VISIBLE
                        llError.visibility = View.GONE
                        (rvCars.adapter as CarAdapter).submit(state.cars)
                    }
                    is HomeState.Error -> {
                        pbLoading.visibility = View.GONE
                        rvCars.visibility = View.GONE
                        llError.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    // Откладывает переход на экран результатов: если пользователь продолжает
    // печатать, старый Job отменяется и отсчёт начинается заново.
    private fun scheduleSearch(raw: String, immediate: Boolean) {
        searchJob?.cancel()
        val query = raw.trim()
        if (query.isEmpty()) return
        searchJob = viewLifecycleOwner.lifecycleScope.launch {
            if (!immediate) delay(700.milliseconds)
            openSearchResults(query)
        }
    }

    private fun openSearchResults(query: String) {
        searchJob?.cancel()
        // Прячем клавиатуру перед переходом, иначе она останется поверх результатов.
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        activity?.currentFocus?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, SearchResultsFragment.newInstance(query))
            .addToBackStack(null) // системная "Назад" вернёт на Главную
            .commit()
    }
}
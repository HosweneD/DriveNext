package com.example.drivenext.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.drivenext.R
import com.example.drivenext.presentation.onboarding.OnboardingViewModel
import com.example.drivenext.presentation.onboarding.OnboardingViewModelFactory
import com.example.drivenext.ui.auth.AuthChoiceActivity

class OnboardingActivity : AppCompatActivity() {

    private val viewModel: OnboardingViewModel by viewModels {
        OnboardingViewModelFactory(applicationContext)
    }

    private lateinit var viewPager: ViewPager2
    private lateinit var btnNext: Button
    private lateinit var pages: List<OnboardingPage>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        pages = listOf(
            OnboardingPage(
                getString(R.string.onboarding_title_1),
                getString(R.string.onboarding_desc_1),
                R.drawable.onboarding1
            ),
            OnboardingPage(
                getString(R.string.onboarding_title_2),
                getString(R.string.onboarding_desc_2),
                R.drawable.onboarding2
            ),
            OnboardingPage(
                getString(R.string.onboarding_title_3),
                getString(R.string.onboarding_desc_3),
                R.drawable.onboarding3
            )
        )

        viewPager = findViewById(R.id.viewPager)
        btnNext = findViewById(R.id.btnNext)

        viewPager.adapter = OnboardingAdapter(this, pages)

        findViewById<TextView>(R.id.tvSkip).setOnClickListener {
            completeAndGoToAuth()
        }

        btnNext.setOnClickListener {
            if (viewPager.currentItem < pages.lastIndex) {
                viewPager.setCurrentItem(viewPager.currentItem + 1, true)
            } else {
                completeAndGoToAuth()
            }
        }

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateUi(position)
            }
        })
        updateUi(0)
    }

    private fun updateUi(position: Int) {
        // Меняем текст кнопки
        btnNext.text = if (position == pages.lastIndex) getString(R.string.lets_go)
        else getString(R.string.next)

        // Меняем вид точек
        val dots = listOf(
            findViewById<View>(R.id.dot1),
            findViewById<View>(R.id.dot2),
            findViewById<View>(R.id.dot3)
        )

        dots.forEachIndexed { index, dot ->
            val params = dot.layoutParams
            if (index == position) {
                // Активная точка: вытянутая и фиолетовая
                params.width = resources.getDimensionPixelSize(R.dimen.dot_active_width)
                params.height = resources.getDimensionPixelSize(R.dimen.dot_height)
                dot.setBackgroundResource(R.drawable.dot_active) //
            } else {
                // Неактивная точка: короткая и серая
                params.width = resources.getDimensionPixelSize(R.dimen.dot_inactive_width)
                params.height = resources.getDimensionPixelSize(R.dimen.dot_height)
                dot.setBackgroundResource(R.drawable.dot_inactive) //
            }
            dot.layoutParams = params
        }
    }

    private fun completeAndGoToAuth() {
        viewModel.completeOnboarding()
        startActivity(Intent(this, AuthChoiceActivity::class.java))
        finish()
    }
}
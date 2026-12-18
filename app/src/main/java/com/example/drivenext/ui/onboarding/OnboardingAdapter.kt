package com.example.drivenext.ui.onboarding

import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

data class OnboardingPage(
    val title: String,
    val description: String,
    val imageRes: Int
)

class OnboardingAdapter(
    activity: FragmentActivity,
    private val pages: List<OnboardingPage>
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = pages.size

    override fun createFragment(position: Int): OnboardingFragment =
        OnboardingFragment.newInstance(pages[position])
}
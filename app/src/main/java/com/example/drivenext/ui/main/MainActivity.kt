package com.example.drivenext.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.drivenext.R
import com.example.drivenext.data.SupabaseModule
import com.example.drivenext.ui.auth.AuthChoiceActivity
import com.example.drivenext.ui.bookings.BookingDetailsFragment
import com.example.drivenext.ui.bookings.BookingsFragment
import com.example.drivenext.ui.checkout.CheckoutFragment
import com.example.drivenext.ui.details.CarDetailsFragment
import com.example.drivenext.ui.favorites.FavoritesFragment
import com.example.drivenext.ui.home.HomeFragment
import com.example.drivenext.ui.profile.ProfileFragment
import com.example.drivenext.ui.search.SearchResultsFragment
import com.example.drivenext.ui.settings.SettingsFragment
import io.github.jan.supabase.auth.auth
import com.example.drivenext.ui.lessor.BecomeLessorFragment
import com.example.drivenext.ui.lessor.AddCarStep1Fragment
import com.example.drivenext.ui.lessor.AddCarStep2Fragment
import com.example.drivenext.ui.lessor.AddCarPhotosFragment
import com.example.drivenext.ui.lessor.AddCarSuccessFragment

class MainActivity : AppCompatActivity() {

    private var currentTab = TAB_HOME

    private lateinit var bottomNav: LinearLayout
    private lateinit var navDivider: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val user = SupabaseModule.client.auth.currentUserOrNull()
        if (user == null) {
            val intent = Intent(this, AuthChoiceActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottomNav)
        navDivider = findViewById(R.id.navDivider)

        findViewById<LinearLayout>(R.id.tabHome).setOnClickListener {
            if (currentTab != TAB_HOME) selectTab(TAB_HOME)
        }
        findViewById<LinearLayout>(R.id.tabBookmarks).setOnClickListener {
            if (currentTab != TAB_FAVORITES) selectTab(TAB_FAVORITES)
        }
        findViewById<LinearLayout>(R.id.tabSettings).setOnClickListener {
            if (currentTab != TAB_SETTINGS) selectTab(TAB_SETTINGS)
        }

        supportFragmentManager.addOnBackStackChangedListener {
            updateBottomNavigationVisibility()
        }

        if (savedInstanceState == null) {
            val tab = when (val requestedTab = intent.getIntExtra(EXTRA_OPEN_TAB, TAB_HOME)) {
                TAB_HOME, TAB_FAVORITES, TAB_SETTINGS -> requestedTab
                else -> TAB_HOME
            }
            selectTab(tab)

            if (intent.getBooleanExtra(EXTRA_OPEN_BOOKINGS, false)) {
                openSubScreen(BookingsFragment.newInstance(showBack = true))
            }
        } else {
            currentTab = savedInstanceState.getInt(KEY_CURRENT_TAB, TAB_HOME)
            updateTabsUi()
            updateBottomNavigationVisibility()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_CURRENT_TAB, currentTab)
    }

    private fun selectTab(tab: Int) {
        currentTab = tab
        updateTabsUi()

        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)

        val fragment: Fragment = when (tab) {
            TAB_HOME -> HomeFragment()
            TAB_FAVORITES -> FavoritesFragment()
            TAB_SETTINGS -> SettingsFragment()
            else -> HomeFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()

        setBottomNavigationVisible(true)
    }

    fun openSubScreen(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun updateBottomNavigationVisibility() {
        if (supportFragmentManager.backStackEntryCount == 0) {
            setBottomNavigationVisible(true)
            return
        }

        val fragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        val visible = when (fragment) {
            is BookingsFragment -> false
            is BookingDetailsFragment -> false
            is CheckoutFragment -> false
            is BecomeLessorFragment -> false
            is AddCarStep1Fragment -> false
            is AddCarStep2Fragment -> false
            is AddCarPhotosFragment -> false
            is AddCarSuccessFragment -> false
            is ProfileFragment -> true
            is CarDetailsFragment -> true
            is SearchResultsFragment -> true
            else -> true
        }
        setBottomNavigationVisible(visible)
    }

    private fun updateTabsUi() {
        styleTab(
            findViewById(R.id.ivTabHome),
            selected = currentTab == TAB_HOME,
            activeIcon = R.drawable.ic_nav_home_filled,
            inactiveIcon = R.drawable.ic_nav_home_outlined
        )
        styleTab(
            findViewById(R.id.ivTabBookmarks),
            selected = currentTab == TAB_FAVORITES,
            activeIcon = R.drawable.ic_nav_bookmark_filled,
            inactiveIcon = R.drawable.ic_nav_bookmark_outlined
        )
        styleTab(
            findViewById(R.id.ivTabSettings),
            selected = currentTab == TAB_SETTINGS,
            activeIcon = R.drawable.ic_nav_settings_filled,
            inactiveIcon = R.drawable.ic_nav_settings_outlined
        )
    }

    private fun styleTab(
        icon: ImageView,
        selected: Boolean,
        activeIcon: Int,
        inactiveIcon: Int
    ) {
        if (selected) {
            icon.setImageResource(activeIcon)
        } else {
            icon.setImageResource(inactiveIcon)
        }
    }

    fun setBottomNavigationVisible(visible: Boolean) {
        val visibility = if (visible) View.VISIBLE else View.GONE
        bottomNav.visibility = visibility
        navDivider.visibility = visibility
    }

    fun openSubScreenClearStack(fragment: Fragment) {
        supportFragmentManager.popBackStackImmediate(
            null,
            FragmentManager.POP_BACK_STACK_INCLUSIVE
        )
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    fun navigateToHomeTab() {
        selectTab(TAB_HOME)
    }

    companion object {
        const val TAB_HOME = 0
        const val TAB_FAVORITES = 1
        const val TAB_SETTINGS = 2
        private const val KEY_CURRENT_TAB = "key_current_tab"
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        const val EXTRA_OPEN_BOOKINGS = "extra_open_bookings"
    }
}
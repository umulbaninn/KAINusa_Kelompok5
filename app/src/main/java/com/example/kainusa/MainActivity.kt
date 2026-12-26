package com.example.kainusa

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.viewModels
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.commit
import com.example.kainusa.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding
    val store by lazy { DemoStore(this) }
    private val booking by viewModels<BookingViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        LanguageManager.current = DemoStore(this).language
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        ViewCompat.setOnApplyWindowInsetsListener(b.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, 0)
            b.navSpacer.layoutParams.height = maxOf(bars.bottom, ime.bottom)
            b.navSpacer.requestLayout()
            insets
        }

        updateBottomNavigationLanguage()
        b.bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> resetTo(HomeFragment())
                R.id.nav_history -> resetTo(HistoryFragment())
                else -> resetTo(ProfileFragment())
            }
            true
        }

        if (!booking.started) {
            booking.started = true
            booking.loadOrders(store)
            resetTo(SplashFragment())
        }
    }

    fun open(f: Fragment) {
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.container, f)
            addToBackStack(null)
        }
    }

    fun resetTo(f: Fragment) {
        supportFragmentManager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.commit { replace(R.id.container, f) }
    }

    fun finishBooking() {
        resetTo(HomeFragment())
        open(TicketFragment())
    }

    fun back() { onBackPressedDispatcher.onBackPressed() }

    private fun updateBottomNavigationLanguage() {
        val english = store.language == "en"
        b.bottomNav.menu.findItem(R.id.nav_home).title = if (english) "Home" else "Beranda"
        b.bottomNav.menu.findItem(R.id.nav_history).title = if (english) "Tickets" else "Tiket"
        b.bottomNav.menu.findItem(R.id.nav_profile).title = if (english) "Profile" else "Profil"
    }

    override fun onResume() {
        super.onResume()
        updateBottomNavigationLanguage()
    }

    fun setNav(show: Boolean, itemId: Int) {
        b.bottomNav.visibility = if (show) View.VISIBLE else View.GONE
        if (show) b.bottomNav.menu.findItem(itemId).isChecked = true
    }
}

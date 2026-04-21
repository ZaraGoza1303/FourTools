package com.example.fourtools

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.fourtools.databinding.ActivityDashboardGuruBinding
import com.example.fourtools.fragment.GuruRequestFragment
import com.example.fourtools.fragment.GuruScanFragment
import com.example.fourtools.fragment.ProfileFragment
import com.example.fourtools.util.PreferenceHelper

class GuruActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardGuruBinding
    private var currentUserId: String = ""
    private var currentUserName: String = ""
    private var currentJurusan: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardGuruBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserData()
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )
        setupBottomNavigation()

        if (savedInstanceState == null) {
            loadFragment(GuruRequestFragment())
        }
    }

    private fun loadUserData() {
        val user = PreferenceHelper.getUser(this)
        currentUserId = user.id
        currentUserName = user.nama
        currentJurusan = user.jurisdiction
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_scan -> {
                    loadFragment(GuruScanFragment.newInstance { qrCode ->
                        Toast.makeText(this, "QR scanned: $qrCode", Toast.LENGTH_SHORT).show()
                        loadFragment(GuruRequestFragment())
                    })
                    true
                }
                R.id.nav_requests -> {
                    loadFragment(GuruRequestFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }

    fun getGuruId(): String = currentUserId
    fun getGuruName(): String = currentUserName
    fun getGuruJurusan(): String = currentJurusan
}

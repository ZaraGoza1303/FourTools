package com.example.fourtools

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.CycleInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fourtools.util.PreferenceHelper
import java.security.MessageDigest

class PinVerifyActivity : AppCompatActivity() {

    private val pinInput = StringBuilder()
    private lateinit var dots: List<View>

    // Role to navigate to after PIN verified
    private var targetRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pin_verify)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )

        targetRole = intent.getStringExtra(EXTRA_ROLE) ?: ""

        // Show user name
        val user = PreferenceHelper.getUser(this)
        findViewById<TextView>(R.id.tv_user_name).text = user.nama

        // Pin dots
        dots = listOf(
            findViewById(R.id.dot_1),
            findViewById(R.id.dot_2),
            findViewById(R.id.dot_3),
            findViewById(R.id.dot_4)
        )
        updateDots()

        // Setup numpad
        val numpadMap = mapOf(
            R.id.btn_0 to "0", R.id.btn_1 to "1", R.id.btn_2 to "2",
            R.id.btn_3 to "3", R.id.btn_4 to "4", R.id.btn_5 to "5",
            R.id.btn_6 to "6", R.id.btn_7 to "7", R.id.btn_8 to "8",
            R.id.btn_9 to "9"
        )
        numpadMap.forEach { (viewId, digit) ->
            findViewById<TextView>(viewId).setOnClickListener {
                if (pinInput.length < 4) {
                    pinInput.append(digit)
                    updateDots()
                    if (pinInput.length == 4) {
                        verifyPin()
                    }
                }
            }
        }

        // Backspace
        findViewById<ImageView>(R.id.btn_backspace).setOnClickListener {
            if (pinInput.isNotEmpty()) {
                pinInput.deleteCharAt(pinInput.length - 1)
                updateDots()
            }
        }

        // Logout / Lupa PIN
        findViewById<TextView>(R.id.btn_logout_pin).setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun verifyPin() {
        val enteredHash = hashPin(pinInput.toString())
        val user = PreferenceHelper.getUser(this)
        val storedPin = user.pin

        if (enteredHash == storedPin) {
            // PIN benar — masuk ke dashboard
            navigateToDashboard()
        } else {
            // PIN salah — shake dan reset
            setDotsError()
            Toast.makeText(this, "PIN salah, coba lagi", Toast.LENGTH_SHORT).show()
            Handler(Looper.getMainLooper()).postDelayed({
                pinInput.clear()
                updateDots()
            }, 600)
        }
    }

    private fun updateDots() {
        dots.forEachIndexed { index, dot ->
            dot.setBackgroundResource(
                if (index < pinInput.length) R.drawable.bg_pin_dot_filled
                else R.drawable.bg_pin_dot_empty
            )
        }
    }

    private fun setDotsError() {
        dots.forEach { it.setBackgroundResource(R.drawable.bg_pin_dot_error) }
        val dotsLayout = findViewById<LinearLayout>(R.id.ll_pin_dots)
        val shake = ObjectAnimator.ofFloat(dotsLayout, "translationX", 0f, 20f, -20f, 14f, -14f, 8f, -8f, 0f)
        shake.duration = 450
        shake.interpolator = CycleInterpolator(1f)
        shake.start()
    }

    private fun navigateToDashboard() {
        val intent = when (targetRole) {
            "admin" -> Intent(this, AdminActivity::class.java)
            else -> Intent(this, KmActivity::class.java)
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun showLogoutConfirmation() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Keluar")
            .setMessage("Apakah Anda yakin ingin kembali ke halaman login?")
            .setPositiveButton("Ya, Keluar") { _, _ ->
                PreferenceHelper.logout(this)
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(pin.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Prevent going back without PIN
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Do nothing — user must enter PIN or use Keluar button
    }

    companion object {
        const val EXTRA_ROLE = "extra_role"
    }
}

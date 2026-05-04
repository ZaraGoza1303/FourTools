package com.example.fourtools

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.example.fourtools.repository.UserRepository
import com.example.fourtools.model.User
import com.example.fourtools.util.PreferenceHelper
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )

        isRemembered()

        val etNis = findViewById<TextInputEditText>(R.id.etNis)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val cbRememberMe = findViewById<CheckBox>(R.id.cbRememberMe)

        btnLogin.setOnClickListener {
            val nis = etNis.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (nis.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "NIS dan Password tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            btnLogin.text = "Loading..."

            lifecycleScope.launch {
                try {
                    val user = UserRepository.getUser(nis, pass)

                    if (user != null) {
                        saveSession(user, cbRememberMe.isChecked)

                        runOnUiThread {
                            Toast.makeText(this@LoginActivity, "Selamat Datang, ${user.nama}!", Toast.LENGTH_SHORT).show()
                            moveByRole(user.role)
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this@LoginActivity, "NIS atau Password salah!", Toast.LENGTH_SHORT).show()
                            btnLogin.isEnabled = true
                            btnLogin.text = "Login"
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this@LoginActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        btnLogin.isEnabled = true
                        btnLogin.text = "Login"
                    }
                }
            }
        }
    }

    private fun saveSession(user: User, rememberMe: Boolean) {
        PreferenceHelper.saveUser(this, user, rememberMe)
    }

    private fun moveByRole(role: String?) {
        val hasPin = PreferenceHelper.hasPin(this)
        android.util.Log.d("LoginActivity", "moveByRole: role=$role, hasPin=$hasPin")

        val intent = if (hasPin) {
            // Ada PIN — verifikasi dulu
            Intent(this, PinVerifyActivity::class.java).apply {
                putExtra(PinVerifyActivity.EXTRA_ROLE, role)
            }
        } else {
            // Tidak ada PIN — langsung masuk dashboard
            when (role) {
                "admin" -> Intent(this, AdminActivity::class.java)
                else -> Intent(this, KmActivity::class.java)
            }
        }

        startActivity(intent)
        finish()
    }

    private fun isRemembered() {
        val savedUser = PreferenceHelper.getUser(this)
        val isRememberMe = PreferenceHelper.isRemembered(this)

        if (isRememberMe && savedUser.id.isNotEmpty()) {
            moveByRole(savedUser.role)
            return
        }
    }
}
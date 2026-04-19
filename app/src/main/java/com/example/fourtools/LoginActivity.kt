package com.example.fourtools
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.example.fourtools.util.DatabaseHelper
import com.example.fourtools.model.User
import com.example.fourtools.util.PreferenceHelper

class LoginActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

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
        dbHelper = DatabaseHelper(this)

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

            val user = dbHelper.getUser(nis, pass)

            if (user != null) {
                saveSession(user, cbRememberMe.isChecked)

                Toast.makeText(this, "Selamat Datang, ${user.nama}!", Toast.LENGTH_SHORT).show()

                moveByRole(user.role)
            } else {
                Toast.makeText(this, "NIS atau Password salah!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveSession(user: User, rememberMe: Boolean) {
        PreferenceHelper.saveUser(this, user, rememberMe)
    }

    private fun moveByRole(role: String?) {
        val intent = when (role) {
            "admin" -> Intent(this, AdminActivity::class.java)
            "guru" -> Intent(this, GuruActivity::class.java)
            else -> Intent(this, KmActivity::class.java)
        }
        startActivity(intent)
        finish()
    }

    private fun isRemembered(){
        val savedUser = PreferenceHelper.getUser(this)
        val isRememberMe = PreferenceHelper.isRemembered(this)

        if (isRememberMe) {
            moveByRole(savedUser.role)
            return
        }
    }

}
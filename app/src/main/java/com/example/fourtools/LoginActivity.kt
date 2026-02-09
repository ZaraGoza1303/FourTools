package com.example.fourtools
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.example.fourtools.util.DatabaseHelper
import com.example.fourtools.model.User

class LoginActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        dbHelper = DatabaseHelper(this)

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val cbRememberMe = findViewById<CheckBox>(R.id.cbRememberMe)

        btnLogin.setOnClickListener {
            val nis = etEmail.text.toString().trim() // Di DB kamu menggunakan NIS sebagai identifier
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
        val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putBoolean("isLoggedIn", true)
            putInt("user_id", user.id)
            putString("nis", user.nis)
            putString("nama", user.nama)
            putString("role", user.role)
            putString("jurusan", user.jurusan)
            apply()
        }
    }

    private fun moveByRole(role: String?) {
        val intent = if (role == "admin") {
            Intent(this, AdminActivity::class.java)
        } else {
            Intent(this, MainActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}
package com.example.fourtools.util

import android.content.Context
import android.content.SharedPreferences
import com.example.fourtools.model.User

object PreferenceHelper {
    private const val PREF_NAME = "UserSession"
    private const val KEY_NAME = "name"
    private const val KEY_NIS = "nis"
    private const val KEY_ROLE = "role"
    private const val KEY_JURUSAN = "jurusan"

    private const val KEY_IS_LOGIN = "is_login"

    private fun getEditorPreferences(context: Context): SharedPreferences.Editor {
        val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return sharedPref.edit()
    }

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    // Fungsi Simpan Data user
    fun saveUser(context: Context, user: User, status: Boolean) {
        val editor = getEditorPreferences(context)
        editor.putString(KEY_NAME, user.nama)
        editor.putString(KEY_NIS, user.nis)
        editor.putString(KEY_ROLE, user.role)
        editor.putString(KEY_JURUSAN, user.jurusan)
        editor.putBoolean(KEY_IS_LOGIN, status)
        editor.apply()
    }

    // Fungsi Ambil Data user
    fun getUser(context: Context): User {
        val sharedPref = getPreferences(context)

        val dataUser = User(
            nama = sharedPref.getString(KEY_NAME, "") ?: "",
            nis = sharedPref.getString(KEY_NIS, "") ?: "",
            role = sharedPref.getString(KEY_ROLE, "") ?: "",
            jurusan = sharedPref.getString(KEY_JURUSAN, "") ?: ""
        )

        return dataUser
    }

    // Fungsi Logout
    fun logout(context: Context) {
        getEditorPreferences(context).clear().apply()
    }
}

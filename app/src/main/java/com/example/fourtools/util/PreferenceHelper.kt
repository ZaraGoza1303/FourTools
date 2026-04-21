package com.example.fourtools.util

import android.content.Context
import android.content.SharedPreferences
import com.example.fourtools.model.User

object PreferenceHelper {
    private const val PREF_NAME = "UserSession"
    private const val KEY_ID = "id"
    private const val KEY_NIS = "nis"
    private const val KEY_NAMA = "nama"
    private const val KEY_ROLE = "role"
    private const val KEY_JURUSAN = "jurusan"

    private const val KEY_IS_REMEMBERED = "is_remember"

    private fun getEditorPreferences(context: Context): SharedPreferences.Editor {
        val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return sharedPref.edit()
    }

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

// Fungsi Ambil Data user
    fun getUser(context: Context): User {
        val sharedPref = getPreferences(context)

        val userId = try {
            sharedPref.getString(KEY_ID, "") ?: ""
        } catch (e: ClassCastException) {
            sharedPref.getInt(KEY_ID, 0).toString()
        }

        val dataUser = User(
            id = userId,
            nama = sharedPref.getString(KEY_NAMA, "") ?: "",
            nis = sharedPref.getString(KEY_NIS, "") ?: "",
            role = sharedPref.getString(KEY_ROLE, "") ?: "",
            jurisdiction = sharedPref.getString(KEY_JURUSAN, "") ?: ""
        )

        return dataUser
    }

    // Fungsi Simpan Data user
    fun saveUser(context: Context, user: User, rememberMe: Boolean) {
        val editor = getEditorPreferences(context)
        editor.putString(KEY_ID, user.id)
        editor.putString(KEY_NAMA, user.nama)
        editor.putString(KEY_NIS, user.nis)
        editor.putString(KEY_ROLE, user.role)
        editor.putString(KEY_JURUSAN, user.jurisdiction)
        editor.putBoolean(KEY_IS_REMEMBERED, rememberMe)
        editor.apply()
    }

    // remember me
    fun isRemembered(context: Context): Boolean {
        val sharedPref = getPreferences(context)
        return sharedPref.getBoolean(KEY_IS_REMEMBERED, false)
    }
    // Fungsi Logout
    fun logout(context: Context) {
        getEditorPreferences(context).clear().apply()
    }
}

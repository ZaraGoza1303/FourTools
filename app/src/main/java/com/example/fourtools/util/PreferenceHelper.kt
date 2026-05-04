package com.example.fourtools.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.fourtools.model.User

object PreferenceHelper {
    private const val PREF_NAME = "UserSession"
    private const val KEY_ID = "id"
    private const val KEY_NIS = "nis"
    private const val KEY_NAMA = "nama"
    private const val KEY_ROLE = "role"
    private const val KEY_JURUSAN = "jurusan"
    private const val KEY_FOTO = "foto"
    private const val KEY_PIN = "pin"

    private const val KEY_IS_REMEMBERED = "is_remember"

    private fun getEditorPreferences(context: Context): SharedPreferences.Editor {
        val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return sharedPref.edit()
    }

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getUser(context: Context): User {
        val sharedPref = getPreferences(context)
        return User(
            id = sharedPref.getString(KEY_ID, "") ?: "",
            nama = sharedPref.getString(KEY_NAMA, "") ?: "",
            nis = sharedPref.getString(KEY_NIS, "") ?: "",
            role = sharedPref.getString(KEY_ROLE, "") ?: "",
            jurisdiction = sharedPref.getString(KEY_JURUSAN, "") ?: "",
            foto = sharedPref.getString(KEY_FOTO, null),
            pin = sharedPref.getString(KEY_PIN, null)
        )
    }

    fun saveUser(context: Context, user: User, rememberMe: Boolean) {
        val editor = getEditorPreferences(context)
        editor.putString(KEY_ID, user.id)
        editor.putString(KEY_NAMA, user.nama)
        editor.putString(KEY_NIS, user.nis)
        editor.putString(KEY_ROLE, user.role)
        editor.putString(KEY_JURUSAN, user.jurisdiction)
        editor.putString(KEY_FOTO, user.foto)
        editor.putString(KEY_PIN, user.pin)
        editor.putBoolean(KEY_IS_REMEMBERED, rememberMe)
        editor.apply()
    }

    fun isRemembered(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_IS_REMEMBERED, false)
    }

    fun logout(context: Context) {
        getEditorPreferences(context).clear().apply()
    }

    fun hasPin(context: Context): Boolean {
        return !getUser(context).pin.isNullOrEmpty()
    }
}

package com.example.accesoseguromvil.utilidades

import android.content.Context
import android.content.SharedPreferences
import com.example.accesoseguromvil.modelos.Usuario
import com.google.gson.Gson

class SessionManager(context: Context) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_USER = "current_user"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }

    fun saveUser(user: Usuario) {
        val userJson = gson.toJson(user)
        sharedPreferences.edit().apply {
            putString(KEY_USER, userJson)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun getCurrentUser(): Usuario? {
        val userJson = sharedPreferences.getString(KEY_USER, null)
        return if (userJson != null) {
            gson.fromJson(userJson, Usuario::class.java)
        } else {
            null
        }
    }

    fun getCurrentUserId(): Int {
        return getCurrentUser()?.id ?: 0
    }

    fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun logout() {
        sharedPreferences.edit().apply {
            remove(KEY_USER)
            putBoolean(KEY_IS_LOGGED_IN, false)
            apply()
        }
    }
}
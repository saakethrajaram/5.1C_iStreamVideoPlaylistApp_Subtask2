package com.example.istreamapp.utils

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun saveUser(userId: Int) {
        prefs.edit().putInt("userId", userId).apply()
    }

    fun getUser(): Int = prefs.getInt("userId", -1)

    fun logout() {
        prefs.edit().clear().apply()
    }
}
package com.example.opusforcefrontend.data.api

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object TokenStore {

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
    }

    var access_token: String?
        get() = prefs.getString("token", null)
        set(value) {
            prefs.edit { putString("token", value) }
        }
}
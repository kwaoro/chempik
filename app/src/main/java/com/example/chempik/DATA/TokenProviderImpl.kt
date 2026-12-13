package com.example.chempik.DATA

import android.content.Context
import com.example.netlib.TokenProvider

/**
 * Краткое описание: хранение токена авторизации в SharedPreferences.
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
class TokenProviderImpl(context: Context) : TokenProvider {
    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    override fun getToken(): String? = prefs.getString("token", null)

    fun saveToken(token: String) {
        prefs.edit().putString("token", token).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}

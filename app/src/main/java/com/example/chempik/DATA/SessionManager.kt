package com.example.chempik.DATA

import android.content.Context

/**
 * Краткое описание: управление текущей сессией пользователя (кто вошёл в приложение).
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
object SessionManager {
    private const val PREFS = "app_prefs"
    private const val KEY_USER_NAME = "user_user_name"

    fun saveUserName(context: Context, name: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_USER_NAME, name).apply()
    }

    fun getUserName(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_USER_NAME, null)

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().clear().apply()
    }
}

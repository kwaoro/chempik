package com.example.chempik.DATA

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Краткое описание: локальное хранилище зарегистрированных пользователей.
 * Позже заменяется на запросы к серверу без изменения интерфейсов.
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
data class RegisteredUser(
    val fullName: String,
    val userName: String,
    val email: String,
    val phone: String,
    val password: String
)

object UserStorage {
    private const val PREFS = "users_db"
    private const val KEY_USERS = "registered_users"
    private val gson = Gson()

    private fun readAll(context: Context): MutableList<RegisteredUser> {
        val json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_USERS, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<RegisteredUser>>() {}.type)
    }

    private fun writeAll(context: Context, users: List<RegisteredUser>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_USERS, gson.toJson(users)).apply()
    }

    fun exists(context: Context, email: String): Boolean =
        readAll(context).any { it.email.equals(email, ignoreCase = true) }

    fun find(context: Context, email: String, password: String): RegisteredUser? =
        readAll(context).firstOrNull {
            it.email.equals(email, ignoreCase = true) && it.password == password
        }

    fun add(context: Context, user: RegisteredUser) {
        val users = readAll(context)
        users.add(user)
        writeAll(context, users)
    }
}

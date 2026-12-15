package com.example.chempik.DATA.repository

import android.content.Context
import android.util.Log
import com.example.chempik.DATA.NetworkModule
import com.example.chempik.DATA.RegisteredUser
import com.example.chempik.DATA.SessionManager
import com.example.chempik.DATA.UserStorage
import com.example.chempik.DOMAIN.repository.AuthRepository

/**
 * Краткое описание: реализация AuthRepository (слой DATA).
 * Сейчас работает с локальным хранилищем, при появлении сервера — через netlib.
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
class AuthRepositoryImpl(private val context: Context) : AuthRepository {

    override fun register(
        fullName: String, userName: String, email: String, phone: String, password: String
    ): Boolean {
        if (UserStorage.exists(context, email)) {
            Log.i("[AuthRepositoryImpl]", "Регистрация отклонена: email уже занят")
            return false
        }
        UserStorage.add(
            context,
            RegisteredUser(fullName, userName, email, phone, password)
        )
        SessionManager.saveUserName(context, userName)
        return true
    }

    override fun login(email: String, password: String): Boolean {
        val user = UserStorage.find(context, email, password) ?: return false
        SessionManager.saveUserName(context, user.userName)
        return true
    }

    override fun logout() {
        SessionManager.clear(context)
        NetworkModule.tokenProvider.clear()
    }

    override fun isLoggedIn(): Boolean =
        SessionManager.getUserName(context) != null
}

package com.example.chempik.DOMAIN.repository

/**
 * Краткое описание: контракт авторизации. Презентация не знает про сеть и хранение — только эти методы.
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
interface AuthRepository {
    fun register(fullName: String, userName: String, email: String, phone: String, password: String): Boolean
    fun login(email: String, password: String): Boolean
    fun logout()
    fun isLoggedIn(): Boolean
}

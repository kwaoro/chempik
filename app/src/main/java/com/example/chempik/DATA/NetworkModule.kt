package com.example.chempik.DATA

import android.content.Context
import com.example.netlib.ApiClient
import com.example.netlib.OkHttpAdapter

/**
 * Краткое описание: единая точка создания сетевых зависимостей (DRY).
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
object NetworkModule {
    lateinit var tokenProvider: TokenProviderImpl
        private set
    lateinit var api: ApiClient
        private set

    fun init(context: Context) {
        tokenProvider = TokenProviderImpl(context)
        api = ApiClient(OkHttpAdapter(tokenProvider))
    }
}

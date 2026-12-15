package com.example.chempik

import android.app.Application
import com.example.chempik.DATA.NetworkModule

/**
 * Краткое описание: класс приложения — единая точка инициализации сетевого модуля.
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        NetworkModule.init(this)
    }
}

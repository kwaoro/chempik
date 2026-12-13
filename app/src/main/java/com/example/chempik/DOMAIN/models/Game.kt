package com.example.chempik.DOMAIN.models

/**
 * Краткое описание: доменная модель игры.
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
data class Game(
    val id: String,
    val name: String,
    val category: String,     // Image / Circle
    val price: String,
    val status: String,       // upcoming / finished
    val startTime: String,
    val endTime: String,
    val hostName: String?
)

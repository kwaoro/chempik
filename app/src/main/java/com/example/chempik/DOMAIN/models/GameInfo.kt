package com.example.chempik.DOMAIN.models

/**
 * Краткое описание: доменная модель информации об игре.
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
data class GameInfo(
    val game: Game,
    val playerNames: List<String>,
    val hasOpponent: Boolean
)

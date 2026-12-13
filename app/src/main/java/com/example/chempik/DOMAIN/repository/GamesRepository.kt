package com.example.chempik.DOMAIN.repository

import com.example.chempik.DOMAIN.models.Game
import com.example.chempik.DOMAIN.models.GameInfo

/**
 * Краткое описание: контракт доступа к играм. Презентация зависит только от этого интерфейса.
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
interface GamesRepository {
    fun getGames(): List<Game>
    fun getGameInfo(id: String): GameInfo
    fun createGame(game: Game): Game
    fun joinGame(id: String): Boolean
}

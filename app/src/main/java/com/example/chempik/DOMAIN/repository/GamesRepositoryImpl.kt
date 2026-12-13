package com.example.chempik.DATA.repository

import android.util.Log
import com.example.chempik.DOMAIN.models.Game
import com.example.chempik.DOMAIN.models.GameInfo
import com.example.chempik.DOMAIN.repository.GamesRepository
import com.example.netlib.ApiClient
import com.example.netlib.NetworkResult
import com.example.netlib.dto.GameDto
import com.example.netlib.dto.GameInfoDto

/**
 * Краткое описание: реализация GamesRepository через сетевую библиотеку netlib (слой DATA).
 * Маппит DTO в доменные модели, скрывает от презентации детали сети.
 * Дата создания: 14-12-2026
 * Автор создания: участник №X
 */
class GamesRepositoryImpl(private val api: ApiClient) : GamesRepository {

    override fun getGames(): List<Game> =
        when (val r = api.getGames()) {
            is NetworkResult.Success -> r.data.map { it.toDomain() }
            is NetworkResult.Failure -> {
                Log.e("[GamesRepositoryImpl]", "Ошибка — список игр: ${r.error.message}")
                emptyList()
            }
        }

    override fun getGameInfo(id: String): GameInfo =
        when (val r = api.getGameInfo(id)) {
            is NetworkResult.Success -> r.data.toDomain()
            is NetworkResult.Failure -> {
                Log.e("[GamesRepositoryImpl]", "Ошибка — информация об игре: ${r.error.message}")
                GameInfo(emptyListGame(), emptyList(), false)
            }
        }

    override fun createGame(game: Game): Game =
        when (val r = api.createGame(game.name, game.category, game.price, game.startTime, game.endTime)) {
            is NetworkResult.Success -> r.data.toDomain()
            is NetworkResult.Failure -> {
                Log.e("[GamesRepositoryImpl]", "Ошибка — создание игры: ${r.error.message}")
                game
            }
        }

    override fun joinGame(id: String): Boolean =
        when (val r = api.joinGame(id)) {
            is NetworkResult.Success -> true
            is NetworkResult.Failure -> {
                Log.e("[GamesRepositoryImpl]", "Ошибка — подключение к игре: ${r.error.message}")
                false
            }
        }

    private fun emptyListGame() = Game("", "", "", "", "", "", "", null)
}

// Мапперы: DTO библиотеки → доменные модели приложения
private fun GameDto.toDomain(): Game = Game(
    id = id,
    name = name,
    category = category,
    price = price,
    status = status,
    startTime = startTime,
    endTime = endTime,
    hostName = host?.name
)

private fun GameInfoDto.toDomain(): GameInfo = GameInfo(
    game = game.toDomain(),
    playerNames = players.map { it.name },
    hasOpponent = hasOpponent
)

package com.example.gamestoreapp.data

import androidx.lifecycle.LiveData

class GameRepository(private val gameDao: GameDao) {

    val allGames: LiveData<List<Game>> = gameDao.getAllGames()

    fun getGameById(gameId: Long): LiveData<Game?> {
        return gameDao.getGameById(gameId)
    }

    suspend fun addGame(game: Game): Long {
        return gameDao.insertGame(game)
    }

    suspend fun updateGame(game: Game) {
        gameDao.updateGame(game)
    }

    suspend fun deleteGame(game: Game) {
        gameDao.deleteGame(game)
    }

    suspend fun deleteAllGames() {
        gameDao.deleteAllGames()
    }
}
package com.example.gamestoreapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.gamestoreapp.data.AppDatabase
import com.example.gamestoreapp.data.Game
import com.example.gamestoreapp.data.GameRepository
import com.example.gamestoreapp.data.User
import com.example.gamestoreapp.data.UserRepository
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository: UserRepository
    private val gameRepository: GameRepository

    val allGames: LiveData<List<Game>>

    companion object {
        val currentUser = MutableLiveData<User?>()
    }

    init {
        val userDao = AppDatabase.getDatabase(application).userDao()
        val gameDao = AppDatabase.getDatabase(application).gameDao()
        userRepository = UserRepository(userDao)
        gameRepository = GameRepository(gameDao)
        allGames = gameRepository.allGames

        // Create default admin user
        viewModelScope.launch {
            createDefaultAdmin()
        }
    }

    private suspend fun createDefaultAdmin() {
        val existingAdmin = userRepository.getUserByUsername("admin")
        if (existingAdmin.value == null) {
            val adminUser = User(
                username = "admin",
                email = "admin@gamestore.com",
                password = "admin123",
                role = "admin"
            )
            userRepository.register(adminUser)
        }
    }

    // User functions
    fun login(username: String, password: String): LiveData<User?> {
        return userRepository.login(username, password)
    }

    fun register(user: User) = viewModelScope.launch {
        userRepository.register(user)
    }

    fun getUserById(id: Long): LiveData<User?> {
        return userRepository.getUserById(id)
    }

    fun logout() {
        currentUser.value = null
    }

    // Game functions
    fun addGame(game: Game) = viewModelScope.launch {
        gameRepository.addGame(game)
    }

    fun updateGame(game: Game) = viewModelScope.launch {
        gameRepository.updateGame(game)
    }

    fun deleteGame(game: Game) = viewModelScope.launch {
        gameRepository.deleteGame(game)
    }

    fun getGameById(gameId: Long): LiveData<Game?> {
        return gameRepository.getGameById(gameId)
    }

    fun isAdmin(): Boolean {
        return currentUser.value?.role == "admin"
    }
}
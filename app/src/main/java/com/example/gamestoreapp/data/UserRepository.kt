package com.example.gamestoreapp.data

import androidx.lifecycle.LiveData

class UserRepository(private val userDao: UserDao) {

    fun login(username: String, password: String): LiveData<User?> {
        return userDao.login(username, password)
    }

    fun getUserByUsername(username: String): LiveData<User?> {
        return userDao.getUserByUsername(username)
    }

    fun getUserById(id: Long): LiveData<User?> {
        return userDao.getUserById(id)
    }

    suspend fun register(user: User): Long {
        return userDao.insertUser(user)
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }

    suspend fun deleteUser(userId: Long) {
        userDao.deleteUser(userId)
    }

    suspend fun deleteAllUsers() {
        userDao.deleteAllUsers()
    }
}
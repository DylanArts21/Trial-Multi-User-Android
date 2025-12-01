package com.example.gamestoreapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class Game(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val genre: String,
    val price: Double,
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
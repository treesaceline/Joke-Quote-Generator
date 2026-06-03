package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "JOKE" or "QUOTE"
    val content: String, // The joke text (or setup) or the quote body
    val additionalContent: String? = null, // The joke delivery or the quote author
    val category: String, // "Programming", "General", "Pun", "Motivational", etc.
    val timestamp: Long = System.currentTimeMillis()
)

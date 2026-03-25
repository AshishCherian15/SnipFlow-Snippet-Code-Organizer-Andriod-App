package com.example.codesnippetorganizer.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "snippets")
data class SnippetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val code: String,
    val language: String? = null,
    val tags: String? = null,
    val description: String? = null,
    val imageUri: String? = null,
    val aiExplanation: String? = null,
    val isFavorite: Boolean = false,
    val collectionId: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
)

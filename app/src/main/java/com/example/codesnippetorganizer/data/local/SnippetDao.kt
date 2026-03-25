package com.example.codesnippetorganizer.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SnippetDao {
    @Query("SELECT * FROM snippets ORDER BY timestamp DESC")
    fun getAllSnippets(): Flow<List<SnippetEntity>>

    @Query("SELECT * FROM snippets WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteSnippets(): Flow<List<SnippetEntity>>

    @Query("SELECT * FROM snippets WHERE id = :id")
    fun getSnippetById(id: Int): SnippetEntity?

    @Query("SELECT * FROM snippets WHERE title LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%'")
    fun searchSnippets(query: String): Flow<List<SnippetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSnippet(snippet: SnippetEntity)

    @Update
    fun updateSnippet(snippet: SnippetEntity)

    @Delete
    fun deleteSnippet(snippet: SnippetEntity)
}

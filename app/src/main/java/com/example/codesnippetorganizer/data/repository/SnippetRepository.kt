package com.example.codesnippetorganizer.data.repository

import com.example.codesnippetorganizer.data.local.CollectionDao
import com.example.codesnippetorganizer.data.local.CollectionEntity
import com.example.codesnippetorganizer.data.local.SnippetDao
import com.example.codesnippetorganizer.data.local.SnippetEntity
import com.example.codesnippetorganizer.data.remote.GeminiApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SnippetRepository(
    private val snippetDao: SnippetDao,
    private val collectionDao: CollectionDao,
    private val geminiApi: GeminiApi
) {
    val allSnippets: Flow<List<SnippetEntity>> = snippetDao.getAllSnippets()
    val favoriteSnippets: Flow<List<SnippetEntity>> = snippetDao.getFavoriteSnippets()
    val collections: Flow<List<CollectionEntity>> = collectionDao.getAllCollections()

    suspend fun getSnippetById(id: Int): SnippetEntity? = withContext(Dispatchers.IO) { snippetDao.getSnippetById(id) }

    fun searchSnippets(query: String): Flow<List<SnippetEntity>> = snippetDao.searchSnippets(query)

    suspend fun insertSnippet(snippet: SnippetEntity) = withContext(Dispatchers.IO) { snippetDao.insertSnippet(snippet) }
    suspend fun updateSnippet(snippet: SnippetEntity) = withContext(Dispatchers.IO) { snippetDao.updateSnippet(snippet) }
    suspend fun deleteSnippet(snippet: SnippetEntity) = withContext(Dispatchers.IO) { snippetDao.deleteSnippet(snippet) }

    suspend fun insertCollection(collection: CollectionEntity) = withContext(Dispatchers.IO) { collectionDao.insertCollection(collection) }
    suspend fun deleteCollection(collection: CollectionEntity) = withContext(Dispatchers.IO) { collectionDao.deleteCollection(collection) }
    suspend fun updateCollection(collection: CollectionEntity) = withContext(Dispatchers.IO) { collectionDao.updateCollection(collection) }

    suspend fun generateAndCacheAiExplanation(snippetId: Int) {
        val snippet = withContext(Dispatchers.IO) { snippetDao.getSnippetById(snippetId) } ?: return
        val explanation = geminiApi.getExplanation(snippet.code, snippet.language)
        updateSnippet(snippet.copy(aiExplanation = explanation))
    }
}

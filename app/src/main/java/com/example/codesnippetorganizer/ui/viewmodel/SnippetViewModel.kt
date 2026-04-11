package com.example.codesnippetorganizer.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.codesnippetorganizer.data.local.AppDatabase
import com.example.codesnippetorganizer.data.local.CollectionEntity
import com.example.codesnippetorganizer.data.local.SnippetEntity
import com.example.codesnippetorganizer.data.remote.GeminiApi
import com.example.codesnippetorganizer.data.remote.GroqApi
import com.example.codesnippetorganizer.data.repository.SnippetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class FilterMode { ALL, FAVORITES }
enum class AiProvider { GEMINI, GROQ }

class SnippetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SnippetRepository
    private val prefs = application.getSharedPreferences("code_snippet_prefs", Context.MODE_PRIVATE)

    private val _allSnippets = MutableStateFlow<List<SnippetEntity>>(emptyList())
    val allSnippets: StateFlow<List<SnippetEntity>> = _allSnippets.asStateFlow()

    private val _snippets = MutableStateFlow<List<SnippetEntity>>(emptyList())
    val snippets: StateFlow<List<SnippetEntity>> = _snippets.asStateFlow()

    private val _collections = MutableStateFlow<List<CollectionEntity>>(emptyList())
    val collections: StateFlow<List<CollectionEntity>> = _collections.asStateFlow()

    private val _currentSnippet = MutableStateFlow<SnippetEntity?>(null)
    val currentSnippet: StateFlow<SnippetEntity?> = _currentSnippet.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterMode = MutableStateFlow(FilterMode.ALL)
    val filterMode: StateFlow<FilterMode> = _filterMode.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Persisted user profile
    private val _profileName = MutableStateFlow(prefs.getString("profile_name", "Ashish") ?: "Ashish")
    val profileName: StateFlow<String> = _profileName.asStateFlow()

    private val _profileEmail = MutableStateFlow(prefs.getString("profile_email", "dev@codesnippets.com") ?: "dev@codesnippets.com")
    val profileEmail: StateFlow<String> = _profileEmail.asStateFlow()

    private val _profileImageUri = MutableStateFlow(prefs.getString("profile_image_uri", null))
    val profileImageUri: StateFlow<String?> = _profileImageUri.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(prefs.getBoolean("is_logged_in", false))
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Persisted settings
    private val _themeMode = MutableStateFlow(prefs.getString("theme_mode", "system") ?: "system")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _fontSize = MutableStateFlow(prefs.getInt("font_size", 14))
    val fontSize: StateFlow<Int> = _fontSize.asStateFlow()

    private val _showLineNumbers = MutableStateFlow(prefs.getBoolean("show_line_numbers", true))
    val showLineNumbers: StateFlow<Boolean> = _showLineNumbers.asStateFlow()

    // AI Settings - DEFAULTING TO EMPTY FOR SECURITY
    private val _aiProvider = MutableStateFlow(AiProvider.valueOf(prefs.getString("ai_provider", AiProvider.GROQ.name) ?: AiProvider.GROQ.name))
    val aiProvider: StateFlow<AiProvider> = _aiProvider.asStateFlow()

    private val _aiApiKey = MutableStateFlow(prefs.getString("ai_api_key", "") ?: "")
    val aiApiKey: StateFlow<String> = _aiApiKey.asStateFlow()

    private val geminiApi = GeminiApi()
    private val groqApi = GroqApi()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SnippetRepository(database.snippetDao(), database.collectionDao())

        viewModelScope.launch {
            repository.allSnippets.collect { list ->
                _allSnippets.value = list
                applyFilter()
            }
        }
        viewModelScope.launch {
            repository.collections.collect { list ->
                _collections.value = list
            }
        }
    }

    private fun applyFilter() {
        val query = _searchQuery.value
        val source = _allSnippets.value
        val filtered = when (_filterMode.value) {
            FilterMode.ALL -> source
            FilterMode.FAVORITES -> source.filter { it.isFavorite }
        }
        _snippets.value = if (query.isBlank()) filtered
        else filtered.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.tags?.contains(query, ignoreCase = true) == true ||
            it.language?.contains(query, ignoreCase = true) == true
        }
    }

    fun setFilterMode(mode: FilterMode) {
        _filterMode.value = mode
        applyFilter()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        applyFilter()
    }

    fun insertSnippet(snippet: SnippetEntity) {
        viewModelScope.launch { repository.insertSnippet(snippet) }
    }

    fun updateSnippet(snippet: SnippetEntity) {
        viewModelScope.launch { repository.updateSnippet(snippet) }
    }

    fun deleteSnippet(snippet: SnippetEntity) {
        viewModelScope.launch { repository.deleteSnippet(snippet) }
    }

    fun loadSnippetById(id: Int) {
        viewModelScope.launch {
            _currentSnippet.value = repository.getSnippetById(id)
        }
    }

    fun toggleFavorite(snippet: SnippetEntity) {
        viewModelScope.launch {
            val updated = snippet.copy(isFavorite = !snippet.isFavorite)
            repository.updateSnippet(updated)
            if (_currentSnippet.value?.id == updated.id) {
                _currentSnippet.value = updated
            }
        }
    }

    fun generateAiExplanation(snippetId: Int) {
        viewModelScope.launch {
            val snippet = repository.getSnippetById(snippetId) ?: return@launch
            _isAiLoading.value = true
            
            val explanation = when (_aiProvider.value) {
                AiProvider.GEMINI -> geminiApi.getExplanationWithKey(snippet.code, snippet.language, _aiApiKey.value)
                AiProvider.GROQ -> groqApi.getExplanationWithKey(snippet.code, snippet.language, _aiApiKey.value)
            }
            
            repository.updateSnippet(snippet.copy(aiExplanation = explanation))
            loadSnippetById(snippetId)
            _isAiLoading.value = false
        }
    }

    // AI Settings setters
    fun setAiProvider(provider: AiProvider) {
        _aiProvider.value = provider
        prefs.edit().putString("ai_provider", provider.name).apply()
    }

    fun setAiApiKey(key: String) {
        _aiApiKey.value = key
        prefs.edit().putString("ai_api_key", key).apply()
    }

    // Collections
    fun addCollection(name: String, description: String) {
        viewModelScope.launch {
            repository.insertCollection(CollectionEntity(name = name, description = description.ifBlank { null }))
        }
    }

    fun deleteCollection(collection: CollectionEntity) {
        viewModelScope.launch { repository.deleteCollection(collection) }
    }

    // Assign snippet to collection
    fun assignSnippetToCollection(snippetId: Int, collectionId: Int?) {
        viewModelScope.launch {
            val snippet = repository.getSnippetById(snippetId) ?: return@launch
            repository.updateSnippet(snippet.copy(collectionId = collectionId))
        }
    }

    // Get snippets for a specific collection
    fun getSnippetsForCollection(collectionId: Int): List<SnippetEntity> {
        return _allSnippets.value.filter { it.collectionId == collectionId }
    }

    // Profile - persisted to SharedPreferences
    fun updateProfile(name: String, email: String) {
        _profileName.value = name
        _profileEmail.value = email
        prefs.edit()
            .putString("profile_name", name)
            .putString("profile_email", email)
            .apply()
    }

    fun updateProfileImage(uri: String?) {
        _profileImageUri.value = uri
        prefs.edit().putString("profile_image_uri", uri).apply()
    }

    fun logout() {
        _isLoggedIn.value = false
        prefs.edit().putBoolean("is_logged_in", false).apply()
    }

    fun login(name: String, email: String) {
        _profileName.value = name
        _profileEmail.value = email
        _isLoggedIn.value = true
        prefs.edit()
            .putString("profile_name", name)
            .putString("profile_email", email)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    // Settings - persisted to SharedPreferences
    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode).apply()
    }

    fun setFontSize(size: Int) {
        _fontSize.value = size
        prefs.edit().putInt("font_size", size).apply()
    }

    fun setShowLineNumbers(show: Boolean) {
        _showLineNumbers.value = show
        prefs.edit().putBoolean("show_line_numbers", show).apply()
    }
}

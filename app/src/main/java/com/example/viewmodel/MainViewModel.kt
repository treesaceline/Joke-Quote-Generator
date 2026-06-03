package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = ContentRepository(database.favoriteDao())

    var selectedType by mutableStateOf("Joke") // "Joke" or "Quote"
        private set

    var selectedJokeCategory by mutableStateOf("Any") // "Any", "Programming", "Misc", "Pun", "Spooky"
        private set

    var isLoading by mutableStateOf(false)
        private set

    var currentContent by mutableStateOf("Fetch your first content!")
        private set

    var currentAdditional by mutableStateOf<String?>(null)
        private set

    var currentCategory by mutableStateOf("Welcome")
        private set

    var isCurrentOffline by mutableStateOf(false)
        private set

    var isCurrentFavorited by mutableStateOf(false)
        private set

    // Incremented whenever content updates to trigger transition in Composable
    var contentId by mutableStateOf(0)
        private set

    val favorites: StateFlow<List<FavoriteItem>> = repository.favoritesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        fetchNext()
    }

    fun selectType(type: String) {
        if (selectedType != type) {
            selectedType = type
            fetchNext()
        }
    }

    fun selectJokeCategory(category: String) {
        if (selectedJokeCategory != category) {
            selectedJokeCategory = category
            if (selectedType == "Joke") {
                fetchNext()
            }
        }
    }

    fun fetchNext() {
        if (isLoading) return
        isLoading = true
        viewModelScope.launch {
            val result = if (selectedType == "Joke") {
                repository.fetchJoke(selectedJokeCategory)
            } else {
                repository.fetchQuote()
            }

            when (result) {
                is FetchResult.Success -> {
                    currentContent = result.content
                    currentAdditional = result.additional
                    currentCategory = result.category
                    isCurrentOffline = result.isOffline
                    contentId++
                    checkIfCurrentIsFavorited()
                }
                is FetchResult.Error -> {
                    currentContent = "Oops, something went wrong!"
                    currentAdditional = result.message
                    currentCategory = "Error"
                    isCurrentOffline = true
                    contentId++
                }
            }
            isLoading = false
        }
    }

    fun toggleFavoriteCurrent() {
        viewModelScope.launch {
            if (isCurrentFavorited) {
                val currentItems = favorites.value
                val match = currentItems.find { it.content == currentContent }
                if (match != null) {
                    repository.removeFavorite(match)
                }
            } else {
                val newFavorite = FavoriteItem(
                    type = selectedType.uppercase(),
                    content = currentContent,
                    additionalContent = currentAdditional,
                    category = currentCategory
                )
                repository.addFavorite(newFavorite)
            }
            isCurrentFavorited = !isCurrentFavorited
        }
    }

    fun selectFavorite(item: FavoriteItem) {
        selectedType = if (item.type == "JOKE") "Joke" else "Quote"
        currentContent = item.content
        currentAdditional = item.additionalContent
        currentCategory = item.category
        isCurrentOffline = true
        contentId++
        isCurrentFavorited = true
    }

    fun removeFavorite(item: FavoriteItem) {
        viewModelScope.launch {
            repository.removeFavorite(item)
            if (item.content == currentContent) {
                isCurrentFavorited = false
            }
        }
    }

    private suspend fun checkIfCurrentIsFavorited() {
        isCurrentFavorited = repository.isFavorite(currentContent)
    }
}

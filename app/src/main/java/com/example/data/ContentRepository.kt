package com.example.data

import kotlinx.coroutines.flow.Flow
import java.io.IOException

class ContentRepository(private val favoriteDao: FavoriteDao) {

    val favoritesFlow: Flow<List<FavoriteItem>> = favoriteDao.getAllFavorites()

    suspend fun addFavorite(item: FavoriteItem) {
        favoriteDao.insertFavorite(item)
    }

    suspend fun removeFavorite(item: FavoriteItem) {
        favoriteDao.deleteFavorite(item)
    }

    suspend fun removeFavoriteById(id: Int) {
        favoriteDao.deleteFavoriteById(id)
    }

    suspend fun isFavorite(content: String): Boolean {
        return favoriteDao.isFavorite(content)
    }

    // Network & Fallback fetches
    suspend fun fetchJoke(category: String): FetchResult {
        return try {
            val response = NetworkClient.jokeApi.getJoke(category)
            if (response.error) {
                // Return offline fallback if API reported error
                FetchResult.Success(getRandomOfflineJoke(category), isOffline = true)
            } else {
                val jokeText = if (response.type == "twopart") {
                    response.setup ?: ""
                } else {
                    response.joke ?: ""
                }
                val jokeDelivery = if (response.type == "twopart") response.delivery else null
                
                FetchResult.Success(
                    content = jokeText,
                    additional = jokeDelivery,
                    category = response.category ?: category,
                    isOffline = false
                )
            }
        } catch (e: IOException) {
            FetchResult.Success(getRandomOfflineJoke(category), isOffline = true)
        } catch (e: Exception) {
            FetchResult.Success(getRandomOfflineJoke(category), isOffline = true)
        }
    }

    suspend fun fetchQuote(): FetchResult {
        return try {
            val responseList = NetworkClient.quoteApi.getRandomQuote()
            if (responseList.isNotEmpty()) {
                val quote = responseList[0]
                FetchResult.Success(
                    content = quote.q,
                    additional = quote.a,
                    category = "Inspirational",
                    isOffline = false
                )
            } else {
                FetchResult.Success(getRandomOfflineQuote(), isOffline = true)
            }
        } catch (e: IOException) {
            FetchResult.Success(getRandomOfflineQuote(), isOffline = true)
        } catch (e: Exception) {
            FetchResult.Success(getRandomOfflineQuote(), isOffline = true)
        }
    }

    // Local Fallback Collections for Offline / Graceful Degredation
    private fun getRandomOfflineJoke(category: String): OfflineContent {
        val jokes = when (category.lowercase()) {
            "programming" -> programmingJokesFallback
            "pun" -> punJokesFallback
            "spooky" -> spookyJokesFallback
            else -> generalJokesFallback
        }
        return jokes.random()
    }

    private fun getRandomOfflineQuote(): OfflineContent {
        return offlineQuotesFallback.random()
    }

    companion object {
        private val programmingJokesFallback = listOf(
            OfflineContent("Why do programmers wear glasses?", "Because they need C#!", "Programming"),
            OfflineContent("There are 10 types of people in this world...", "Those who understand binary, and those who don't.", "Programming"),
            OfflineContent("What's the object-oriented way to become wealthy?", "Inheritance.", "Programming"),
            OfflineContent("How many programmers does it take to change a light bulb?", "None, that's a hardware problem.", "Programming"),
            OfflineContent("Why did the programmer quit his job?", "Because he didn't get arrays.", "Programming"),
            OfflineContent("Java developers wear glasses because they can't C#.", null, "Programming")
        )

        private val punJokesFallback = listOf(
            OfflineContent("I told my wife she was drawing her eyebrows too high.", "She looked surprised.", "Pun"),
            OfflineContent("Why don't scientists trust atoms?", "Because they make up everything!", "Pun"),
            OfflineContent("What do you call a fake noodle?", "An impasta.", "Pun"),
            OfflineContent("Why did the scarecrow win an award?", "Because he was outstanding in his field!", "Pun"),
            OfflineContent("I'm reading a book on anti-gravity.", "I just can't put it down!", "Pun")
        )

        private val spookyJokesFallback = listOf(
            OfflineContent("Why don't skeletons fight each other?", "They don't have the guts.", "Spooky"),
            OfflineContent("What is a ghost's favorite dessert?", "I-scream!", "Spooky"),
            OfflineContent("Where does a vampire keep his money?", "In a blood bank.", "Spooky")
        )

        private val generalJokesFallback = listOf(
            OfflineContent("Why did the bicycle collapse?", "Because it was two-tired!", "General"),
            OfflineContent("What do you call a sleeping bull?", "A bulldozer.", "General"),
            OfflineContent("How does a scientist organize their space?", "They planet.", "General"),
            OfflineContent("Why don't some couples go to the gym?", "Because some relationships don't work out.", "General")
        )

        private val offlineQuotesFallback = listOf(
            OfflineContent("The only way to do great work is to love what you do.", "Steve Jobs", "Inspirational"),
            OfflineContent("Design is not just what it looks like and feels like. Design is how it works.", "Steve Jobs", "Design"),
            OfflineContent("Success is not final, failure is not fatal: it is the courage to continue that counts.", "Winston Churchill", "Inspirational"),
            OfflineContent("Simplicity is the ultimate sophistication.", "Leonardo da Vinci", "Minimalism"),
            OfflineContent("Make it simple, but significant.", "Don Draper", "Minimalism"),
            OfflineContent("First, solve the problem. Then, write the code.", "John Johnson", "Programming"),
            OfflineContent("Premature optimization is the root of all evil.", "Donald Knuth", "Programming")
        )
    }
}

data class OfflineContent(
    val content: String,
    val additional: String?,
    val category: String
)

sealed interface FetchResult {
    data class Success(
        val content: String,
        val additional: String? = null,
        val category: String,
        val isOffline: Boolean
    ) : FetchResult {
        constructor(offline: OfflineContent, isOffline: Boolean) : this(
            content = offline.content,
            additional = offline.additional,
            category = offline.category,
            isOffline = isOffline
        )
    }
    data class Error(val message: String) : FetchResult
}

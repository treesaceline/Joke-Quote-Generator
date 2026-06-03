package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class JokeResponse(
    val error: Boolean,
    val category: String?,
    val type: String?, // "single" or "twopart"
    val joke: String?, // For type = "single"
    val setup: String?, // For type = "twopart"
    val delivery: String?, // For type = "twopart"
    val id: Int?,
    val safe: Boolean?,
    val lang: String?
)

@JsonClass(generateAdapter = true)
data class QuoteResponse(
    val q: String, // the text of the quote
    val a: String, // the author of the quote
    val h: String? // html formatting
)

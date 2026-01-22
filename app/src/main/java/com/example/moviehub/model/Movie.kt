package com.example.moviehub.model

data class Movie(
    var id: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val year: Any? = null,
    val director: String = "",
    val studio: String = "",
    val trailerUrl: String = "",
    var isFavorite: Boolean = false
) {
    fun getYearAsString(): String {
        return "Year: ${year?.toString() ?: "N/A"}"
    }
}

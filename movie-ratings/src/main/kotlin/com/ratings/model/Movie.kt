package com.ratings.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "movies")
data class Movie(
    @Id val id: String,
    val title: String,
    val year: Int,
    val genre: MovieGenre,
    val ratings: MutableList<MovieRating> = mutableListOf(),
    val cast: List<Actor> = listOf()
)

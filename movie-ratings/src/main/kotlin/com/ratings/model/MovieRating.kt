package com.ratings.model

import java.util.Date

data class MovieRating(val comment: String, val rating: Int, val date: Date = Date())

package com.ratings.repositories

import com.ratings.model.Movie
import org.springframework.data.mongodb.repository.ReactiveMongoRepository

interface MovieRepository : ReactiveMongoRepository<Movie, String>

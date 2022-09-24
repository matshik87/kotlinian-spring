package com.ratings.service

import com.ratings.model.Movie
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

interface MovieService {
    fun findAll(): Flux<Movie>
    fun save(movie: Movie): Mono<Movie>
    fun findOne(id: String): Mono<Movie>
    fun rate(id: String, comment: String, rating: Int): Mono<Movie>
}
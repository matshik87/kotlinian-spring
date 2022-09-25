package com.ratings.service

import com.ratings.exception.MovieNotFoundException
import com.ratings.model.Movie
import com.ratings.model.MovieRating
import com.ratings.repositories.MovieRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@Service
class MovieServiceImpl(val movieRepository: MovieRepository) : MovieService {
    private val logger = LoggerFactory.getLogger(this::class.java)

    override fun findAll(): Flux<Movie> {
        logger.debug("Retrieving all movies")
        return movieRepository.findAll()
    }

    override fun save(movie: Movie): Mono<Movie> {
        logger.debug("Saving movie: {}", movie)
        return movieRepository.save(movie)
    }

    override fun findOne(id: String): Mono<Movie> {
        logger.debug("Retrieving movie per id: {}", id)
        return movieRepository.findById(id)
    }

    override fun rate(id: String, comment: String, rating: Int): Mono<Movie> {
        logger.debug("Rating movie identified by {} with {} - {}", id, comment, rating)
        return movieRepository.findById(id)
            .switchIfEmpty(Mono.error(MovieNotFoundException(id)))
            .flatMap { movie ->
                movieRepository.save(movie.copy(ratings = movie.ratings + MovieRating(comment, rating)))
            }
    }
}
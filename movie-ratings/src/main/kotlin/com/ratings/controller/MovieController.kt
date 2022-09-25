package com.ratings.controller

import com.ratings.model.Movie
import com.ratings.service.MovieService
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@RequestMapping("/movies")
@RestController
class MovieController(val movieService: MovieService) {
    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping
    fun getMovies(): Flux<Movie> {
        return movieService.findAll()
    }

    @GetMapping("/{id}")
    fun getMovieById(@PathVariable id: String): Mono<Movie> {
        logger.debug("Looking for movies identified by {}", id)
        return movieService.findOne(id)
    }

    @PutMapping("/{id}/rate")
    fun addRating(@PathVariable id: String, @RequestParam rating: Int, @RequestParam comment: String): Mono<Movie> {
        logger.debug("Adding {} with '{}' to movie identified by [{}]", rating, comment, id)
        return movieService.rate(id, comment, rating)
    }
}
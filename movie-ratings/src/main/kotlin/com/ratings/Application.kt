package com.ratings

import com.ratings.model.Actor
import com.ratings.model.Movie
import com.ratings.model.MovieGenre
import com.ratings.model.MovieRating
import com.ratings.service.MovieService
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Profile
import org.springframework.web.reactive.config.EnableWebFlux
import reactor.core.publisher.Mono
import java.util.*

@EnableWebFlux
@SpringBootApplication
class Application {
    @Bean
    @Profile("default")
    fun commandLineRunner(movieService: MovieService): CommandLineRunner {
        return CommandLineRunner {
            var movie: Movie = Movie(
                "",
                "Titanic",
                1999,
                MovieGenre("Romantic", "Romantic"),
                Arrays.asList(MovieRating("Good Movie", 5, Date())),
                listOf(Actor("Lionardo Dicaprio", "Jack", 1), Actor("Kate Winslet", "Rose", 2))
            );
            Mono.just(movie).subscribe({ movie -> movieService.save(movie).subscribe(); });
        };
    }
}

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}

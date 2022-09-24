package com.ratings.repositories

import com.ratings.model.User
import org.springframework.data.mongodb.repository.ReactiveMongoRepository
import reactor.core.publisher.Flux

interface UserRepository : ReactiveMongoRepository<User, String> {
    fun findByUsername(username: String): Flux<User>
}
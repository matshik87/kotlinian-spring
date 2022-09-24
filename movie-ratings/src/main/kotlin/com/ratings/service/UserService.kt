package com.ratings.service

import com.ratings.model.User
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

interface UserService {
    fun getByUserName(username: String): Flux<User>
    fun save(user: User): Mono<User>
}
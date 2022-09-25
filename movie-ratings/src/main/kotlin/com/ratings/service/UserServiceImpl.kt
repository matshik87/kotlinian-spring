package com.ratings.service

import com.ratings.model.User
import com.ratings.repositories.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@Service
class UserServiceImpl(private val repository: UserRepository) : UserService {
    private val logger = LoggerFactory.getLogger(this::class.java)

    override fun getByUserName(username: String): Flux<User> {
        logger.debug("Get user by username: {}", username)
        return repository.findByUsername(username)
    }

    override fun save(user: User): Mono<User> {
        logger.debug("Persisting user")
        return repository.save(user)
    }
}
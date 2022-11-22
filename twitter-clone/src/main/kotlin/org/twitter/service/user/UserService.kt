package org.twitter.service.user

import org.springframework.security.core.userdetails.UserDetailsService
import org.twitter.model.entities.User
import reactor.core.publisher.Mono
import java.util.*

interface UserService : UserDetailsService {
    fun save(user: User): Mono<User>

    fun getUserByScreenName(screenName: String): Mono<User>

    fun getUserById(uuid: UUID): Mono<User>
}
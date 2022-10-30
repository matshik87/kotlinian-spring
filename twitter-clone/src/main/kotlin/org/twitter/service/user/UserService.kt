package org.twitter.service.user

import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.transaction.annotation.Transactional
import org.twitter.model.entities.User
import reactor.core.publisher.Mono
import java.util.*

@Transactional(readOnly = true)
interface UserService : UserDetailsService {
    @Transactional(rollbackFor = [Exception::class])
    fun save(user: User): Mono<User>

    fun getUserByScreenName(screenName: String): Mono<User>

    fun getUserById(uuid: UUID): Mono<User>
}
package org.twitter.service.user

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.twitter.model.entities.User
import org.twitter.repository.UserRepository
import reactor.core.publisher.Mono
import reactor.core.scheduler.Scheduler
import java.util.*
import org.springframework.security.core.userdetails.User as SpringUser

@Service
@Transactional(readOnly = true)
class UserServiceImpl(
    private val userRepository: UserRepository,
    private val dbScheduler: Scheduler
) : UserService {
    private final val logger: Logger = LoggerFactory.getLogger(UserServiceImpl::class.java)

    @Transactional(rollbackFor = [Exception::class])
    override fun save(user: User): Mono<User> {
        logger.info("Persisting user")
        return Mono.fromCallable { userRepository.save(user) }
            .publishOn(dbScheduler)
    }

    override fun getUserByScreenName(screenName: String): Mono<User> {
        logger.info("Retrieving user by screen name: {}", screenName)
        return Mono.fromCallable { userRepository.findByScreenName(screenName) }
            .flatMap {
                when (it) {
                    is User -> Mono.just(it)
                    else -> Mono.empty()
                }
            }
            .publishOn(dbScheduler)
    }

    override fun getUserById(uuid: UUID): Mono<User> {
        logger.info("Retrieving user by id: {}", uuid)
        return Mono.fromCallable { userRepository.findById(uuid) }
            .map(Optional<User>::get)
            .publishOn(dbScheduler)
    }

    override fun loadUserByUsername(username: String): UserDetails {
        val user: User? = userRepository.findByScreenName(username)
        return user?.run {
            SpringUser(screenName, password, listOf(SimpleGrantedAuthority(role.toString())))
        } ?: throw UsernameNotFoundException(username)
    }
}
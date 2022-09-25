package com.ratings.service

import org.springframework.security.core.userdetails.ReactiveUserDetailsService
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import reactor.core.publisher.Mono
import reactor.core.publisher.toMono

class UserDetailsService(private val userService: UserService) /*: ReactiveUserDetailsService*/ {
    /*override fun findByUsername(username: String?): Mono<UserDetails> {
        if (username != null) {
            return userService.getByUserName(username)
                .toMono()
                .map { user -> User.withUsername(user.username).password(user.password).roles(user.role).build() }
        }
        return Mono.empty()
    }*/
}
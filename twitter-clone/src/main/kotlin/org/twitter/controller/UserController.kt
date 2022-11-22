package org.twitter.controller

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.twitter.model.entities.User
import org.twitter.service.user.UserService
import reactor.core.publisher.Mono
import java.security.Principal
import java.util.*

@RestController
@RequestMapping("/users")
class UserController(
    @Autowired
    val userService: UserService
) {
    private val logger: Logger = LoggerFactory.getLogger(UserController::class.java)

    @GetMapping("/{screenName}")
    fun getUserByScreenName(@PathVariable screenName: String): Mono<User> {
        logger.info("Retrieving user by screen name: {}", screenName)
        return userService.getUserByScreenName(screenName)
    }

    @PutMapping("/{userId}/follow")
    @ResponseStatus(HttpStatus.OK)
    fun followUser(@AuthenticationPrincipal principal: Principal, @PathVariable userId: String) {
        val principalName = principal.name
        logger.info("User {} wants to follow {}", principalName, userId)
        val userUUID = UUID.fromString(userId)
        userService.getUserByScreenName(principalName)
            .filter { user -> !userUUID.equals(user.id) }
            .zipWith(userService.getUserById(userUUID))
            .map { tuple ->
                tuple.t2.addFollower(tuple.t1)
                tuple.t2
            }.flatMap {
                userService.save(it)
            }
            .subscribe()
    }
}
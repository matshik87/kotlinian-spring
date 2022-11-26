package org.twitter.controller

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.twitter.model.entities.Tweet
import org.twitter.service.tweet.TweetService
import org.twitter.service.user.UserService
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.security.Principal

@RestController
@RequestMapping("/tweets")
class TweetController(
    val tweetService: TweetService,
    val userService: UserService
) {
    private val logger: Logger = LoggerFactory.getLogger(TweetController::class.java)

    @PostMapping
    fun save(principal: Principal, @RequestBody tweet: Tweet): Mono<Tweet> {
        val userName = principal.name
        logger.info("[{}] Saving Tweet: {}", userName, tweet)
        return userService.getUserByScreenName(userName)
            .flatMap { user ->
                tweet.user = user
                tweetService.save(tweet)
            }
    }

    @GetMapping
    fun retrieveAll(principal: Principal): Flux<Tweet> {
        val userName = principal.name
        logger.info("Retrieving all for principal: {}", userName)
        return tweetService.getRelevantTweets(userName)
    }
}
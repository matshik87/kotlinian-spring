package org.twitter.service.tweet

import org.springframework.transaction.annotation.Transactional
import org.twitter.model.entities.Tweet
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@Transactional(readOnly = true)
interface TweetService {
    @Transactional(rollbackFor = [Exception::class])
    fun save(tweet: Tweet): Mono<Tweet>

    fun getTweets(): Flux<Tweet>

    fun getRelevantTweets(screenName: String): Flux<Tweet>
}
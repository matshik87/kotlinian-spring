package org.twitter.service.tweet

import org.twitter.model.entities.Tweet
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

interface TweetService {
    fun save(tweet: Tweet): Mono<Tweet>

    fun getTweets(): Flux<Tweet>

    fun getRelevantTweets(screenName: String): Flux<Tweet>
}
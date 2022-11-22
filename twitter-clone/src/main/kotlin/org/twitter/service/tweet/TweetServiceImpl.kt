package org.twitter.service.tweet

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.twitter.model.entities.Tweet
import org.twitter.repository.TweetRepository
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.core.scheduler.Scheduler

@Service
@Transactional(readOnly = true)
class TweetServiceImpl(
    val tweetRepository: TweetRepository,
    val dbScheduler: Scheduler
) : TweetService {
    private val logger: Logger = LoggerFactory.getLogger(TweetServiceImpl::class.java)

    @Transactional(rollbackFor = [Exception::class])
    override fun save(tweet: Tweet): Mono<Tweet> {
        logger.info("Saving tweet")
        return Mono.fromCallable { tweetRepository.save(tweet) }
            .publishOn(dbScheduler)
    }

    override fun getTweets(): Flux<Tweet> {
        logger.info("Retrieving tweets")
        return Flux.fromIterable(tweetRepository.findAll())
            .publishOn(dbScheduler)
    }

    override fun getRelevantTweets(screenName: String): Flux<Tweet> {
        logger.info("Retrieve tweets by screenName: {}", screenName)
        return Flux.fromIterable(tweetRepository.findByTweetUser(screenName, "@${screenName}"))
            .publishOn(dbScheduler)
    }
}
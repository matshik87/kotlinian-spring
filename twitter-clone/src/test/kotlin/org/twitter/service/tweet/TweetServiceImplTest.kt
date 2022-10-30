package org.twitter.service.tweet

import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.twitter.model.entities.Tweet
import org.twitter.repository.TweetRepository
import org.twitter.utils.TweetObjectMother
import org.twitter.utils.TweetObjectMother.TEST_CONTENT
import org.twitter.utils.UserObjectMother
import org.twitter.utils.UserObjectMother.TEST_SCREEN_NAME
import reactor.core.scheduler.Scheduler
import reactor.core.scheduler.Schedulers
import reactor.test.StepVerifier
import java.util.*
import java.util.concurrent.Executors

internal class TweetServiceImplTest {
    companion object {
        val TEST_UUID = UUID.randomUUID()
    }

    private val scheduler: Scheduler = Schedulers.fromExecutor(Executors.newFixedThreadPool(1))
    private val tweetRepository: TweetRepository = mock()
    private val service: TweetService = TweetServiceImpl(tweetRepository, scheduler)

    @Test
    internal fun save_onSuccess_persistedEntityIsReturned() {
        //given
        val user = UserObjectMother.generateUser()
        val tweet = TweetObjectMother.generateTweet(user, TweetObjectMother.TEST_CONTENT)
        Mockito.`when`(tweetRepository.save(Mockito.any(Tweet::class.java))).thenAnswer { answer ->
            val instance = answer.getArgument(0, Tweet::class.java)
            instance.id = TEST_UUID
            instance
        }

        //when
        val result = service.save(tweet)

        //then
        StepVerifier.create(result)
            .assertNext {
                run {
                    Assertions.assertThat(it.id)
                        .isNotNull
                        .isEqualTo(TEST_UUID)
                    Assertions.assertThat(it)
                        .matches() {
                            Assertions.assertThat(it.timestamp)
                                .isNotNull()
                                .isEqualTo(tweet.timestamp)
                            Assertions.assertThat(it.content)
                                .isNotNull()
                                .isEqualTo(tweet.content)
                            Assertions.assertThat(it.user)
                                .isNotNull()
                                .isEqualTo(tweet.user)
                            true
                        }
                }
            }
            .verifyComplete()
    }

    @Test
    internal fun save_onFailure_errorMonoIsReturned() {
        //given
        val user = UserObjectMother.generateUser()
        val tweet = TweetObjectMother.generateTweet(user, TweetObjectMother.TEST_CONTENT)
        val errorMessage = "sth failed"
        Mockito.`when`(tweetRepository.save(Mockito.any(Tweet::class.java))).thenThrow(RuntimeException(errorMessage))

        //when
        val result = service.save(tweet)

        //then
        StepVerifier.create(result)
            .expectErrorMatches {
                Assertions.assertThat(it)
                    .isNotNull()
                    .hasMessage(errorMessage)
                true
            }

            .verify()
    }

    @Test
    internal fun getTweets_noTweets_emptyFluxIsReturned() {
        //given
        Mockito.`when`(tweetRepository.findAll()).thenReturn(listOf())

        //when
        val result = service.getTweets()

        //then
        StepVerifier.create(result)
            .expectNextCount(0)
            .verifyComplete()
    }

    @Test
    internal fun getTweets_tweetsExists_fluxWithTweetsIsReturned() {
        //given
        val count = 5
        val expected = multipleTweets(count)
        Mockito.`when`(tweetRepository.findAll()).thenReturn(expected)

        //when
        val result = service.getTweets()

        //then
        val step = StepVerifier.create(result)
        (0 until count).forEach { step.expectNextMatches { it in expected } }
        step.verifyComplete()
    }

    @Test
    internal fun getRelevantTweets_noTweets_emptyFluxIsReturned() {
        //given
        Mockito.`when`(tweetRepository.findByTweetUser(eq(TEST_SCREEN_NAME), eq("@${TEST_SCREEN_NAME}")))
            .thenReturn(listOf())

        //when
        val result = service.getRelevantTweets(TEST_SCREEN_NAME)

        //then
        StepVerifier.create(result)
            .expectComplete()
    }

    @Test
    internal fun getRelevantTweets_tweetsExist_populatedFluxIsReturned() {
        //given
        val count = 10
        val expected = multipleTweets(count)
        Mockito.`when`(tweetRepository.findByTweetUser(eq(TEST_SCREEN_NAME), eq("@${TEST_SCREEN_NAME}")))
            .thenReturn(expected)

        //when
        val result = service.getRelevantTweets(TEST_SCREEN_NAME)

        //then
        val step = StepVerifier.create(result)
        (0 until count).forEach { step.expectNextMatches { it in expected } }
        step.expectComplete()
    }

    private fun multipleTweets(count: Int): List<Tweet> {
        val user = UserObjectMother.generateUser()
        return (0 until count).map { TweetObjectMother.generateTweet(user, "${TEST_CONTENT}-${it}") }
            .toList()
    }
}
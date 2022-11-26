package org.twitter.repository

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import org.twitter.config.DatabaseConfig
import org.twitter.model.entities.Tweet
import org.twitter.utils.TweetObjectMother
import org.twitter.utils.TweetObjectMother.TEST_CONTENT
import org.twitter.utils.TweetObjectMother.generateUser
import org.twitter.utils.UserObjectMother.TEST_SCREEN_NAME
import java.time.Instant
import java.util.*


@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableAutoConfiguration(exclude = [ReactiveSecurityAutoConfiguration::class, SecurityAutoConfiguration::class])
class TweetRepositoryTest : DatabaseConfig() {

    @Autowired
    private lateinit var tweetRepository: TweetRepository

    @Autowired
    private lateinit var userRepository: UserRepository


    @BeforeEach
    fun beforeAll() {
        userRepository.deleteAll()
        tweetRepository.deleteAll()
    }

    @Test
    internal fun findAll_noTweets_returnEmptyIterable() {
        assertThat(tweetRepository.findAll())
            .isEmpty()
    }

    @Test
    internal fun save_newUser_entityWasPersisted() {
        //given
        val now = Instant.now()
        val tweet = generateTweet()

        //when
        val result = tweetRepository.save(tweet)

        //then
        assertThat(result)
            .isNotNull
            .matches { entity ->
                assertThat(entity.id).isNotNull
                assertThat(entity.user).isEqualTo(tweet.user)
                assertThat(entity.content).isEqualTo(tweet.content)
                assertThat(entity.timestamp)
                    .isNotNull
                    .isAfter(now)
                true
            }
    }

    @Test
    internal fun findById_existingEntity_entityWasObtained() {
        //given
        val now = Instant.now()
        val tweet = generateTweet()
        val id = tweetRepository.save(tweet).id ?: UUID.randomUUID()

        //when
        val result = tweetRepository.findById(id)

        //then
        assertThat(result)
            .isNotEmpty
            .get()
            .matches { entity ->
                assertThat(entity.id).isNotNull
                assertThat(entity.user).isEqualTo(tweet.user)
                assertThat(entity.content).isEqualTo(tweet.content)
                assertThat(entity.timestamp)
                    .isNotNull
                    .isAfter(now)
                true
            }
    }

    @Test
    internal fun findByTweetUser_noMatches_emptyListIsReturned() {
        //given
        val screenName = "screen name"
        val mentionedContent = "mentioned"

        //when
        val result = tweetRepository.findByTweetUser(screenName, mentionedContent)

        //then
        assertThat(result)
            .isEmpty()
    }

    @Test
    internal fun findByTweetUser_matchByScreenName_nonEmptyResult() {
        //given
        val screenName = "@JoeDoe"
        val mentionedContent = "mentioned"
        val tweet = tweetRepository.save(generateTweet(screenName))

        //when
        val result = tweetRepository.findByTweetUser(screenName, mentionedContent)

        //then
        assertThat(result)
            .isNotEmpty
            .contains(tweet);
    }

    @Test
    internal fun findByTweetUser_matchByContentMatch_nonEmptyResult() {
        //given
        val screenName = "@JoeDoe"
        val mentionedContent = "hey Joe!"
        val tweetContent = "I was passing by so $mentionedContent was said when he was seen"
        val tweet = tweetRepository.save(generateTweet(screenName = screenName, content = tweetContent))

        //when
        val result = tweetRepository.findByTweetUser(TEST_SCREEN_NAME, mentionedContent)

        //then
        assertThat(result)
            .isNotEmpty
            .contains(tweet);
    }

    @Test
    internal fun findByTweetUser_matchByBothScreenNameAndContentMatch_nonEmptyResult() {
        //given
        val screenName = "@JoeDoe"
        val mentionedContent = "hey Joe!"
        val tweetContent = "I was passing by so $mentionedContent was said when he was seen"
        val tweet = tweetRepository.save(generateTweet(screenName = screenName, content = tweetContent))

        //when
        val result = tweetRepository.findByTweetUser(screenName, mentionedContent)

        //then
        assertThat(result)
            .isNotEmpty
            .contains(tweet);
    }

    fun generateTweet(): Tweet {
        val user = userRepository.save(generateUser())
        return TweetObjectMother.generateTweet(user, TEST_CONTENT)
    }

    fun generateTweet(screenName: String, content: String = TEST_CONTENT): Tweet {
        val user = userRepository.save(generateUser(screenName = screenName))
        return TweetObjectMother.generateTweet(user, content)
    }


}
package org.twitter.controller

import com.fasterxml.jackson.databind.ObjectMapper
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentCaptor
import org.mockito.Captor
import org.mockito.Mockito
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.context.support.WithSecurityContextTestExecutionListener
import org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.springframework.test.web.reactive.server.WebTestClient
import org.twitter.model.entities.Tweet
import org.twitter.model.entities.User
import org.twitter.repository.TweetRepository
import org.twitter.repository.UserRepository
import org.twitter.service.tweet.TweetService
import org.twitter.service.user.UserService
import org.twitter.utils.TweetObjectMother
import org.twitter.utils.UserObjectMother
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.test.StepVerifier
import java.util.*
import org.mockito.kotlin.any as kotlinAny

@ExtendWith(SpringExtension::class)
@WebFluxTest(
    controllers = [TweetController::class]/*, excludeAutoConfiguration = [ReactiveSecurityAutoConfiguration::class]*/
)
@Import(TweetController::class)
internal class TweetControllerTest(
    @Autowired val webClient: WebTestClient,
    @Autowired val objectMapper: ObjectMapper
) : WithSecurityContextTestExecutionListener() {
    companion object {
        const val TEST_USER = "test-user"
        const val ROOT_PATH_URL = "/tweets"
    }

    @MockBean
    lateinit var userRepository: UserRepository

    @MockBean
    lateinit var tweetRepository: TweetRepository

    @MockBean
    lateinit var userService: UserService

    @MockBean
    lateinit var tweetService: TweetService

    @Captor
    lateinit var userCaptor: ArgumentCaptor<User>

    @WithMockUser(username = TEST_USER)
    @Test
    internal fun retrieveAll_noTweetsForUser_emptyFluxIsReturned() {
        Mockito.`when`(tweetService.getRelevantTweets(TEST_USER)).thenReturn(Flux.empty())

        val responseBody = webClient.get().uri(ROOT_PATH_URL)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .returnResult(Tweet::class.java)
            .responseBody

        StepVerifier.create(responseBody)
            .verifyComplete()
        verify(tweetService).getRelevantTweets(TEST_USER)
    }

    @WithMockUser(username = TEST_USER)
    @Test
    internal fun retrieveAll_tweetsFoundForUser_fluxIsReturned() {
        val user = UserObjectMother.generateUser(TEST_USER)
        val tweets = TweetObjectMother.generateTweets(user, 5)
        Mockito.`when`(tweetService.getRelevantTweets(TEST_USER)).thenReturn(Flux.fromIterable(tweets))

        val responseBody = webClient.get().uri(ROOT_PATH_URL)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .returnResult(Tweet::class.java)
            .responseBody

        StepVerifier.create(responseBody)
            .expectNextSequence(tweets)
            .verifyComplete()
        verify(tweetService).getRelevantTweets(TEST_USER)
    }

    @WithMockUser(username = TEST_USER)
    @Test
    internal fun save_noUserInstance_emptyMonoIsReturned() {
        val tweet = TweetObjectMother.generateTweet("tweet")
        Mockito.`when`(userService.getUserByScreenName(TEST_USER)).thenReturn(Mono.empty())

        val responseBody = webClient.mutateWith(SecurityMockServerConfigurers.csrf())
            .post()
            .uri(ROOT_PATH_URL)
            .body(Mono.just(tweet), Tweet::class.java)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .returnResult(Tweet::class.java)
            .responseBody

        StepVerifier.create(responseBody)
            .verifyComplete()
        verify(tweetService, never()).save(kotlinAny())
    }

    @WithMockUser(username = TEST_USER)
    @Test
    internal fun save_userFound_monoWithTweetIsReturned() {
        val tweet = TweetObjectMother.generateTweet("tweet")
        val user = UserObjectMother.generateUser()
        val tweetId = UUID.randomUUID()
        Mockito.`when`(userService.getUserByScreenName(TEST_USER)).thenReturn(Mono.just(user))
        Mockito.`when`(tweetService.save(kotlinAny())).thenAnswer {
            val arg = it.getArgument(0, Tweet::class.java)
            arg.id = tweetId
            Mono.just(arg)
        }

        val responseBody = webClient.mutateWith(SecurityMockServerConfigurers.csrf())
            .post()
            .uri(ROOT_PATH_URL)
            .body(Mono.just(tweet), Tweet::class.java)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .returnResult(Tweet::class.java)
            .responseBody

        StepVerifier.create(responseBody)
            .expectNextCount(1)
            .verifyComplete()
        verify(tweetService).save(org.mockito.kotlin.check {
            Assertions.assertThat(it)
                .isNotNull
                .extracting(Tweet::id, Tweet::user, Tweet::content)
                .contains(tweetId, user, tweet.content)
        })
    }
}
package org.twitter.controller

import com.fasterxml.jackson.databind.ObjectMapper
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentCaptor
import org.mockito.Captor
import org.mockito.Mockito.`when`
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.context.support.WithSecurityContextTestExecutionListener
import org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.csrf
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.springframework.test.web.reactive.server.WebTestClient
import org.twitter.model.entities.User
import org.twitter.repository.TweetRepository
import org.twitter.repository.UserRepository
import org.twitter.service.user.UserService
import org.twitter.utils.UserObjectMother
import reactor.core.publisher.Mono
import java.util.*


@ExtendWith(SpringExtension::class)
@WebFluxTest(
    controllers = [UserController::class]/*, excludeAutoConfiguration = [ReactiveSecurityAutoConfiguration::class]*/
)
@Import(UserController::class)
internal class UserControllerTest(
    @Autowired val webClient: WebTestClient,
    @Autowired val objectMapper: ObjectMapper
) : WithSecurityContextTestExecutionListener() {
    companion object {
        const val TEST_USER = "test-user"
        const val ROOT_PATH_URL = "/users"
        const val GET_USERNAME_PATH_URL = "${ROOT_PATH_URL}/{screenName}"
        const val FOLLOW_USERNAME_PATH_URL = "${ROOT_PATH_URL}/{userId}/follow"
    }

    @MockBean
    lateinit var userRepository: UserRepository

    @MockBean
    lateinit var tweetRepository: TweetRepository

    @MockBean
    lateinit var userService: UserService

    @Captor
    lateinit var userCaptor: ArgumentCaptor<User>

    @WithMockUser(username = TEST_USER)
    @Test
    internal fun getUserByScreenName_userWasNotFound_emptyIsReturned() {
        `when`(userService.getUserByScreenName(TEST_USER)).thenReturn(Mono.empty())

        webClient.get().uri(GET_USERNAME_PATH_URL, TEST_USER)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody().isEmpty

        verify(userService).getUserByScreenName(TEST_USER)
    }

    @WithMockUser(username = TEST_USER)
    @Test
    internal fun getUserByScreenName_userWasFound_userIsReturned() {
        val userId = UUID.randomUUID()
        val user = UserObjectMother.generateUser(userId)
        `when`(userService.getUserByScreenName(TEST_USER)).thenReturn(Mono.just(user))

        webClient.get().uri(GET_USERNAME_PATH_URL, TEST_USER)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .json(objectMapper.writeValueAsString(user))

        verify(userService).getUserByScreenName(TEST_USER)
    }

    @WithMockUser(username = TEST_USER)
    @Test
    internal fun followUser_followedUserDoesNotExist_followshipIsNotSet() {
        val userId = UUID.randomUUID()
        val user = UserObjectMother.generateUser(userId)
        val followedUserId = UUID.randomUUID()
        `when`(userService.getUserByScreenName(TEST_USER)).thenReturn(Mono.just(user))
        `when`(userService.getUserById(followedUserId)).thenReturn(Mono.empty())

        webClient.mutateWith(csrf())
            .put().uri(FOLLOW_USERNAME_PATH_URL, followedUserId)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .isEmpty

        verify(userService).getUserByScreenName(TEST_USER)
        verify(userService).getUserById(followedUserId)
        verify(userService, never()).save(anyOrNull())
    }

    @WithMockUser(username = TEST_USER)
    @Test
    internal fun followUser_followedUserExists_followshipIsSet() {
        val userId = UUID.randomUUID()
        val user = UserObjectMother.generateUser(userId)
        val followedUserId = UUID.randomUUID()
        val toBeFollowed = UserObjectMother.generateUser(followedUserId)
        `when`(userService.getUserByScreenName(TEST_USER)).thenReturn(Mono.just(user))
        `when`(userService.getUserById(followedUserId)).thenReturn(Mono.just(toBeFollowed))
        `when`(userService.save(org.mockito.kotlin.any())).thenAnswer { answer -> Mono.just(answer.getArgument<User>(0)) }

        webClient.mutateWith(csrf())
            .put().uri(FOLLOW_USERNAME_PATH_URL, followedUserId)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .isEmpty

        verify(userService).getUserByScreenName(TEST_USER)
        verify(userService).getUserById(followedUserId)
        verify(userService).save(org.mockito.kotlin.check {
            Assertions.assertThat(it)
                .extracting(User::following)
                .isEqualTo(setOf(user))
        })
    }

    @WithMockUser(username = TEST_USER)
    @Test
    internal fun followUser_followedUserAndFollowerIdsAreTheSame_nothingHappens() {
        val userId = UUID.randomUUID()
        val user = UserObjectMother.generateUser(userId)
        `when`(userService.getUserByScreenName(TEST_USER)).thenReturn(Mono.just(user))
        `when`(userService.getUserById(userId)).thenReturn(Mono.just(user))

        webClient.mutateWith(csrf())
            .put().uri(FOLLOW_USERNAME_PATH_URL, userId)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .isEmpty

        verify(userService).getUserByScreenName(TEST_USER)
        verify(userService).getUserById(userId)
        verify(userService, never()).save(org.mockito.kotlin.any())
    }
}
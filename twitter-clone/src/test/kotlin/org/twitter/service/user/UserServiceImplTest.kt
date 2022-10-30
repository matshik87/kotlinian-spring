package org.twitter.service.user

import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.kotlin.mock
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.twitter.model.entities.User
import org.twitter.repository.UserRepository
import org.twitter.utils.UserObjectMother
import org.twitter.utils.UserObjectMother.TEST_SCREEN_NAME
import reactor.core.scheduler.Scheduler
import reactor.core.scheduler.Schedulers
import reactor.test.StepVerifier
import java.util.*
import java.util.concurrent.Executors

internal class UserServiceImplTest {
    companion object {
        val TEST_USER_UUID = UUID.randomUUID()
        val ERROR_MESSAGE = "sth failed"
    }

    private val scheduler: Scheduler = Schedulers.fromExecutor(Executors.newFixedThreadPool(1))
    private val userRepository: UserRepository = mock()
    private val service: UserService = UserServiceImpl(userRepository, scheduler)

    @Test
    internal fun save_whenSuccessful_monoContainsIt() {
        val user = UserObjectMother.generateUser()
        Mockito.`when`(userRepository.save(Mockito.any(User::class.java))).thenAnswer {
            val instance = it.getArgument(0, User::class.java)
            instance.id = TEST_USER_UUID
            instance
        }

        val result = service.save(user)

        StepVerifier.create(result)
            .expectNextMatches {
                Assertions.assertThat(it.id)
                    .isNotNull()
                    .isEqualTo(TEST_USER_UUID)
                Assertions.assertThat(it.password).isEqualTo(user.password)
                Assertions.assertThat(it.role).isEqualTo(user.role)
                Assertions.assertThat(it.profileImage).isEqualTo(user.profileImage)
                Assertions.assertThat(it.screenName).isEqualTo(user.screenName)
                Assertions.assertThat(it.following).isEqualTo(user.following)
                true
            }
            .verifyComplete()
    }

    @Test
    internal fun save_whenFailed_errorMonoIsReturned() {
        val user = UserObjectMother.generateUser()
        Mockito.`when`(userRepository.save(Mockito.any(User::class.java))).thenThrow(RuntimeException(ERROR_MESSAGE))

        val result = service.save(user)

        StepVerifier.create(result)
            .expectErrorMessage(ERROR_MESSAGE)
            .verify()
    }

    @Test
    internal fun getUserByScreenName_userWasNotFound_emptyMonoIsReturned() {
        val result = service.getUserByScreenName(TEST_SCREEN_NAME)

        StepVerifier.create(result)
            .expectNextCount(0)
            .verifyComplete()
    }

    @Test
    internal fun getUserByScreenName_exceptionOccured_errorMonoIsReturned() {
        Mockito.`when`(userRepository.findByScreenName(TEST_SCREEN_NAME)).thenThrow(RuntimeException(ERROR_MESSAGE))

        val result = service.getUserByScreenName(TEST_SCREEN_NAME)

        StepVerifier.create(result)
            .expectErrorMessage(ERROR_MESSAGE)
            .verify()
    }

    @Test
    internal fun getUserByScreenName_userWasFound_monoIsReturned() {
        val user = UserObjectMother.generateUser()
        user.id = TEST_USER_UUID
        Mockito.`when`(userRepository.findByScreenName(TEST_SCREEN_NAME)).thenReturn(user)

        val result = service.getUserByScreenName(TEST_SCREEN_NAME)

        StepVerifier.create(result)
            .expectNextMatches { it.equals(user) }
            .verifyComplete()
    }

    @Test
    internal fun getUserById_userWasFound_monoIsReturned() {
        val user = UserObjectMother.generateUser()
        user.id = TEST_USER_UUID
        Mockito.`when`(userRepository.findById(TEST_USER_UUID)).thenReturn(Optional.of(user))

        val result = service.getUserById(TEST_USER_UUID)

        StepVerifier.create(result)
            .expectNextMatches { it.equals(user) }
            .verifyComplete()
    }

    @Test
    internal fun getUserById_userNotFound_emptyMonoIsReturned() {
        Mockito.`when`(userRepository.findById(TEST_USER_UUID)).thenReturn(Optional.empty())

        val result = service.getUserByScreenName(TEST_SCREEN_NAME)

        StepVerifier.create(result)
            .expectNextCount(0)
            .verifyComplete()
    }

    @Test
    internal fun loadUserByUsername_userWasFound_userDetailsIsReturned() {
        val user = UserObjectMother.generateUser()
        user.id = TEST_USER_UUID
        Mockito.`when`(userRepository.findByScreenName(TEST_SCREEN_NAME)).thenReturn(user)

        val result = service.loadUserByUsername(TEST_SCREEN_NAME)

        Assertions.assertThat(result)
            .isNotNull()
            .isInstanceOf(org.springframework.security.core.userdetails.UserDetails::class.java)
            .matches {
                Assertions.assertThat(it.username).isEqualTo(user.screenName)
                Assertions.assertThat(it.password).isEqualTo(user.password)
                Assertions.assertThat(it.authorities)
                    .isNotEmpty()
                    .hasOnlyElementsOfType(SimpleGrantedAuthority::class.java)
                    .matches { SimpleGrantedAuthority(user.role.toString()) in it }
                true
            }
    }

    @Test
    internal fun loadUserByUsername_userWasNotFound_exceptionIsThrown() {
        Assertions.assertThatThrownBy { service.loadUserByUsername(TEST_SCREEN_NAME) }
            .isInstanceOf(UsernameNotFoundException::class.java)
            .hasMessage(TEST_SCREEN_NAME)
    }
}
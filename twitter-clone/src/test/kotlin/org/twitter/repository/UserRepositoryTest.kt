package org.twitter.repository

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import org.twitter.config.DatabaseConfig
import org.twitter.model.entities.Role
import org.twitter.model.entities.User
import org.twitter.utils.UserObjectMother
import java.util.*


@Transactional
@SpringBootTest
class UserRepositoryTest : DatabaseConfig() {
    companion object {
        private const val TEST_SECRET = "s3cr3t"

        private const val TEST_SCREEN_NAME = "user1"
        private val TEST_ROLE = Role.USER

        private const val TEST_BIO = "long time bio"

        private const val TEST_IMAGE_PATH = "image"
    }

    @Autowired
    private lateinit var userRepository: UserRepository


    @BeforeEach
    fun beforeAll() {
        userRepository.deleteAll()
    }

    @Test
    internal fun findAll_noUsers_returnEmptyIterable() {
        assertThat(userRepository.findAll())
            .isEmpty()
    }

    @Test
    internal fun save_newUser_entityWasPersisted() {
        //given
        val user = generateUser()

        //when
        val result = userRepository.save(user)

        //then
        assertThat(result)
            .isNotNull
            .matches { entity ->
                assertThat(entity.id).isNotNull
                assertThat(entity.password).isEqualTo(user.password)
                assertThat(entity.screenName).isEqualTo(user.screenName)
                assertThat(entity.role).isEqualTo(user.role)
                assertThat(entity.bio).isEqualTo(user.bio)
                assertThat(entity.profileImage).isEqualTo(user.profileImage)
                assertThat(entity.following).isEqualTo(user.following)
                true
            }
    }

    @Test
    internal fun findById_userExistsForId_entityIsReturned() {
        //given
        val user = userRepository.save(generateUser())
        val userId: UUID = user.id ?: UUID.randomUUID()

        //when
        val result = userRepository.findById(userId)

        //then
        assertThat(result)
            .isNotNull
            .get()
            .isEqualTo(user)
    }

    @Test
    internal fun findById_userWithFollowerForId_entityIsReturned() {
        //given
        val followers = setOf(userRepository.save(generateUser("follower")))
        val user = userRepository.save(generateUserWithFollowers(followers))
        val userId: UUID = user.id ?: UUID.randomUUID()

        //when
        val result = userRepository.findById(userId)

        //then
        assertThat(result)
            .isNotNull
            .get()
            .isEqualTo(user)
    }

    @Test
    internal fun findById_userDoesNotExistForId_emptyOptionalIsReturned() {
        //given
        val userId: UUID = UUID.randomUUID()

        //when
        val result = userRepository.findById(userId)

        //then
        assertThat(result)
            .isEmpty
    }

    @Test
    internal fun findByScreenName_userWithScreenNameExists_matchingUserIsReturned() {
        //given
        val user = userRepository.save(generateUser())
        val screenName = user.screenName


        //when
        val result = userRepository.findByScreenName(screenName)

        //then
        assertThat(result)
            .isNotNull()
            .isEqualTo(user)
    }

    @Test
    internal fun findByScreenName_userWithScreenNameDoesNotExist_noResultsAreFound() {
        //given
        userRepository.save(generateUser())
        val screenName = "a screen name"

        //when
        val result = userRepository.findByScreenName(screenName)

        //then
        assertThat(result)
            .isNull()
    }

    fun generateUser(prefix: String = ""): User =
        UserObjectMother.generateUser(
            TEST_SECRET,
            TEST_SCREEN_NAME + prefix,
            TEST_ROLE,
            TEST_BIO,
            TEST_IMAGE_PATH,
            setOf()
        )

    fun generateUserWithFollowers(followers: Set<User>): User =
        UserObjectMother.generateUser(TEST_SECRET, TEST_SCREEN_NAME, TEST_ROLE, TEST_BIO, TEST_IMAGE_PATH, followers)
}
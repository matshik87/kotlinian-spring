package org.twitter.utils

import org.twitter.model.entities.Role
import org.twitter.model.entities.User

object UserObjectMother {
    const val TEST_SECRET = "s3cr3t"

    const val TEST_SCREEN_NAME = "user1"
    val TEST_ROLE = Role.USER
    const val TEST_BIO = "long time bio"
    const val TEST_IMAGE_PATH = "image"

    fun generateUser(
        password: String,
        screenName: String,
        role: Role,
        bio: String,
        profileImage: String,
        followers: Set<User>
    ): User = User(
        null,
        password,
        screenName,
        role,
        bio,
        profileImage,
        followers
    )

    fun generateUser(prefix: String = ""): User =
        generateUser(
            TEST_SECRET,
            TEST_SCREEN_NAME + prefix,
            TEST_ROLE,
            TEST_BIO,
            TEST_IMAGE_PATH,
            setOf()
        )

    fun generateUserWithFollowers(followers: Set<User>): User {
        val user = generateUser()
        followers.forEach { user.addFollower(it) }
        return user
    }
}
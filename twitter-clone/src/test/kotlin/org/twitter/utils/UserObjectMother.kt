package org.twitter.utils

import org.twitter.model.entities.Role
import org.twitter.model.entities.User
import java.util.*

object UserObjectMother {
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
}
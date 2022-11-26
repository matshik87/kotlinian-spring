package org.twitter.utils

import org.twitter.model.entities.Tweet
import org.twitter.model.entities.User
import java.sql.Timestamp
import java.time.LocalDateTime

object TweetObjectMother {
    const val TEST_CONTENT = "test tweet content"

    fun generateTweet(user: User, content: String): Tweet {
        return Tweet(null, user, content, Timestamp.valueOf(LocalDateTime.now()))
    }

    fun generateTweet(content: String): Tweet {
        return Tweet(null, null, content, Timestamp.valueOf(LocalDateTime.now()))
    }

    fun generateUser(screenName: String = UserObjectMother.TEST_SECRET, prefix: String = ""): User =
        UserObjectMother.generateUser(
            UserObjectMother.TEST_SECRET,
            screenName + prefix,
            UserObjectMother.TEST_ROLE,
            UserObjectMother.TEST_BIO,
            UserObjectMother.TEST_IMAGE_PATH,
            setOf()
        )

    fun generateTweets(user: User, size: Int = 1): List<Tweet> = (0..size)
        .map { TweetObjectMother.generateTweet(user, "${TEST_CONTENT}_${it}") }
}
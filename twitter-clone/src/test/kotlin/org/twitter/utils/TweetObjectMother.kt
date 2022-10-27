package org.twitter.utils

import org.twitter.model.entities.Tweet
import org.twitter.model.entities.User
import java.sql.Timestamp
import java.time.LocalDateTime

object TweetObjectMother {
    fun generateTweet(user: User, content: String): Tweet {
        return Tweet(null, user, content, Timestamp.valueOf(LocalDateTime.now()))
    }
}
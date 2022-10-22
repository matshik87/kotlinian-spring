package org.twitter.repository

import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.twitter.model.entities.Tweet
import java.util.*

@Repository
interface TweetRepository : CrudRepository<Tweet, UUID> {
    @Query("SELECT t FROM TweetEntity t left join fetch t.user u WHERE u.screenName = :screenName OR t.content LIKE %:mention%")
    fun findByTweetUser(@Param("screenName") screenName: String, @Param("mention") mention: String): List<Tweet>
}
package org.twitter.repository

import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.twitter.model.entities.User
import java.util.*

@Repository
interface UserRepository : CrudRepository<User, UUID> {
    @Query("SELECT u FROM UserEntity u WHERE u.screenName = :screenName")
    fun findByScreenName(@Param("screenName") screenName: String): User?
}
package org.twitter.model.entities

import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.Type
import java.io.Serializable
import java.sql.Timestamp
import java.time.LocalDateTime
import java.util.*
import javax.persistence.CascadeType
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.Id
import javax.persistence.JoinColumn
import javax.persistence.OneToOne
import javax.persistence.Table

@Entity(name = "TweetEntity")
@Table(name = "tweets", schema = "twitter")
open class Tweet : Serializable {
    @Id
    @GeneratedValue(generator = "uuid-gen")
    @GenericGenerator(name = "uuid-gen", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "tweet_id")
    open var id: UUID?

    @Column(name = "creation_time", updatable = false, nullable = false)
    open var timestamp: Timestamp

    @OneToOne(cascade = [CascadeType.ALL], orphanRemoval = true, optional = false)
    @JoinColumn(name = "user_id")
    open var user: User?

    @Column(name = "content")
    open var content: String

    constructor() : this(null, null, "", Timestamp.valueOf(LocalDateTime.now()))
    constructor(id: UUID?, user: User?, content: String, timestamp: Timestamp) {
        this.id = id
        this.user = user
        this.content = content
        this.timestamp = timestamp
    }

    override fun equals(other: Any?): Boolean {
        return when (other) {
            is Tweet -> Objects.equals(id, other.id) && Objects.equals(timestamp, other.timestamp)
                    && Objects.equals(user, other.user) && Objects.equals(content, other.content)

            else -> false
        }
    }

    override fun hashCode(): Int {
        return Objects.hash(id, timestamp, user, content)
    }
}

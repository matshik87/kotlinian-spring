package org.twitter.model

import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.Type
import java.sql.Timestamp
import java.util.*
import javax.persistence.CascadeType
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.Id
import javax.persistence.JoinColumn
import javax.persistence.OneToOne
import javax.persistence.Table

@Table(name = "tweets", schema = "twitter")
@Entity
data class Tweet(
    @Id
    @GeneratedValue(generator = "uuid_gen")
    @GenericGenerator(name = "uuid-gen", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "tweet_id") val id: UUID,
    @Column(name = "creation_time")
    @CreationTimestamp val timestamp: Timestamp,
    @OneToOne(cascade = [CascadeType.ALL], orphanRemoval = true, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    val user: User,
    @Column(name = "content")
    val content: String
)

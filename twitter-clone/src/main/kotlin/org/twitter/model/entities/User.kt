package org.twitter.model.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.Type
import java.util.*
import javax.persistence.CascadeType
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.EnumType
import javax.persistence.Enumerated
import javax.persistence.GeneratedValue
import javax.persistence.Id
import javax.persistence.JoinColumn
import javax.persistence.JoinTable
import javax.persistence.OneToMany
import javax.persistence.Table
import javax.validation.constraints.NotNull

@Entity(name = "UserEntity")
@Table(name = "users", schema = "twitter")
data class User(
    @GeneratedValue(generator = "uuid-gen")
    @GenericGenerator(name = "uuid-gen", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "user_id")
    @Id val id: UUID,
    @Column(name = "password")
    @JsonIgnore @NotNull val password: String,
    @NotNull @Column(name = "screen_name", unique = true) val screenName: String,
    @Column(name = "role")
    @NotNull @Enumerated(EnumType.STRING) val role: Role,
    @Column(name = "bio_details")
    val bio: String,
    @Column(name = "profile_image")
    val profileImage: String,
    @OneToMany(cascade = [CascadeType.ALL], orphanRemoval = true)
    @JoinTable(
        name = "user_followers",
        schema = "twitter",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "followed_user_id")]
    )
    val following: Set<User> = setOf()
)

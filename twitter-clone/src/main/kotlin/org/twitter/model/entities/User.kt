package org.twitter.model.entities

import org.hibernate.annotations.GenericGenerator
import org.hibernate.annotations.Type
import java.io.Serializable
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
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull


@Entity(name = "UserEntity")
@Table(name = "users", schema = "twitter")
open class User : Serializable {
    @GeneratedValue(generator = "uuid-gen")
    @GenericGenerator(name = "uuid-gen", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "user_id")
    @Id
    open var id: UUID?

    @Column(name = "password")
    @NotBlank
    open var password: String

    @NotBlank
    @Column(name = "screen_name", unique = true)
    open var screenName: String

    @Column(name = "role")
    @NotNull
    @Enumerated(EnumType.STRING)
    open var role: Role

    @Column(name = "bio_details")
    open var bio: String

    @Column(name = "profile_image")
    open var profileImage: String

    @OneToMany(cascade = [CascadeType.ALL], orphanRemoval = true, targetEntity = User::class)
    @JoinTable(
        name = "user_followers",
        schema = "twitter",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "followed_user_id")]
    )
    open var following: Set<User> = setOf()
        set(value) {
            value.apply { field = value }
        }

    constructor() : this(null, "", "", Role.USER, "", "", setOf())
    constructor(
        id: UUID?,
        password: String,
        screenName: String,
        role: Role,
        bio: String,
        profileImage: String,
        following: Set<User>
    ) {
        this.id = id
        this.password = password
        this.screenName = screenName
        this.role = role
        this.bio = bio
        this.profileImage = profileImage
        this.following = following
    }

    open fun addFollower(follower: User) {
        following = following + follower
    }

    open fun removeFollower(follower: User) {
        following = following - follower
    }

    override fun equals(other: Any?): Boolean {
        return when (other) {
            is User -> {
                return Objects.equals(id, other.id) && Objects.equals(password, other.password)
                        && Objects.equals(screenName, other.screenName)
                        && Objects.equals(role, other.role) && Objects.equals(bio, other.bio)
                        && Objects.equals(profileImage, other.profileImage)
                        && Objects.equals(following, other.following)
            }

            else -> false
        }
    }

    override fun hashCode(): Int {
        return Objects.hash(id, password, screenName, role, bio, profileImage, following)
    }
}

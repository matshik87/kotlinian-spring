package org.twitter.repository

import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.twitter.config.DatabaseConfig

@SpringBootTest
class UserRepositoryTest : DatabaseConfig() {
    @Autowired
    private lateinit var userRepository: UserRepository

    @Test
    internal fun name() {
        Assertions.assertThat(userRepository)
            .isNotNull
        Assertions.assertThat(userRepository.findAll())
            .isEmpty()
    }
}
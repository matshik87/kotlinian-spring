package org.twitter.config

import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MySQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@Testcontainers
abstract class DatabaseConfig {
    companion object {
        @Container
        private val container = MySQLContainer("mysql:8.0").apply {
            withUsername("username")
            withPassword("password")
            withDatabaseName("twitter")
            withReuse(true)
            start()
        }

        @JvmStatic
        @DynamicPropertySource
        private fun properties(registry: DynamicPropertyRegistry) {
            registry.add("hikari.pool.url", container::getJdbcUrl);
            registry.add("hikari.pool.username", container::getUsername);
            registry.add("hikari.pool.password", container::getPassword);

        }
    }
}
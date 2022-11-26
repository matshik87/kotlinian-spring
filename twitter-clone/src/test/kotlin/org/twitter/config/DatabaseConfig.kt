package org.twitter.config

import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MySQLContainer

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
abstract class DatabaseConfig {
    companion object {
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
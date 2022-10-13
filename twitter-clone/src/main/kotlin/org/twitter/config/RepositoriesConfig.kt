package org.twitter.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import javax.sql.DataSource

@EnableJpaRepositories
@Configuration
class RepositoriesConfig(
   private val hikariProperties: HikariPoolProperties
) {

    @Bean
    fun dataSource(): DataSource {
        val configuration = HikariConfig()
        configuration.jdbcUrl = hikariProperties.url
        configuration.username = hikariProperties.username
        configuration.password = hikariProperties.password
        configuration.driverClassName = hikariProperties.driverClassName
        configuration.schema = hikariProperties.schema
        configuration.poolName = hikariProperties.name
        configuration.maximumPoolSize = hikariProperties.size
        configuration.minimumIdle = hikariProperties.minimumIdle
        configuration.validate()
        return HikariDataSource(configuration)
    }
}
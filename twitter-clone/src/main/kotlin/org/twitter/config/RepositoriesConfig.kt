package org.twitter.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.annotation.EnableTransactionManagement
import javax.sql.DataSource

@EnableTransactionManagement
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
        configuration.poolName = hikariProperties.name
        configuration.maximumPoolSize = hikariProperties.size
        configuration.minimumIdle = hikariProperties.minimumIdle
        configuration.validate()
        return HikariDataSource(configuration)
    }
}
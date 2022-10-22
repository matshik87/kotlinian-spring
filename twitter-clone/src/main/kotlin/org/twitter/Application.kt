package org.twitter

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@EnableJpaRepositories(basePackages = ["org.twitter.repository"])
@EntityScan(basePackages = ["org.twitter.model.entities"])
@EnableConfigurationProperties
@SpringBootApplication
class Application {
}

fun main(args: Array<String>): Unit {
    runApplication<Application>(*args)
}
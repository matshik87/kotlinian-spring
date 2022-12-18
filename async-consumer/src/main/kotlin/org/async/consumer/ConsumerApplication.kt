package org.async.consumer

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class ConsumerApplication {
}

fun main(vararg args: String): Unit {
    runApplication<ConsumerApplication>(*args)
}
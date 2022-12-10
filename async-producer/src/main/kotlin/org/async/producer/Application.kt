package org.async.producer

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan

@SpringBootApplication
@ComponentScan(basePackages = ["org.async.producer"])
class Application {
}

fun main(args: Array<String>): Unit {
    runApplication<Application>(*args)
}

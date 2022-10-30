package org.twitter.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import reactor.core.scheduler.Scheduler
import reactor.core.scheduler.Schedulers
import java.util.concurrent.Executors

@Configuration
class SchedulerConfig(
    private val hikariPoolProperties: HikariPoolProperties
) {
    @Bean
    fun dbScheduler(): Scheduler =
        Schedulers.fromExecutor(Executors.newFixedThreadPool(hikariPoolProperties.minimumIdle))
}
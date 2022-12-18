package org.async.producer.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import reactor.core.scheduler.Scheduler
import reactor.core.scheduler.Schedulers

@Configuration
class FluxConfiguration {
    @Bean(destroyMethod = "dispose")
    fun customScheduler(): Scheduler  = Schedulers.newBoundedElastic(5, 10, "request-scheduler")

}
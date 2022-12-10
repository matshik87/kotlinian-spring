package org.async.producer.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull

@Component
@ConfigurationProperties(prefix = "async.kafka")
class KafkaProperties {
    @NotNull
    val consumer: TopicDetails = TopicDetails()

    @NotNull
    val producer: TopicDetails = TopicDetails()

    class TopicDetails {
        @NotBlank
        lateinit var topic: String

        @NotBlank
        lateinit var groupId: String
    }
}
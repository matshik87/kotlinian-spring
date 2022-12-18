package org.async.producer.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.ProducerFactory
import org.springframework.kafka.listener.ContainerProperties
import org.springframework.kafka.listener.KafkaMessageListenerContainer
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate

@Configuration
class KafkaConfiguration(
    val kafkaProperties: KafkaProperties, val imageProperties: ImageProperties
) {

    @Bean
    fun kafkaTemplate(
        producerFactory: ProducerFactory<String, String>, replyContainer: KafkaMessageListenerContainer<String, String>
    ): ReplyingKafkaTemplate<String, String, String> = ReplyingKafkaTemplate(producerFactory, replyContainer)

    @Bean
    fun replyContainer(
        consumerFactory: ConsumerFactory<String, String>
    ): KafkaMessageListenerContainer<String, String> {
        val containerProps = ContainerProperties(kafkaProperties.reply.topic)
        containerProps.setGroupId(kafkaProperties.reply.groupId)
        return KafkaMessageListenerContainer(consumerFactory, containerProps)
    }

}
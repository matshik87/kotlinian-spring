package org.async.producer.config

import org.quartz.JobDetail
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.ProducerFactory
import org.springframework.kafka.listener.ContainerProperties
import org.springframework.kafka.listener.KafkaMessageListenerContainer
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate
import org.springframework.scheduling.quartz.CronTriggerFactoryBean

@Configuration
class KafkaConfiguration(
    val kafkaProperties: KafkaProperties
) {

    @Value("$/{async.produce.topic}")
    lateinit var kafkaReplyTopic: String

    @Value("$/{async.produce.groupId}")
    lateinit var replyGroupId: String


    @Bean
    fun kafkaTemplate(
        producerFactory: ProducerFactory<String, String>,
        replyContainer: KafkaMessageListenerContainer<String, String>
    ): ReplyingKafkaTemplate<String, String, String> = ReplyingKafkaTemplate(producerFactory, replyContainer)

    @Bean
    fun replyContainer(
        consumerFactory: ConsumerFactory<String, String>
    ): KafkaMessageListenerContainer<String, String> {
        val containerProps = ContainerProperties(kafkaProperties.producer.topic)
        containerProps.setGroupId(kafkaProperties.producer.groupId)
        return KafkaMessageListenerContainer(consumerFactory, containerProps)
    }

    @Bean
    fun trigger(jobDetail: JobDetail, @Value("$/{images.cron}") imagesCron: String): CronTriggerFactoryBean {
        val cronTriggerBean = CronTriggerFactoryBean()
        cronTriggerBean.setCronExpression(imagesCron)
        cronTriggerBean.setJobDetail(jobDetail)
        return cronTriggerBean
    }
}
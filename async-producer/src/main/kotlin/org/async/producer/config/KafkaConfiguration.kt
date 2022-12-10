package org.async.producer.config

import org.async.producer.submitter.ScheduledImageResizeRequestSubmitter
import org.quartz.JobDetail
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.ProducerFactory
import org.springframework.kafka.listener.ContainerProperties
import org.springframework.kafka.listener.KafkaMessageListenerContainer
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate
import org.springframework.scheduling.quartz.CronTriggerFactoryBean
import org.springframework.scheduling.quartz.MethodInvokingJobDetailFactoryBean

@Configuration
class KafkaConfiguration(
    val kafkaProperties: KafkaProperties,
    val imageProperties: ImageProperties
) {

    @Bean
    fun kafkaTemplate(
        producerFactory: ProducerFactory<String, String>,
        replyContainer: KafkaMessageListenerContainer<String, String>
    ): ReplyingKafkaTemplate<String, String, String> = ReplyingKafkaTemplate(producerFactory, replyContainer)

    @Bean
    fun replyContainer(
        consumerFactory: ConsumerFactory<String, String>
    ): KafkaMessageListenerContainer<String, String> {
        val containerProps = ContainerProperties(kafkaProperties.reply.topic)
        containerProps.setGroupId(kafkaProperties.reply.groupId)
        return KafkaMessageListenerContainer(consumerFactory, containerProps)
    }

    @Bean
    fun trigger(jobDetail: JobDetail): CronTriggerFactoryBean {
        val cronTriggerBean = CronTriggerFactoryBean()
        cronTriggerBean.setCronExpression(imageProperties.cronExpression)
        cronTriggerBean.setJobDetail(jobDetail)
        return cronTriggerBean
    }

    @Bean
    fun methodInvokingJobDetailFactoryBean(scheduledImageResizeRequestSubmitter: ScheduledImageResizeRequestSubmitter): MethodInvokingJobDetailFactoryBean? {
        val methodInvokingJobDetailFactoryBean = MethodInvokingJobDetailFactoryBean()
        methodInvokingJobDetailFactoryBean.setTargetObject(scheduledImageResizeRequestSubmitter)
        methodInvokingJobDetailFactoryBean.targetMethod = "processRequest"
        return methodInvokingJobDetailFactoryBean
    }
}
package org.async.producer.config

import org.async.producer.jobs.ResizerJob
import org.async.producer.submitter.ScheduledImageResizeRequestSubmitter
import org.quartz.CronScheduleBuilder
import org.quartz.JobBuilder
import org.quartz.JobDetail
import org.quartz.Scheduler
import org.quartz.SchedulerException
import org.quartz.Trigger
import org.quartz.TriggerBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.quartz.SchedulerFactoryBean


@Configuration
class SchedulerConfiguration(
    val kafkaProperties: KafkaProperties, val imageProperties: ImageProperties
) {

    @Bean
    fun trigger(jobDetail: JobDetail): Trigger {
        return TriggerBuilder.newTrigger()
            .startNow()
            .forJob(jobDetail)
            .withSchedule(CronScheduleBuilder.cronSchedule(imageProperties.cronExpression))
            .withIdentity("image-resize-trigger")
            .withDescription("image resize request job")
            .build()
    }

    @Bean
    fun jobDetail(scheduledImageResizeRequestSubmitter: ScheduledImageResizeRequestSubmitter): JobDetail {
        return JobBuilder.newJob()
            .ofType(ResizerJob::class.java)
            .withIdentity("image-resize-request-job")
            .withDescription("Job sends request for resizing images")
            .storeDurably()
            .build()
    }

    @Bean(destroyMethod = "shutdown")
    @Throws(SchedulerException::class)
    fun scheduler(trigger: Trigger, jobDetail: JobDetail, factory: SchedulerFactoryBean): Scheduler? {
        val scheduler: Scheduler = factory.scheduler
        scheduler.scheduleJob(jobDetail, setOf(trigger), true)
        scheduler.start()
        return scheduler
    }

}
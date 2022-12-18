package org.async.producer.jobs

import org.async.producer.submitter.ScheduledImageResizeRequestSubmitter
import org.quartz.Job
import org.quartz.JobExecutionContext
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component


@Component
class ResizerJob(
    val imageResizeRequestSubmitter: ScheduledImageResizeRequestSubmitter
) : Job {
    companion object {
        val logger = LoggerFactory.getLogger(ResizerJob::class.java)
    }

    override fun execute(context: JobExecutionContext?) {
        logger.info("Starting job")
        imageResizeRequestSubmitter.processRequest()
        logger.info("Exiting job")
    }
}
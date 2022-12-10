package org.async.producer.submitter

import com.fasterxml.jackson.databind.ObjectReader
import com.fasterxml.jackson.databind.ObjectWriter
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.header.internals.RecordHeader
import org.async.modle.ImageResizeRequest
import org.async.producer.config.ImageProperties
import org.async.producer.config.KafkaProperties
import org.slf4j.LoggerFactory
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import java.io.File

@Service
class ScheduledImageResizeRequestSubmitter(
    val template: ReplyingKafkaTemplate<String, String, String>,
    val objectWriter: ObjectWriter,
    val objectReader: ObjectReader,
    val imageProperties: ImageProperties,
    val kafkaProperties: KafkaProperties
) {
    val logger = LoggerFactory.getLogger(ScheduledImageResizeRequestSubmitter::class.java)

    fun processRequest(): Unit {
        getFiles()
            .filter { it.isFile }
            .flatMap { processFile(it) }
            .subscribe({ logger.info("Result: {}", it) },
                { logger.error("File could not be processed", it) })
    }

    private fun getFiles(): Flux<File> {
        return File(imageProperties.directory)
            .listFiles()?.let {
                Flux.fromIterable(it.asIterable())
            } ?: Flux.empty()
    }

    private fun processFile(file: File): Flux<String> {
        return Flux.just(file)
            .flatMap { getResizeRequests(it) }
            .flatMap { sendRequest(it).map { it.value() } }
    }

    private fun getResizeRequests(file: File): Flux<ImageResizeRequest> =
        Flux.fromArray(imageProperties.dimensions.map {
            ImageResizeRequest(it.key, it.value, file.absolutePath)
        }.toTypedArray())


    private fun sendRequest(request: ImageResizeRequest): Flux<ConsumerRecord<String, String>> {
        val record =
            ProducerRecord<String, String>(kafkaProperties.request.topic, objectWriter.writeValueAsString(request))
        record.headers().add(RecordHeader(KafkaHeaders.REPLY_TOPIC, kafkaProperties.reply.topic.toByteArray()))
        return Flux.defer { Flux.just(template.sendAndReceive(record).get()) }
    }
}
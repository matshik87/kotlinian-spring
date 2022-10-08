package com.taxi.config.listener

import com.fasterxml.jackson.databind.ObjectMapper
import com.taxi.dto.request.TaxiBookingAcceptedEventDto
import com.taxi.enum.TaxiBookingStatus
import com.taxi.service.TaxiBookingService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.data.redis.connection.Message
import org.springframework.data.redis.connection.MessageListener
import org.springframework.stereotype.Component

@Component
class TaxiBookingAcceptedEventMessageListener(
    private val taxiService: TaxiBookingService,
    private val objectMapper: ObjectMapper
) : MessageListener {
    private val logger: Logger = LoggerFactory.getLogger(TaxiBookingAcceptedEventMessageListener::class.java)

    override fun onMessage(message: Message, pattern: ByteArray?) {
        val event = objectMapper.readValue(message.body, TaxiBookingAcceptedEventDto::class.java)
        logger.info("Event received: {}", event)
        taxiService.updateBookingStatus(event.taxiBookingId, TaxiBookingStatus.OCCUPIED)
            .doOnSuccess{
                logger.info("Taxi:{} with booking: {} was updatedd with status: {}", it.taxiId, it.taxiBookingId, it.bookingStatus)
            }
            .subscribe()
    }
}
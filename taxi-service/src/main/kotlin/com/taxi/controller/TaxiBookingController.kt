package com.taxi.controller

import com.taxi.dto.request.TaxiBookedEventDto
import com.taxi.dto.request.TaxiBookingAcceptedEventDto
import com.taxi.dto.request.TaxiBookingCancelledEventDto
import com.taxi.dto.response.TaxiBookedEventResponseDto
import com.taxi.dto.response.TaxiBookingAcceptedEventResponseDto
import com.taxi.dto.response.TaxiBookingCanceledEventResponseDto
import com.taxi.dto.response.TaxiBookingResponseDto
import com.taxi.enum.TaxiType
import com.taxi.service.TaxiBookingService
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@RequestMapping(
    "/taxibookings",
    consumes = [MediaType.APPLICATION_JSON_UTF8_VALUE],
    produces = [MediaType.APPLICATION_JSON_UTF8_VALUE]
)
@RestController
class TaxiBookingController(
    private val taxiBookingService: TaxiBookingService
) {
    private val logger = LoggerFactory.getLogger(TaxiBookingController::class.java)

    @PostMapping
    fun book(@RequestBody eventDto: TaxiBookedEventDto): Mono<TaxiBookedEventResponseDto> {
        logger.info("Booking event: {}", taxiBookingService)
        return taxiBookingService.book(taxiBookedEvent = eventDto)
            .map { TaxiBookedEventResponseDto(it.taxiBookingId) }
    }

    @PutMapping("/{taxiBookingId}/cancel")
    fun cancel(
        @PathVariable taxiBookingId: String,
        @RequestBody cancelEventDto: TaxiBookingCancelledEventDto
    ): Mono<TaxiBookingCanceledEventResponseDto> {
        logger.info("Cancelling booking: {}", taxiBookingId)
        return taxiBookingService.cancel(taxiBookingId, cancelEventDto.copy(taxiBookingId = taxiBookingId))
            .map { TaxiBookingCanceledEventResponseDto(taxiBookingId) }
    }

    @PutMapping("/{taxiBookingId}/accept")
    fun accept(
        @PathVariable taxiBookingId: String,
        @RequestBody acceptEventDto: TaxiBookingAcceptedEventDto
    ): Mono<TaxiBookingAcceptedEventResponseDto> {
        logger.info("Cancelling booking: {}", taxiBookingId)
        return taxiBookingService.accept(taxiBookingId, acceptEventDto.copy(taxiBookingId = taxiBookingId))
            .map { TaxiBookingAcceptedEventResponseDto(taxiBookingId, acceptEventDto.taxiId, it.acceptedTime) }
    }

    @GetMapping
    fun getBookings(
        @RequestParam("type") taxiType: String,
        @RequestParam("latitude") latitude: Double,
        @RequestParam("longitude") longitude: Double,
        @RequestParam("radius", required = false, defaultValue = "1") radius: Double
    ):
            Flux<TaxiBookingResponseDto> {
        val taxiTypeEnum = TaxiType.of(taxiType)
        logger.info(
            "Looking for taxis [{}] with latitude: {}, longitude: {} within radius of {} km",
            taxiType,
            latitude,
            longitude,
            radius
        )
        return taxiBookingService.getBookings(taxiTypeEnum, latitude, longitude, radius)
            .map { TaxiBookingResponseDto(it.content.name.taxiBookingId) }
    }
}
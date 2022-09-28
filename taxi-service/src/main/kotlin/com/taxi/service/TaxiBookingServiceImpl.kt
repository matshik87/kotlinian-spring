package com.taxi.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.taxi.config.RedisProperties
import com.taxi.converter.LocationToPointConverter
import com.taxi.dto.request.TaxiBookedEventDto
import com.taxi.dto.request.TaxiBookingAcceptedEventDto
import com.taxi.dto.request.TaxiBookingCancelledEventDto
import com.taxi.entity.TaxiBooking
import com.taxi.enum.TaxiBookingStatus
import com.taxi.enum.TaxiType
import com.taxi.repository.TaxiRepository
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.data.geo.Circle
import org.springframework.data.geo.Distance
import org.springframework.data.geo.GeoResult
import org.springframework.data.geo.Metrics
import org.springframework.data.geo.Point
import org.springframework.data.redis.connection.RedisGeoCommands
import org.springframework.data.redis.core.ReactiveRedisTemplate
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@Service
class TaxiBookingServiceImpl (
    val redisTemplate: RedisTemplate<String, String>,
    val redisReactiveTemplate: ReactiveRedisTemplate<String, String>,
    val repository: TaxiRepository,
    val objectMapper: ObjectMapper,
    val locationToPointConverter: LocationToPointConverter,
    val redisProperties: RedisProperties
) : TaxiBookingService {

    val logger: Logger = LoggerFactory.getLogger(this::class.java)

    override fun book(taxiBookedEvent: TaxiBookedEventDto): Mono<TaxiBooking> {
        logger.debug("Booking taxi event: {}", taxiBookedEvent)
        return repository.save(
            TaxiBooking(
                taxiBookedEvent, locationToPointConverter.convert(taxiBookedEvent.start),
                locationToPointConverter.convert(taxiBookedEvent.destination)
            )
        ).flatMap { entity ->
            when {
                entity.start != null && entity.taxiBookingId != null -> redisReactiveTemplate.opsForGeo().add(
                    getTaxiTypeBooking(taxiBookedEvent.taxiType), entity.start, entity.taxiBookingId
                ).flatMap { Mono.just(entity) }

                else -> Mono.just(entity)
            }
        }
    }

    override fun cancel(taxiBookingId: String, taxiCancelEvent: TaxiBookingCancelledEventDto): Mono<TaxiBooking> {
        logger.debug("Canceling Taxi booking: {} - event: {}", taxiBookingId, taxiCancelEvent)
        return repository.findById(taxiBookingId)
            .switchIfEmpty(Mono.error(TaxiBookingNotFoundException(taxiBookingId)))
            .map {
                logger.info("Canceling booking: {}", taxiBookingId)
                it.copy(
                    bookingStatus = TaxiBookingStatus.CANCELLED,
                    reasonToCancel = taxiCancelEvent.reason,
                    cancelTime = taxiCancelEvent.cancelDate
                )
            }.flatMap { repository.save(it) }
    }

    override fun accept(taxiBookingId: String, acceptedEvent: TaxiBookingAcceptedEventDto): Mono<TaxiBooking> {
        logger.debug("Accepting taxi booking {} - event: {}", taxiBookingId, acceptedEvent)
        return repository.findById(taxiBookingId)
            .switchIfEmpty(Mono.error(TaxiBookingNotFoundException(taxiBookingId)))
            .flatMap {
                repository.save(it.copy(taxiId = acceptedEvent.taxiId, acceptedTime = acceptedEvent.acceptedTime))
                    .doOnSuccess {
                        redisTemplate.convertAndSend(
                            redisProperties.acceptEventChannel,
                            objectMapper.writer().writeValueAsString(acceptedEvent)
                        )
                    }
            }
    }

    override fun getBookings(
        taxiType: TaxiType,
        latitude: Double,
        longitude: Double,
        radius: Double
    ): Flux<GeoResult<RedisGeoCommands.GeoLocation<String>>> {
        logger.debug(
            "Retrieving all bookings: Taxi type: {}, Latitude: {}, Longitude: {} in radius {} km",
            taxiType,
            latitude,
            longitude,
            radius
        )
        return redisReactiveTemplate.opsForGeo().radius(
            getTaxiTypeBooking(taxiType),
            Circle(Point(longitude, latitude), Distance(radius, Metrics.KILOMETERS))
        )
    }

    override fun updateBookingStatus(
        taxiBookingId: String,
        taxiBookingStatus: TaxiBookingStatus
    ): Mono<TaxiBooking> {
        logger.debug("Updating Taxi booking identified by {} with status: {}", taxiBookingId, taxiBookingStatus)
        return repository.findById(taxiBookingId)
            .switchIfEmpty(Mono.error(TaxiBookingNotFoundException(taxiBookingId)))
            .flatMap { repository.save(it.copy(bookingStatus = taxiBookingStatus)) }
    }

    override fun getTaxiBooking(taxiBookingId: String): Mono<TaxiBooking> {
        logger.debug("Obtaining taxiBooking by id: {}", taxiBookingId)
        return repository.findById(taxiBookingId)
    }
}


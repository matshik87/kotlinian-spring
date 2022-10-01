package com.taxi.service

import com.fasterxml.jackson.databind.ObjectWriter
import com.taxi.config.RedisProperties
import com.taxi.conversion.GeoPointToPointConverter
import com.taxi.conversion.LocationDtoToGeoPointConverter
import com.taxi.dto.request.TaxiBookedEventDto
import com.taxi.dto.request.TaxiBookingAcceptedEventDto
import com.taxi.dto.request.TaxiBookingCancelledEventDto
import com.taxi.entity.TaxiBooking
import com.taxi.enum.TaxiBookingStatus
import com.taxi.enum.TaxiType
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
class TaxiBookingServiceImpl(
    val redisQueueTemplate: RedisTemplate<String, String>,
    redisReactiveTemplate: ReactiveRedisTemplate<String, TaxiBooking>,
    private val objectWriter: ObjectWriter,
    val geoPointToPointConverter: GeoPointToPointConverter,
    val locationDtoToGeoPointConverter: LocationDtoToGeoPointConverter,
    val redisProperties: RedisProperties
) : TaxiBookingService {
    companion object {
        private const val BOOKING_KEY = "taxi-booking"
    }

    private val logger: Logger = LoggerFactory.getLogger(this::class.java)
    private val hashOps = redisReactiveTemplate.opsForHash<String, TaxiBooking>()
    private val geoOps = redisReactiveTemplate.opsForGeo()

    override fun book(event: TaxiBookedEventDto): Mono<TaxiBooking> {
        logger.debug("Booking taxi event: {}", event)
        val taxiBooking = TaxiBooking(
            event, locationDtoToGeoPointConverter.convert(event.start),
            locationDtoToGeoPointConverter.convert(event.destination)
        )

        return persistEntity(taxiBooking)
            .flatMap { entity ->
                entity.start?.let {
                    geoPointToPointConverter.convert(it)?.let { point ->
                        geoOps.add(getTaxiTypeBooking(event.taxiType), point, entity).map { entity }
                    }
                } ?: kotlin.run { Mono.just(entity) }
            }
    }

    override fun cancel(taxiBookingId: String, taxiCancelEvent: TaxiBookingCancelledEventDto): Mono<TaxiBooking> {
        logger.debug("Canceling Taxi booking: {} - event: {}", taxiBookingId, taxiCancelEvent)
        return getById(taxiBookingId)
            .switchIfEmpty(Mono.error(TaxiBookingNotPersistedException(taxiBookingId)))
            .map {
                logger.info("Canceling booking: {}", taxiBookingId)
                it.copy(
                    bookingStatus = TaxiBookingStatus.CANCELLED,
                    reasonToCancel = taxiCancelEvent.reason,
                    cancelTime = taxiCancelEvent.cancelDate
                )
            }.flatMap { persistEntity(it) }
    }

    override fun accept(taxiBookingId: String, acceptedEvent: TaxiBookingAcceptedEventDto): Mono<TaxiBooking> {
        logger.debug("Accepting taxi booking {} - event: {}", taxiBookingId, acceptedEvent)
        return getById(taxiBookingId)
            .switchIfEmpty(Mono.error(TaxiBookingNotPersistedException(taxiBookingId)))
            .flatMap {
                persistEntity(it.copy(taxiId = acceptedEvent.taxiId, acceptedTime = acceptedEvent.acceptedTime))
                    .doOnSuccess {
                        redisQueueTemplate.convertAndSend(
                            redisProperties.acceptEventChannel,
                            objectWriter.writeValueAsString(acceptedEvent)
                        )
                    }
            }
    }

    override fun getBookings(
        taxiType: TaxiType,
        latitude: Double,
        longitude: Double,
        radius: Double
    ): Flux<GeoResult<RedisGeoCommands.GeoLocation<TaxiBooking>>> {
        logger.debug(
            "Retrieving all bookings: Taxi type: {}, Latitude: {}, Longitude: {} in radius {} km",
            taxiType,
            latitude,
            longitude,
            radius
        )
        return geoOps.radius(
            getTaxiTypeBooking(taxiType),
            Circle(Point(longitude, latitude), Distance(radius, Metrics.KILOMETERS))
        )
    }

    override fun updateBookingStatus(
        taxiBookingId: String,
        taxiBookingStatus: TaxiBookingStatus
    ): Mono<TaxiBooking> {
        logger.debug("Updating Taxi booking identified by {} with status: {}", taxiBookingId, taxiBookingStatus)
        return getById(taxiBookingId)
            .switchIfEmpty(Mono.error(TaxiBookingNotPersistedException(taxiBookingId)))
            .flatMap { persistEntity(it.copy(bookingStatus = taxiBookingStatus)) }
    }

    override fun getById(taxiBookingId: String): Mono<TaxiBooking> {
        logger.debug("Obtaining taxiBooking by id: {}", taxiBookingId)
        return hashOps.get(BOOKING_KEY, taxiBookingId)
    }

    private fun persistEntity(
        taxiBooking: TaxiBooking
    ) = hashOps.put(
        BOOKING_KEY,
        taxiBooking.taxiBookingId,
        taxiBooking
    ).filter { it }
        .switchIfEmpty(Mono.error(TaxiBookingNotPersistedException(taxiBooking.taxiBookingId)))
        .flatMap { getById(taxiBooking.taxiBookingId) }
}


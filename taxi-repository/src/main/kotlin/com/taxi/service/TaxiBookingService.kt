package com.taxi.service

import com.taxi.dto.request.TaxiBookedEventDto
import com.taxi.dto.request.TaxiBookingAcceptedEventDto
import com.taxi.dto.request.TaxiBookingCancelledEventDto
import com.taxi.entity.TaxiBooking
import com.taxi.enum.TaxiBookingStatus
import com.taxi.enum.TaxiType
import org.springframework.data.geo.GeoResult
import org.springframework.data.redis.connection.RedisGeoCommands
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

interface TaxiBookingService {

    fun book(taxiBookedEvent: TaxiBookedEventDto): Mono<TaxiBooking>

    fun cancel(taxiBookingId: String, taxiCancelEvent: TaxiBookingCancelledEventDto): Mono<TaxiBooking>

    fun accept(taxiBookingId: String, acceptedEvent: TaxiBookingAcceptedEventDto): Mono<TaxiBooking>

    fun getBookings(
        taxiType: TaxiType, latitude: Double, longitude: Double, radius: Double
    ): Flux<GeoResult<RedisGeoCommands.GeoLocation<String>>>

    fun updateBookingStatus(taxiBookingId: String, taxiBookingStatus: TaxiBookingStatus): Mono<TaxiBooking>

    fun getTaxiBooking(taxiBookingId: String): Mono<TaxiBooking>

    fun getTaxiTypeBooking(taxiType: TaxiType): String = "${taxiType}-Bookings"

}
package com.taxi.entity

import com.taxi.dto.request.TaxiBookedEventDto
import com.taxi.enum.TaxiBookingStatus
import org.springframework.data.annotation.Id
import org.springframework.data.geo.Point
import org.springframework.data.redis.core.RedisHash
import java.util.*

@RedisHash("TaxiBooking")
data class TaxiBooking(
    @Id val taxiBookingId: String?,
    val start: Point?,
    val startTime: Date?,
    val end: Point?,
    val endTime: Date?,
    val bookedTime: Date,
    val acceptedTime: Date?,
    val customerId: Long,
    val bookingStatus: TaxiBookingStatus,
    val reasonToCancel: String?,
    val cancelTime: Date?,
    val taxiId: String?,
) {
    constructor(event: TaxiBookedEventDto, start: Point?, end: Point?) : this(
        null,
        start,
        null,
        end,
        null,
        event.bookedTime,
        null,
        event.customerId,
        TaxiBookingStatus.ACTIVE,
        null,
        null,
        null
    )
}
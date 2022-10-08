package com.taxi.dto.request

import com.taxi.enum.TaxiType
import java.util.*

data class TaxiBookedEventDto(
    val taxiBookingId: String = UUID.randomUUID().toString(),
    val taxiId: String,
    val start: LocationDto,
    val end: LocationDto,
    val bookedTime: Date = Date(),
    val customerId: Long,
    val taxiType: TaxiType
)

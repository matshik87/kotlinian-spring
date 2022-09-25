package com.taxi.dto.request

import com.taxi.enum.TaxiType
import java.util.*

data class TaxiBookedEventDto(
    val taxiBookingId: String = UUID.randomUUID().toString(),
    val start: LocationDto,
    val destination: LocationDto,
    val bookedTime: Date = Date(),
    val customerId: Long,
    val taxiType: TaxiType
)

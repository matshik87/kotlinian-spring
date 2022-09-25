package com.taxi.dto.request

import java.util.*

data class TaxiAcceptedEventDto(
    val taxiBookingId: String,
    val taxiId: String,
    val acceptedTime: Date = Date()
)
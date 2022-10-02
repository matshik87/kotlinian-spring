package com.taxi.dto.response

import java.util.*

data class TaxiBookingAcceptedEventResponseDto(
    val taxiBookingId: String,
    val taxiId: String,
    val acceptedTime: Date?
)

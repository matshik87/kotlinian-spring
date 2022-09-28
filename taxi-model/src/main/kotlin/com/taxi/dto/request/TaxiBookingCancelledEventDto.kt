package com.taxi.dto.request

import java.util.*

data class TaxiBookingCancelledEventDto(
    val taxiBookingDto: String,
    val reason: String,
    val cancelDate: Date = Date()
)

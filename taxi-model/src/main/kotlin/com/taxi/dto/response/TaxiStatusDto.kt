package com.taxi.dto.response

import com.taxi.enum.TaxiStatus

data class TaxiStatusDto(
    val taxiId: String,
    val status: TaxiStatus
)

package com.taxi.dto.request

import com.taxi.enum.TaxiType

data class TaxiRegisterEventDto(
    val taxiId: String,
    val taxiType: TaxiType
)

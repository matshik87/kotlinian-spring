package com.taxi.entity

import com.fasterxml.jackson.annotation.JsonProperty
import com.taxi.dto.request.TaxiBookedEventDto
import com.taxi.enum.TaxiBookingStatus
import org.springframework.data.annotation.Id
import java.io.Serializable
import java.util.*

data class TaxiBooking(
    @JsonProperty("taxiBookingId")
    @Id val taxiBookingId: String,
    @JsonProperty("start")
    val start: GeoPoint?,
    @JsonProperty("startTime")
    val startTime: Date?,
    @JsonProperty("end")
    val end: GeoPoint?,
    @JsonProperty("endTime")
    val endTime: Date?,
    @JsonProperty("bookedTime")
    val bookedTime: Date,
    @JsonProperty("acceptedTime")
    val acceptedTime: Date?,
    @JsonProperty("customerId")
    val customerId: Long,
    @JsonProperty("bookingStatus")
    val bookingStatus: TaxiBookingStatus,
    @JsonProperty("reasonToCancel")
    val reasonToCancel: String?,
    @JsonProperty("cancelTime")
    val cancelTime: Date?,
    @JsonProperty("taxiId")
    val taxiId: String,
) : Serializable {
    constructor(event: TaxiBookedEventDto, start: GeoPoint?, end: GeoPoint?) : this(
        event.taxiBookingId,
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
        event.taxiId
    )
}
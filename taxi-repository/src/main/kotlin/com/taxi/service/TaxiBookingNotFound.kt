package com.taxi.service

class TaxiBookingNotFoundException(taxiBookingId: String) :
    RuntimeException("Taxi Booking Id $taxiBookingId not found") {
}
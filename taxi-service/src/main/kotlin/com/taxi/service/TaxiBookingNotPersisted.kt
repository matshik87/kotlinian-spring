package com.taxi.service

class TaxiBookingNotPersistedException(taxiBookingId: String) :
    RuntimeException("Taxi Booking Id $taxiBookingId could not be persisted") {
}
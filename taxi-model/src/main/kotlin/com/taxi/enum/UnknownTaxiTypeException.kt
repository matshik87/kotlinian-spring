package com.taxi.enum

class UnknownTaxiTypeException(taxiType: String) :
    RuntimeException("Required taxi type '${taxiType}' is not supported") {
}
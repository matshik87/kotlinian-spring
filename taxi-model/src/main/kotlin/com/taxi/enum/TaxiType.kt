package com.taxi.enum

enum class TaxiType {
    MINI,

    NANO,
    VAN;

    companion object {
        fun of(arg: String): TaxiType {
            return values()
                .firstOrNull { it.name.equals(arg, ignoreCase = true) }
                ?: throw UnknownTaxiTypeException(arg)
        }
    }

}
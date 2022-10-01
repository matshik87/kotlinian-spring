package com.taxi.entity

import com.fasterxml.jackson.annotation.JsonProperty
import java.io.Serializable

data class GeoPoint(
    @JsonProperty("x")
    val longitude: Double = 0.0,
    @JsonProperty("y")
    val latitude: Double = 0.0
) : Serializable

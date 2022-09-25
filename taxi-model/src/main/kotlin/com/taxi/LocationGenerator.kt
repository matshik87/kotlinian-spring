package com.taxi

import com.taxi.dto.request.LocationDto

object LocationGenerator {
    fun getLocation(x: Double, y: Double, radius: Int): LocationDto {
        val random = java.util.Random()

        // Convert radius from meters to degrees

        // Convert radius from meters to degrees
        val radiusInDegrees = (radius / 111000f).toDouble()

        val u = random.nextDouble()
        val v = random.nextDouble()
        val w = radiusInDegrees * Math.sqrt(u)
        val t = 2 * Math.PI * v
        val x0 = w * Math.cos(t)
        val y0 = w * Math.sin(t)

        // Adjust the x-coordinate for the shrinking of the east-west distances

        // Adjust the x-coordinate for the shrinking of the east-west distances
        val new_x = x0 / Math.cos(Math.toRadians(y))

        val foundLongitude: Double = new_x + x
        val foundLatitude: Double = y0 + y

        return LocationDto(null, foundLatitude, foundLongitude)
    }
}
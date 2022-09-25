package com.taxi.converter

import com.taxi.dto.request.LocationDto
import org.springframework.core.convert.converter.Converter
import org.springframework.data.geo.Point
import org.springframework.lang.Nullable

class LocationToPointConverter : Converter<LocationDto, Point> {
    @Nullable
    override fun convert(source: LocationDto): Point? {
        if (source != null) {
            return Point(source.longitude, source.latitude)
        }
        return null
    }
}
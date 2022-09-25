package com.taxi.converter

import com.taxi.dto.request.LocationDto
import org.springframework.core.convert.converter.Converter
import org.springframework.data.geo.Point
import org.springframework.lang.Nullable

class PointToLocationConverter : Converter<Point, LocationDto> {
    @Nullable
    override fun convert(source: Point): LocationDto? {
        return source?.let { LocationDto(null, it.y, it.x) } ?: null
    }

}
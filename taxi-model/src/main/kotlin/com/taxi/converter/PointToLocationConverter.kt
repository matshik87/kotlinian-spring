package com.taxi.converter

import com.taxi.dto.request.LocationDto
import org.springframework.core.convert.converter.Converter
import org.springframework.data.geo.Point
import org.springframework.lang.Nullable
import java.util.*

class PointToLocationConverter : Converter<Point, LocationDto> {
    @Nullable
    override fun convert(source: Point): LocationDto? {
        if (Objects.isNull(source)) {
            return null
        }
        return LocationDto(null, source.y, source.x)
    }

}
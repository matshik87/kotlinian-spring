package com.taxi.conversion

import com.taxi.entity.GeoPoint
import org.springframework.core.convert.converter.Converter
import org.springframework.data.geo.Point
import org.springframework.stereotype.Component

@Component
class GeoPointToPointConverter : Converter<GeoPoint, Point> {
    override fun convert(source: GeoPoint): Point? {
        return source?.let { Point(it.longitude, it.latitude) }
    }
}
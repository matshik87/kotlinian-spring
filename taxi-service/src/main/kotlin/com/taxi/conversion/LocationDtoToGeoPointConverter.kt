package com.taxi.conversion

import com.taxi.dto.request.LocationDto
import com.taxi.entity.GeoPoint
import org.jetbrains.annotations.Nullable
import org.springframework.core.convert.converter.Converter
import org.springframework.stereotype.Component

@Component
class LocationDtoToGeoPointConverter : Converter<LocationDto, GeoPoint> {
    @Nullable
    override fun convert(source: LocationDto): GeoPoint? {
        return source?.let { GeoPoint(it.longitude, it.latitude) }
    }
}
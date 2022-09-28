package com.taxi.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.taxi.converter.LocationToPointConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ResourcesConfig {
    @Bean
    fun objectMapper(): ObjectMapper = ObjectMapper()

//    @Bean
//    fun locationToPointConverter() = LocationToPointConverter()
}
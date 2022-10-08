package com.taxi.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.taxi.converter.LocationToPointConverter
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties
class ResourcesConfig {
    @Bean
    fun objectMapper(): ObjectMapper = ObjectMapper()

    @Bean
    fun locationToPointConverter() = LocationToPointConverter()
}
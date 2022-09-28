package com.taxi.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("redis")
data class RedisProperties(
    val acceptEventChannel: String,
    val database: String,
    val port: Int
)

package com.taxi.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "redis.config")
data class RedisProperties(
    var acceptEventChannel: String = "",
    var database: String = "",
    var port: Int = -1
)

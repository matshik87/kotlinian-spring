package org.twitter.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "hikari.pool")
data class HikariPoolProperties(
    var url: String = "",
    var username: String = "",
    var password: String = "",
    var schema: String = "",
    var minimumIdle: Int = -1,
    var size: Int = -1,
    var name: String = "",
    var driverClassName: String = ""
)

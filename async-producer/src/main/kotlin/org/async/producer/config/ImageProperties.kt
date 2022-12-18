package org.async.producer.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component
import org.springframework.util.ResourceUtils
import java.io.File

@Component
@ConfigurationProperties(prefix = "images")
class ImageProperties {
    lateinit var cronExpression: String
    lateinit var directory: String
    lateinit var dimensions: Map<Int, Int>

    fun getResourceFile(): File = ResourceUtils.getFile(directory)
}
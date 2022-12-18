package org.async.consumer

import com.fasterxml.jackson.databind.ObjectReader
import org.async.modle.ImageResizeRequest
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.messaging.handler.annotation.SendTo
import org.springframework.stereotype.Component
import java.awt.Image
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import javax.imageio.ImageIO


@Component
class ImageConsumer(
    val objectReader: ObjectReader
) {
    companion object {
        val logger: Logger = LoggerFactory.getLogger(ImageConsumer::class.java)
        val separator = File.separatorChar
    }

    @KafkaListener(id = "server", topics = ["asyncRequests"])
    @SendTo
    fun listen(input: String): String {
        try {
            logger.info("Reading form queue: {}", input)
            val imageResizeRequest = objectReader.readValue(input, ImageResizeRequest::class.java)
            val imageFile = File(imageResizeRequest.inputFile)
            val bufferedImage = ImageIO.read(imageFile)
            generateNewFile(imageFile, imageResizeRequest, bufferedImage)
        } catch (ex: IOException) {
            logger.error("Error while processing input: {}", input, ex)
        }
        return input
    }

    private fun resize(image: BufferedImage, request: ImageResizeRequest): BufferedImage {
        val width = request.width
        val height = request.height
        val tempImage = image.getScaledInstance(width, height, Image.SCALE_SMOOTH)
        val newImage = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val g2d = newImage.createGraphics()
        g2d.drawImage(tempImage, 0, 0, null)
        g2d.dispose()
        return newImage
    }

    private fun generateNewFile(input: File, request: ImageResizeRequest, bufferedImage: BufferedImage): Unit {
        val name = input.name
        val extension = input.extension
        val fileName = name.substring(0, name.length - extension.length - 1)
        val newFile = File(generateTargetPath(input, fileName, request, extension))
        if (!newFile.exists()) {
            newFile.createNewFile()
        }

        val result = ImageIO.write(resize(bufferedImage, request), extension, newFile)
        logger.info("File: {} processed: {}", newFile.path, result)
    }

    private fun generateTargetPath(
        input: File,
        fileName: String,
        request: ImageResizeRequest,
        extension: String
    ) = "${input.parent}${separator}done${separator}${fileName}-${request.width}x${request.height}.${extension}"
}
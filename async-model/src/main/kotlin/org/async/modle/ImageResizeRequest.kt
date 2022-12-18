package org.async.modle

class ImageResizeRequest(var width: Int, var height: Int, var inputFile: String) {
    constructor(): this(0, 0, "")
}
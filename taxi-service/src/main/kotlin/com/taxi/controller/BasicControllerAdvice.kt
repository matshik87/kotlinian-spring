package com.taxi.controller

import com.taxi.dto.response.ErrorDto
import com.taxi.service.TaxiBookingNotFoundException
import com.taxi.service.TaxiBookingNotPersistedException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class BasicControllerAdvice {
    @ExceptionHandler(TaxiBookingNotFoundException::class)
    fun handleBookingNotFound(ex: TaxiBookingNotFoundException): ResponseEntity<ErrorDto> {
        return prepareResponse(ex, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(TaxiBookingNotPersistedException::class)
    fun handleBookingNotPersisted(ex: TaxiBookingNotPersistedException): ResponseEntity<ErrorDto> {
        return prepareResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR)
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneralException(ex: Exception): ResponseEntity<ErrorDto> {
        val badRequest = HttpStatus.BAD_REQUEST
        return prepareResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR)
    }

    private fun prepareResponse(ex: Throwable, httpStatus: HttpStatus): ResponseEntity<ErrorDto> {
        return ResponseEntity.status(httpStatus).body(ErrorDto(ex.message, httpStatus.value()))
    }
}

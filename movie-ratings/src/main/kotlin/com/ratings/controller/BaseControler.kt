package com.ratings.controller

import com.ratings.dto.ErrorDto
import com.ratings.exception.MovieNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class BaseControler {
    @ExceptionHandler(MovieNotFoundException::class)
    fun handleMovieNotFound(e: MovieNotFoundException) {
        val badRequest = HttpStatus.BAD_REQUEST
        ResponseEntity.status(badRequest).body(ErrorDto(badRequest.value(), e.message))
    }
}
package com.courtbooking.backend.adapters.web

import com.courtbooking.backend.domain.BookingConflictException
import com.courtbooking.backend.domain.NotFoundException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(NotFoundException::class)
    fun notFound(ex: NotFoundException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse(ex.message ?: "Not found"))

    @ExceptionHandler(BookingConflictException::class, DataIntegrityViolationException::class)
    fun conflict(ex: Exception): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse(ex.message ?: "Booking conflict"))

    @ExceptionHandler(IllegalArgumentException::class, MethodArgumentNotValidException::class)
    fun badRequest(ex: Exception): ResponseEntity<ErrorResponse> {
        val message = when (ex) {
            is MethodArgumentNotValidException -> ex.bindingResult.fieldErrors
                .joinToString("; ") { "${it.field}: ${it.defaultMessage}" }
            else -> ex.message ?: "Invalid request"
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErrorResponse(message))
    }
}

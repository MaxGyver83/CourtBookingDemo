package com.courtbooking.backend.adapters.web

import com.courtbooking.backend.application.BookingService
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api")
class BookingController(
    private val bookingService: BookingService,
) {
    @GetMapping("/health")
    fun health(): Map<String, String> = mapOf("status" to "ok")

    @GetMapping("/courts")
    fun listCourts(): List<CourtResponse> = bookingService.listCourts().map { it.toResponse() }

    @GetMapping("/bookings")
    fun listBookings(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate,
    ): List<BookingResponse> = bookingService.listBookingsForDate(date).map { it.toResponse() }

    @GetMapping("/availability")
    fun availability(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate,
    ): AvailabilityResponse {
        val slots = bookingService.checkAvailability(date).map {
            AvailabilitySlotResponse(
                courtId = it.courtId,
                startTime = it.startTime,
                endTime = it.endTime,
                available = it.available,
            )
        }
        return AvailabilityResponse(date = date, slots = slots)
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    fun createBooking(@Valid @RequestBody request: CreateBookingRequest): BookingResponse =
        bookingService.createBooking(
            courtId = request.courtId,
            memberName = request.memberName,
            date = request.date,
            startTime = request.startTime,
        ).toResponse()

    @DeleteMapping("/bookings/{id}")
    fun cancelBooking(@PathVariable id: UUID): BookingResponse = bookingService.cancelBooking(id).toResponse()
}

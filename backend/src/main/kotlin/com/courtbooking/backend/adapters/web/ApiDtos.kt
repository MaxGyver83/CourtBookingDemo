package com.courtbooking.backend.adapters.web

import com.courtbooking.backend.domain.Booking
import com.courtbooking.backend.domain.BookingStatus
import com.courtbooking.backend.domain.Court
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class CourtResponse(
    val id: UUID,
    val name: String,
    val surface: String,
    val indoor: Boolean,
    val active: Boolean,
)

data class BookingResponse(
    val id: UUID,
    val courtId: UUID,
    val memberName: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val status: BookingStatus,
)

data class CreateBookingRequest(
    @field:NotNull val courtId: UUID,
    @field:NotBlank val memberName: String,
    @field:NotNull val date: LocalDate,
    @field:NotNull val startTime: LocalTime,
)

data class AvailabilitySlotResponse(
    val courtId: UUID,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val available: Boolean,
)

data class AvailabilityResponse(
    val date: LocalDate,
    val slots: List<AvailabilitySlotResponse>,
)

data class ErrorResponse(
    val message: String,
)

fun Court.toResponse() = CourtResponse(id = id, name = name, surface = surface.name, indoor = indoor, active = active)

fun Booking.toResponse() = BookingResponse(
    id = id,
    courtId = courtId,
    memberName = memberName,
    date = date,
    startTime = startTime,
    endTime = endTime,
    status = status,
)

package com.courtbooking.backend.domain

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class CourtSurface {
    CLAY, HARD, GRASS, CARPET
}

enum class BookingStatus {
    CONFIRMED, CANCELLED
}

data class Court(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val surface: CourtSurface,
    val indoor: Boolean = false,
    val active: Boolean = true,
)

data class Booking(
    val id: UUID = UUID.randomUUID(),
    val courtId: UUID,
    val memberName: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val status: BookingStatus = BookingStatus.CONFIRMED,
)

class BookingConflictException(message: String) : RuntimeException(message)
class NotFoundException(message: String) : RuntimeException(message)

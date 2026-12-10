package com.courtbooking.backend.application

import com.courtbooking.backend.domain.Booking
import com.courtbooking.backend.domain.BookingConflictException
import com.courtbooking.backend.domain.BookingStatus
import com.courtbooking.backend.domain.Court
import com.courtbooking.backend.domain.NotFoundException
import com.courtbooking.backend.adapters.persistence.BookingEntity
import com.courtbooking.backend.adapters.persistence.BookingRepository
import com.courtbooking.backend.adapters.persistence.CourtEntity
import com.courtbooking.backend.adapters.persistence.CourtRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class AvailabilitySlot(
    val courtId: UUID,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val available: Boolean,
)

@Service
class BookingService(
    private val courtRepository: CourtRepository,
    private val bookingRepository: BookingRepository,
) {
    fun listCourts(): List<Court> = courtRepository.findAllByActiveTrueOrderByNameAsc().map { it.toDomain() }

    fun listUpcomingBookings(fromDate: LocalDate, limit: Int = 50): List<Booking> =
        bookingRepository.findUpcoming(fromDate, BookingStatus.CONFIRMED)
            .take(limit.coerceIn(1, 200))
            .map { it.toDomain() }

    fun listBookingsForDate(date: LocalDate): List<Booking> =
        bookingRepository.findAllByDateAndStatus(date, BookingStatus.CONFIRMED).map { it.toDomain() }

    /**
     * Returns fixed 60-minute slots for all active courts for the given date.
     * Opening hours are kept simple for the MVP and can be externalized to configuration later.
     */
    fun checkAvailability(date: LocalDate): List<AvailabilitySlot> {
        val courts = courtRepository.findAllByActiveTrueOrderByNameAsc()
        val bookings = bookingRepository.findAllByDateAndStatus(date, BookingStatus.CONFIRMED)
            .groupBy { it.court.id!! }
        val openingHours = (8..21).map { hour -> LocalTime.of(hour, 0) } // 08:00-21:00 starts

        return courts.flatMap { court ->
            val bookedStarts = bookings[court.id].orEmpty().map { it.startTime }.toSet()
            openingHours.map { start ->
                AvailabilitySlot(
                    courtId = court.id!!,
                    startTime = start,
                    endTime = start.plusHours(1),
                    available = start !in bookedStarts,
                )
            }
        }
    }

    @Transactional
    fun createBooking(courtId: UUID, memberName: String, date: LocalDate, startTime: LocalTime): Booking {
        val court = courtRepository.findById(courtId).orElseThrow { NotFoundException("Court not found: $courtId") }
        if (!court.active) throw BookingConflictException("Court is not active")

        val normalizedStart = startTime.withSecond(0).withNano(0)
        val endTime = normalizedStart.plusHours(1)
        validateSlot(normalizedStart)

        if (bookingRepository.existsByCourtIdAndDateAndStartTimeAndStatus(courtId, date, normalizedStart, BookingStatus.CONFIRMED)) {
            throw BookingConflictException("Slot is already booked")
        }

        val entity = BookingEntity(
            court = court,
            memberName = memberName.trim(),
            date = date,
            startTime = normalizedStart,
            endTime = endTime,
            status = BookingStatus.CONFIRMED,
        )
        return bookingRepository.save(entity).toDomain()
    }

    @Transactional
    fun cancelBooking(bookingId: UUID): Booking {
        val booking = bookingRepository.findById(bookingId).orElseThrow { NotFoundException("Booking not found: $bookingId") }
        if (booking.status == BookingStatus.CANCELLED) return booking.toDomain()
        booking.status = BookingStatus.CANCELLED
        return bookingRepository.save(booking).toDomain()
    }

    private fun validateSlot(startTime: LocalTime) {
        val min = LocalTime.of(8, 0)
        val max = LocalTime.of(21, 0)
        require(startTime.minute == 0 && startTime.second == 0 && startTime.nano == 0) { "Bookings must start on the hour" }
        require(!startTime.isBefore(min) && !startTime.isAfter(max)) { "Bookings must start between 08:00 and 21:00" }
    }
}

private fun CourtEntity.toDomain() = Court(
    id = id!!,
    name = name,
    surface = surface,
    indoor = indoor,
    active = active,
)

private fun BookingEntity.toDomain() = Booking(
    id = id!!,
    courtId = court.id!!,
    memberName = memberName,
    date = date,
    startTime = startTime,
    endTime = endTime,
    status = status,
)

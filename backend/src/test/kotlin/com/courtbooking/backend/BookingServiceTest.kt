package com.courtbooking.backend

import com.courtbooking.backend.adapters.persistence.CourtEntity
import com.courtbooking.backend.adapters.persistence.CourtRepository
import com.courtbooking.backend.application.BookingService
import com.courtbooking.backend.domain.BookingConflictException
import com.courtbooking.backend.domain.CourtSurface
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@SpringBootTest
class BookingServiceTest @Autowired constructor(
    private val bookingService: BookingService,
    private val courtRepository: CourtRepository,
) {
    private var courtId: UUID = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        val existing = courtRepository.findAll().firstOrNull()
        courtId = if (existing != null) {
            existing.id!!
        } else {
            courtRepository.save(
                CourtEntity(
                    name = "Test Court 1",
                    surface = CourtSurface.CLAY,
                    indoor = false,
                    active = true,
                )
            ).id!!
        }
    }

    @Test
    fun `creates a booking for a free slot`() {
        val date = LocalDate.now().plusDays(1)
        val booking = bookingService.createBooking(courtId, "Alex", date, LocalTime.of(10, 0))

        assertEquals("Alex", booking.memberName)
        assertEquals(LocalTime.of(11, 0), booking.endTime)
    }

    @Test
    fun `rejects double booking of the same slot`() {
        val date = LocalDate.now().plusDays(2)
        bookingService.createBooking(courtId, "Alex", date, LocalTime.of(12, 0))

        assertThrows(BookingConflictException::class.java) {
            bookingService.createBooking(courtId, "Sam", date, LocalTime.of(12, 0))
        }
    }
}

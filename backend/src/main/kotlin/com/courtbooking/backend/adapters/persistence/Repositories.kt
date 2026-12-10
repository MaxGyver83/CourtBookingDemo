package com.courtbooking.backend.adapters.persistence

import com.courtbooking.backend.domain.BookingStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

interface CourtRepository : JpaRepository<CourtEntity, UUID> {
    fun findAllByActiveTrueOrderByNameAsc(): List<CourtEntity>
}

interface BookingRepository : JpaRepository<BookingEntity, UUID> {
    fun findAllByDateAndStatus(date: LocalDate, status: BookingStatus): List<BookingEntity>

    @Query(
        """
        select b from BookingEntity b
        join fetch b.court
        where b.date >= :fromDate and b.status = :status
        order by b.date asc, b.startTime asc
        """
    )
    fun findUpcoming(fromDate: LocalDate, status: BookingStatus): List<BookingEntity>

    fun existsByCourtIdAndDateAndStartTimeAndStatus(
        courtId: UUID,
        date: LocalDate,
        startTime: LocalTime,
        status: BookingStatus,
    ): Boolean
}

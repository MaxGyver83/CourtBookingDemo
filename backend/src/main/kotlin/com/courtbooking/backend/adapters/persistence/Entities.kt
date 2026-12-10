package com.courtbooking.backend.adapters.persistence

import com.courtbooking.backend.domain.BookingStatus
import com.courtbooking.backend.domain.CourtSurface
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@Entity
@Table(name = "courts")
class CourtEntity(
    @Id
    val id: UUID? = UUID.randomUUID(),

    @Column(nullable = false, unique = true)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var surface: CourtSurface,

    @Column(nullable = false)
    var indoor: Boolean = false,

    @Column(nullable = false)
    var active: Boolean = true,
)

@Entity
@Table(name = "bookings")
class BookingEntity(
    @Id
    val id: UUID? = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "court_id", nullable = false)
    var court: CourtEntity,

    @Column(name = "member_name", nullable = false)
    var memberName: String,

    @Column(nullable = false)
    var date: LocalDate,

    @Column(name = "start_time", nullable = false)
    var startTime: LocalTime,

    @Column(name = "end_time", nullable = false)
    var endTime: LocalTime,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: BookingStatus = BookingStatus.CONFIRMED,
)

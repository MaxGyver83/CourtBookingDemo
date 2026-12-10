package com.courtbooking.backend.adapters.grpc

import com.courtbooking.backend.application.BookingService
import com.courtbooking.proto.v1.AvailabilitySlot as ProtoAvailabilitySlot
import com.courtbooking.proto.v1.Booking as ProtoBooking
import com.courtbooking.proto.v1.BookingResponse
import com.courtbooking.proto.v1.BookingServiceGrpcKt
import com.courtbooking.proto.v1.CancelBookingRequest
import com.courtbooking.proto.v1.CancelBookingResponse
import com.courtbooking.proto.v1.CheckAvailabilityRequest
import com.courtbooking.proto.v1.CheckAvailabilityResponse
import com.courtbooking.proto.v1.Court as ProtoCourt
import com.courtbooking.proto.v1.CreateBookingRequest
import com.courtbooking.proto.v1.ListCourtsRequest
import com.courtbooking.proto.v1.ListCourtsResponse
import com.courtbooking.proto.v1.ListUpcomingBookingsRequest
import com.courtbooking.proto.v1.ListUpcomingBookingsResponse
import net.devh.boot.grpc.server.service.GrpcService
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/**
 * gRPC adapter exposing the same booking use cases as the REST API.
 * Intended for internal/service-to-service or CLI/worker clients.
 */
@GrpcService
class BookingGrpcService(
    private val bookingService: BookingService,
) : BookingServiceGrpcKt.BookingServiceCoroutineImplBase() {

    override suspend fun listCourts(request: ListCourtsRequest): ListCourtsResponse {
        val courts = bookingService.listCourts().map { court ->
            ProtoCourt.newBuilder()
                .setId(court.id.toString())
                .setName(court.name)
                .setSurface(court.surface.name)
                .setIndoor(court.indoor)
                .setActive(court.active)
                .build()
        }
        return ListCourtsResponse.newBuilder().addAllCourts(courts).build()
    }

    override suspend fun checkAvailability(request: CheckAvailabilityRequest): CheckAvailabilityResponse {
        val date = LocalDate.parse(request.date)
        val slots = bookingService.checkAvailability(date).map { slot ->
            ProtoAvailabilitySlot.newBuilder()
                .setCourtId(slot.courtId.toString())
                .setStartTime(slot.startTime.toString())
                .setEndTime(slot.endTime.toString())
                .setAvailable(slot.available)
                .build()
        }
        return CheckAvailabilityResponse.newBuilder()
            .setDate(date.toString())
            .addAllSlots(slots)
            .build()
    }

    override suspend fun createBooking(request: CreateBookingRequest): BookingResponse {
        val booking = bookingService.createBooking(
            courtId = UUID.fromString(request.courtId),
            memberName = request.memberName,
            date = LocalDate.parse(request.date),
            startTime = LocalTime.parse(request.startTime),
        )
        return BookingResponse.newBuilder().setBooking(booking.toProto()).build()
    }

    override suspend fun cancelBooking(request: CancelBookingRequest): CancelBookingResponse {
        val booking = bookingService.cancelBooking(UUID.fromString(request.bookingId))
        return CancelBookingResponse.newBuilder()
            .setCancelled(booking.status.name == "CANCELLED")
            .build()
    }

    override suspend fun listUpcomingBookings(request: ListUpcomingBookingsRequest): ListUpcomingBookingsResponse {
        val fromDate = if (request.fromDate.isBlank()) LocalDate.now() else LocalDate.parse(request.fromDate)
        val limit = if (request.limit <= 0) 50 else request.limit
        val bookings = bookingService.listUpcomingBookings(fromDate, limit).map { it.toProto() }
        return ListUpcomingBookingsResponse.newBuilder().addAllBookings(bookings).build()
    }
}

private fun com.courtbooking.backend.domain.Booking.toProto(): ProtoBooking =
    ProtoBooking.newBuilder()
        .setId(id.toString())
        .setCourtId(courtId.toString())
        .setMemberName(memberName)
        .setDate(date.toString())
        .setStartTime(startTime.toString())
        .setEndTime(endTime.toString())
        .setStatus(status.name)
        .build()

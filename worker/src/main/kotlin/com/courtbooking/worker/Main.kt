package com.courtbooking.worker

import com.courtbooking.proto.v1.BookingServiceGrpcKt
import com.courtbooking.proto.v1.ListUpcomingBookingsRequest
import io.grpc.ManagedChannelBuilder
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

/**
 * Small example gRPC client.
 * Demonstrates service-to-service/CLI usage of the typed BookingService contract.
 *
 * Usage:
 *   ./gradlew run
 *   GRPC_HOST=localhost GRPC_PORT=9090 ./gradlew run
 */
fun main() = runBlocking {
    val host = System.getenv("GRPC_HOST") ?: "localhost"
    val port = (System.getenv("GRPC_PORT") ?: "9090").toInt()

    val channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build()
    val client = BookingServiceGrpcKt.BookingServiceCoroutineStub(channel)

    try {
        val response = client.listUpcomingBookings(
            ListUpcomingBookingsRequest.newBuilder()
                .setFromDate(LocalDate.now().toString())
                .setLimit(20)
                .build()
        )

        println("Upcoming bookings (${response.bookingsCount}):")
        for (booking in response.bookingsList) {
            println("- ${booking.date} ${booking.startTime}-${booking.endTime} | court=${booking.courtId} | ${booking.memberName} | ${booking.status}")
        }
    } finally {
        channel.shutdown()
    }
}

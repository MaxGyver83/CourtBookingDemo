package com.courtbooking.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CourtBookingApplication

fun main(args: Array<String>) {
    runApplication<CourtBookingApplication>(*args)
}

package com.proyectoFinal.maskoteka.presentation.screens

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class AppointmentAvailabilityTest {
    private val monday = clinicCalendar().apply {
        set(2030, Calendar.JANUARY, 7)
    }.timeInMillis
    private val slot = AppointmentSlot("10:30", 2)
    private val booking = Appointment("one", 0, AppointmentService.Checkup, monday, slot.time, AppointmentStatus.Confirmed)

    @Test
    fun excludesTheCurrentReservationWhenRescheduling() {
        assertEquals(0, remainingCapacity(listOf(booking), monday, slot, 0, null, monday))
        assertEquals(2, remainingCapacity(listOf(booking), monday, slot, 0, booking.id, monday))
    }

    @Test
    fun onlyActiveReservationsConsumeCapacity() {
        assertEquals(1, remainingCapacity(listOf(booking), monday, slot, 1, null, monday))
        assertEquals(2, remainingCapacity(listOf(booking.copy(status = AppointmentStatus.Cancelled)), monday, slot, 1, null, monday))
    }

    @Test
    fun rejectsHoursThatHaveAlreadyPassed() {
        val evening = clinicCalendar(monday).apply { set(Calendar.HOUR_OF_DAY, 18) }.timeInMillis
        assertEquals(0, remainingCapacity(emptyList(), monday, slot, 0, null, evening))
    }
}

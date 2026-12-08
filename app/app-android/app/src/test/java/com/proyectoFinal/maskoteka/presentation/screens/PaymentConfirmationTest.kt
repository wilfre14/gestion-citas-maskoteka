package com.proyectoFinal.maskoteka.presentation.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PaymentConfirmationTest {
    private val day = clinicCalendar().apply { set(2030, Calendar.JANUARY, 7) }.timeInMillis
    private val appointment = Appointment(
        "demo-confirmation", 0, AppointmentService.Checkup, day, "10:30",
        AppointmentStatus.Confirmed, demoPaymentRecorded = true,
    )

    @Test
    fun calendarUsesTheAppointmentTimeInLima() {
        val expected = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2030, Calendar.JANUARY, 7, 15, 30)
        }.timeInMillis
        assertEquals(expected, appointment.startsAtMillis)
    }

    @Test
    fun reservationCodeSurvivesRescheduling() {
        assertEquals(appointment.reservationCode, appointment.copy(time = "15:00").reservationCode)
        assertNotEquals(appointment.reservationCode, appointment.copy(id = "another-reservation").reservationCode)
    }
}

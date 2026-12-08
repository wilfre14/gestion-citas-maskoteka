package com.proyectoFinal.maskoteka.presentation.screens

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

internal enum class AppointmentStatus(val label: String) {
    Confirmed("Confirmada"),
    PendingPayment("Pendiente de pago"),
    Completed("Completada"),
    Cancelled("Cancelada");

    val isActive: Boolean get() = this == Confirmed || this == PendingPayment
}

internal data class AppointmentService(
    val name: String,
    val title: String,
    val doctor: String,
    val price: String,
    val minutes: Int,
    val amount: java.math.BigDecimal = price.substringAfter("S/ ").toBigDecimal(),
) : java.io.Serializable {
    companion object {
        val Checkup = AppointmentService("Checkup", "Chequeo general y vacunación", "Dra. Valeria Ramos", "S/ 85.00", 45)
        val Vaccine = AppointmentService("Vaccine", "Vacunación séxtuple anual", "Dra. Valeria Ramos", "S/ 75.00", 30)
        val Nutrition = AppointmentService("Nutrition", "Control nutricional", "Dr. Fernando Silva", "S/ 65.00", 30)
        val Dental = AppointmentService("Dental", "Limpieza dental", "Dra. Valeria Ramos", "S/ 90.00", 45)
        val entries = listOf(Checkup, Vaccine, Nutrition, Dental)

        fun valueOf(name: String): AppointmentService = entries.firstOrNull { it.name == name }
            ?: throw IllegalArgumentException("Unknown sample service")
    }
}

internal data class Appointment(
    val id: String,
    val petIndex: Int,
    val service: AppointmentService,
    val day: Long,
    val time: String,
    val status: AppointmentStatus,
    val demoPaymentRecorded: Boolean = false,
    val remotePet: Pet? = null,
    val site: String = appointmentClinic,
    val veterinarianId: String = "",
    val remotePetId: String = "",
    val paymentAmountKnown: Boolean = true,
) {
    val pet: Pet get() = remotePet ?: demoPets[petIndex]

    val reservationCode: String
        get() = "MSK-${UUID.nameUUIDFromBytes(id.toByteArray()).toString().take(8).uppercase()}"

    val startsAtMillis: Long
        get() = clinicCalendar(day).apply {
            set(Calendar.HOUR_OF_DAY, this@Appointment.time.substringBefore(':').toInt())
            set(Calendar.MINUTE, this@Appointment.time.substringAfter(':').toInt())
        }.timeInMillis
}

internal data class AppointmentSlot(val time: String, val sampleCapacity: Int)

internal val appointmentSlots = listOf(
    AppointmentSlot("09:00", 2),
    AppointmentSlot("10:30", 2),
    AppointmentSlot("11:45", 1),
    AppointmentSlot("15:00", 3),
    AppointmentSlot("16:30", 2),
)

private val clinicTimeZone = TimeZone.getTimeZone("America/Lima")
private val spanishPeru = Locale.forLanguageTag("es-PE")

internal fun clinicCalendar(day: Long = System.currentTimeMillis()): Calendar =
    Calendar.getInstance(clinicTimeZone, spanishPeru).apply {
        timeInMillis = day
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

internal fun clinicDate(day: Long, pattern: String): String =
    SimpleDateFormat(pattern, spanishPeru).apply { timeZone = clinicTimeZone }
        .format(Date(day)).replaceFirstChar { it.titlecase(spanishPeru) }

internal fun isBookingDay(day: Long, today: Long): Boolean =
    day >= today && clinicCalendar(day).get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY

internal fun remainingCapacity(
    appointments: List<Appointment>,
    day: Long,
    slot: AppointmentSlot,
    petIndex: Int,
    editingId: String?,
    now: Long = System.currentTimeMillis(),
): Int {
    val clock = Calendar.getInstance(clinicTimeZone).apply { timeInMillis = now }
    val today = clinicCalendar(now).timeInMillis
    if (!isBookingDay(day, today)) return 0
    if (day == today) {
        val currentMinute = clock.get(Calendar.HOUR_OF_DAY) * 60 + clock.get(Calendar.MINUTE)
        val slotMinute = slot.time.substringBefore(':').toInt() * 60 + slot.time.substringAfter(':').toInt()
        if (slotMinute <= currentMinute) return 0
    }

    val occupied = appointments.filter {
        it.id != editingId && it.day == day && it.time == slot.time && it.status.isActive
    }
    if (occupied.any { it.petIndex == petIndex }) return 0
    return (slot.sampleCapacity - occupied.size).coerceAtLeast(0)
}

internal fun demoAppointments(): List<Appointment> {
    fun relativeDay(offset: Int): Long = clinicCalendar().apply {
        add(Calendar.DATE, offset)
        if (get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) add(Calendar.DATE, if (offset > 0) 1 else -1)
    }.timeInMillis

    return listOf(
        Appointment("demo-toby", 0, AppointmentService.Vaccine, relativeDay(2), "10:30", AppointmentStatus.Confirmed),
        Appointment("demo-luna", 1, AppointmentService.Nutrition, relativeDay(5), "16:30", AppointmentStatus.PendingPayment),
        Appointment("demo-completed", 0, AppointmentService.Dental, relativeDay(-8), "09:00", AppointmentStatus.Completed),
        Appointment("demo-cancelled", 1, AppointmentService.Checkup, relativeDay(-15), "15:00", AppointmentStatus.Cancelled),
    )
}

internal class AppointmentStore(context: Context) {
    private val preferences = context.getSharedPreferences("demo_appointments", Context.MODE_PRIVATE)

    fun load(): List<Appointment> {
        val stored = preferences.getString("items", null) ?: return demoAppointments().also(::save)
        return try {
            val array = JSONArray(stored)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                Appointment(
                    id = item.getString("id"),
                    petIndex = item.getInt("pet"),
                    service = AppointmentService.valueOf(item.getString("service")),
                    day = item.getLong("day"),
                    time = item.getString("time"),
                    status = AppointmentStatus.valueOf(item.getString("status")),
                    demoPaymentRecorded = item.optBoolean("demoPaymentRecorded"),
                )
            }.filter { it.petIndex in demoPets.indices }
        } catch (_: org.json.JSONException) {
            demoAppointments()
        } catch (_: IllegalArgumentException) {
            demoAppointments()
        }
    }

    fun save(appointments: List<Appointment>) {
        val array = JSONArray()
        appointments.forEach { appointment ->
            array.put(
                JSONObject()
                    .put("id", appointment.id)
                    .put("pet", appointment.petIndex)
                    .put("service", appointment.service.name)
                    .put("day", appointment.day)
                    .put("time", appointment.time)
                    .put("status", appointment.status.name)
                    .put("demoPaymentRecorded", appointment.demoPaymentRecorded),
            )
        }
        preferences.edit().putString("items", array.toString()).apply()
    }
}

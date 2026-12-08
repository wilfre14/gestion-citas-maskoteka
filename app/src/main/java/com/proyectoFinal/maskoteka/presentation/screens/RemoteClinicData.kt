package com.proyectoFinal.maskoteka.presentation.screens

import com.proyectoFinal.maskoteka.R
import com.proyectoFinal.maskoteka.data.ApiSession
import com.proyectoFinal.maskoteka.data.text
import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Calendar

internal data class RemotePet(val id: String, val pet: Pet)

internal data class RemoteSlot(
    val id: String,
    val veterinarian: String,
    val date: String,
    val day: Long,
    val time: String,
    val site: String,
    val capacity: Int,
    val veterinarianName: String = "",
) {
    val startsAtMillis: Long get() = clinicCalendar(day).apply {
        set(
            Calendar.HOUR_OF_DAY,
            this@RemoteSlot.time.substringBefore(':').toInt()
        )
        set(
            Calendar.MINUTE,
            this@RemoteSlot.time.substringAfter(':').toInt()
        )
    }.timeInMillis
}

internal fun apiDate(day: Long): String = dateFormat().format(day)

private fun parseDay(date: String): Long? {
    val position = ParsePosition(0)
    return dateFormat().parse(date, position)?.time
        ?.takeIf { position.index == date.length }
}

private fun dateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
    timeZone = clinicCalendar().timeZone
    isLenient = false
}

internal fun JSONObject.toProfile(
    session: ApiSession,
    reminders: Boolean
): DemoProfile {
    return DemoProfile(
        name = text("nombre").ifBlank { session.name },
        mobile = text("telefono").removePrefix("+51").filter {
            it in '0'..'9'
        },
        location = text("ubicacion", "direccion"),
        reminders = reminders,
        surname = text("apellido").ifBlank { session.surname },
    )
}

internal fun JSONObject.toRemotePet(): RemotePet? {
    val id = text("id_mascota", "id")
    val name = text("nombre")

    if (id.isBlank() || name.isBlank()) return null

    return RemotePet(id, Pet(
        name,
        text("especie"),
        text("raza"),
        text("edad").takeIf(String::isNotBlank)?.plus(" años") ?: "Sin edad",
        text("sexo").ifBlank { "Sin registrar" },
        text("peso").takeIf(String::isNotBlank)?.plus(" kg") ?: "Sin peso",
        "",
        R.mipmap.ic_launcher,
        emptyList(),
    ))
}

internal fun JSONObject.toRemoteService(): AppointmentService? {
    val id = text("id_servicio", "id")
    val amount = text("precio").toBigDecimalOrNull() ?: return null

    if (id.isBlank() || amount.signum() < 0) return null

    return AppointmentService(
        id,
        text("nombre").ifBlank { "Servicio $id" },
        text("nombre_veterinario"),
        money(amount),
        optInt("duracion", optInt("duracion_minutos", 0)),
        amount,
    )
}

internal fun JSONObject.toRemoteSlot(): RemoteSlot? {
    val id = text("id_disponibilidad", "id")
    val veterinarian = text("id_veterinario")
    val veterinarianName = text("nombre_veterinario")
    val date = text("fecha")
    val day = parseDay(date) ?: return null
    val time = text("hora")
    val site = text("sede")

    if (
        id.isBlank() ||
        veterinarian.isBlank() ||
        site.isBlank() ||
        !validApiTime(time) ||
        !text("estado").equals("disponible", ignoreCase = true)
    ) return null

    return RemoteSlot(
        id = id,
        veterinarian = veterinarian,
        date = date,
        day = day,
        time = time,
        site = site,
        capacity = 1,
        veterinarianName = veterinarianName,
    )
}

internal fun JSONObject.toRemoteAppointment(
    pets: List<RemotePet>,
    services: List<AppointmentService>,
    paidIds: Set<String>,
): Appointment? {
    val id = text("id_cita", "id")
    val day = parseDay(text("fecha")) ?: return null
    val time = text("hora")

    if (id.isBlank() || !validApiTime(time)) return null

    val idPet = text("id_mascota")
    val idService = text("id_servicio")

    val pet = pets.firstOrNull { it.id == idPet }?.pet ?: Pet(
        text("nombre_mascota").ifBlank { "Mascota $idPet" },
        "", "", "", "", "", "",
        R.mipmap.ic_launcher,
        emptyList(),
    )

    val vet = text("id_veterinario")
    val amount = text("monto").toBigDecimalOrNull()
    val catalogService = services.firstOrNull { it.name == idService }

    val service = (catalogService ?: AppointmentService(
        idService,
        text("nombre_servicio").ifBlank { "Servicio $idService" },
        "",
        money(amount ?: BigDecimal.ZERO),
        0,
        amount ?: BigDecimal.ZERO,
    )).let {
        it.copy(
            doctor = text("nombre_veterinario").ifBlank {
                it.doctor.ifBlank { "Veterinario $vet" }
            },
            price = amount?.let(::money) ?: it.price,
            amount = amount ?: it.amount,
        )
    }

    val paid = id in paidIds

    val status = when (text("estado").lowercase(Locale.ROOT)) {
        "cancelada", "cancelado" -> AppointmentStatus.Cancelled
        "completada", "completado", "atendida", "finalizada" ->
            AppointmentStatus.Completed
        "confirmada", "confirmado", "pagada", "pagado" ->
            AppointmentStatus.Confirmed
        else -> if (paid) {
            AppointmentStatus.Confirmed
        } else {
            AppointmentStatus.PendingPayment
        }
    }

    return Appointment(
        id, 0, service, day, time, status, paid, pet,
        text("sede"), vet, idPet,
        paymentAmountKnown = amount != null && amount.signum() >= 0,
    )
}

private fun money(amount: BigDecimal) =
    "S/ ${amount.setScale(2, RoundingMode.HALF_UP).toPlainString()}"

private fun validApiTime(time: String) =
    Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]").matches(time)


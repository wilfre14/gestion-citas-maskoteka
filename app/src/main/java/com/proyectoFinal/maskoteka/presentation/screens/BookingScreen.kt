package com.proyectoFinal.maskoteka.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.presentation.common.*
import java.util.Calendar

@Composable
internal fun BookingScreen(
    appointments: List<Appointment>,
    existing: Appointment?,
    initialPet: Int,
    onBack: () -> Unit,
    onConfirm: (Int, AppointmentService, Long, String, AppointmentStatus) -> Boolean,
    onNotifications: () -> Unit,
    onProfile: () -> Unit,
) {
    val today = clinicCalendar().timeInMillis
    var pet by rememberSaveable { mutableStateOf(existing?.petIndex ?: initialPet) }
    var service by rememberSaveable { mutableStateOf(existing?.service ?: AppointmentService.Checkup) }
    var date by rememberSaveable {
        val firstDay = maxOf(existing?.day ?: today, today)
        val availableDay = generateSequence(firstDay) { day ->
            clinicCalendar(day).apply { add(Calendar.DATE, 1) }.timeInMillis
        }.first { day ->
            appointmentSlots.any { remainingCapacity(appointments, day, it, pet, existing?.id) > 0 }
        }
        mutableStateOf(availableDay)
    }
    var month by rememberSaveable { mutableStateOf(monthStart(date)) }
    var time by rememberSaveable { mutableStateOf<String?>(null) }
    var step by rememberSaveable { mutableStateOf(2) }
    var unavailable by rememberSaveable { mutableStateOf(false) }
    val availableTime = appointmentSlots.firstOrNull { it.time == time }?.let {
        remainingCapacity(appointments, date, it, pet, existing?.id) > 0
    } == true
    val scroll = rememberScrollState()
    LaunchedEffect(step) { scroll.scrollTo(0) }
    BackHandler(enabled = step != 2) { step = if (step == 4) 3 else 2 }

    val selectedTime = time
    if (step == 4 && selectedTime != null) {
        DemoPaymentScreen(
            pet = demoPets[pet],
            service = service,
            canPayAtClinic = true,
            onBack = { step = 3 },
            onComplete = { status -> onConfirm(pet, service, date, selectedTime, status) },
        )
        return
    }
    if (step == 3 && selectedTime != null) {
        BookingReceiptScreen(
            pet = demoPets[pet],
            service = service,
            day = date,
            time = selectedTime,
            rescheduling = existing != null,
            showUnavailable = unavailable,
            onBack = { step = 2 },
            onContinue = {
                if (existing == null) {
                    step = 4
                } else {
                    unavailable = !onConfirm(pet, service, date, selectedTime, existing.status)
                }
            },
        )
        return
    }

    Column(Modifier.fillMaxSize()) {
        Surface(color = Color.White) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (step != 2) step = 2 else onBack() }) {
                    Text("←", color = RegistrationInk, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { contentDescription = "Volver" })
                }
                Text(
                    if (existing == null) "Agendar cita" else "Reprogramar cita", Modifier.weight(1f),
                    color = RegistrationInk, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium,
                )
                TextButton(onClick = onNotifications, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text("Avisos", color = RegistrationTeal, style = MaterialTheme.typography.labelSmall)
                }
                IconButton(onClick = onProfile, modifier = Modifier.semantics { contentDescription = "Mi perfil" }) {
                    RegistrationIcon(FormIcon.Person)
                }
            }
        }
        HorizontalDivider(color = ClinicBorder)
        BookingSteps(step)

        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (step) {
                1 -> {
                    ClinicSection("Selecciona tu mascota")
                    demoPets.forEachIndexed { index, option ->
                        BookingChoice(option.name, option.breed, pet == index) {
                            pet = index
                            time = null
                        }
                    }
                    ClinicSection("Selecciona el servicio")
                    AppointmentService.entries.forEach { option ->
                        BookingChoice(option.title, "${option.price} · ${option.minutes} min", service == option) {
                            service = option
                            time = null
                        }
                    }
                }
                2 -> {
                    BookingSummary(pet, service, onChange = if (existing == null) { { step = 1 } } else null)
                    BookingCalendar(
                        month = month,
                        selected = date,
                        today = today,
                        isAvailable = { day ->
                            appointmentSlots.any { remainingCapacity(appointments, day, it, pet, existing?.id) > 0 }
                        },
                        onMonth = { month = it },
                        onDate = {
                            date = it
                            time = null
                            unavailable = false
                        },
                    )
                    Text(
                        "Horarios disponibles · ${clinicDate(date, "EEEE d MMM")}",
                        color = RegistrationInk, fontWeight = FontWeight.Bold,
                    )
                    SlotGroup(
                        "☀  TURNO MAÑANA", appointmentSlots.take(3), time,
                        { remainingCapacity(appointments, date, it, pet, existing?.id) },
                    ) { time = it; unavailable = false }
                    SlotGroup(
                        "☾  TURNO TARDE", appointmentSlots.drop(3), time,
                        { remainingCapacity(appointments, date, it, pet, existing?.id) },
                    ) { time = it; unavailable = false }
                    if (unavailable) Text("El horario dejó de estar disponible. Elige otro.", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { if (step != 2) step = 2 else onBack() }) {
                    Text(if (step != 2) "Volver" else "Cancelar", color = RegistrationTeal)
                }
                Button(
                    onClick = { step = if (step == 1) 2 else 3 },
                    enabled = step == 1 || availableTime,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RegistrationTeal, contentColor = Color.White),
                ) {
                    Text("Continuar  →", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun BookingSteps(step: Int) {
    Row(
        Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        listOf("Mascota y servicio", "Disponibilidad", "Confirmación").forEachIndexed { index, title ->
            val current = index + 1
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = CircleShape, color = if (step >= current) RegistrationTeal else ClinicTint) {
                    Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                        Text(
                            if (step > current) "✓" else current.toString(),
                            color = if (step >= current) Color.White else RegistrationMuted,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                Text(title, Modifier.padding(top = 4.dp), color = RegistrationMuted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun BookingSummary(petIndex: Int, service: AppointmentService, onChange: (() -> Unit)? = null) {
    val pet = demoPets[petIndex]
    ClinicCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppointmentPetPhoto(pet)
            Column(Modifier.weight(1f)) {
                Text("${pet.name} · ${pet.breed}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                Text(service.title, style = MaterialTheme.typography.bodySmall)
                Text(
                    "${service.price} · ${service.minutes} min · ${service.doctor}",
                    style = MaterialTheme.typography.labelSmall, color = RegistrationMuted,
                )
            }
            if (onChange != null) {
                TextButton(onClick = onChange, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text("Cambiar", color = RegistrationTeal, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun BookingChoice(title: String, detail: String, selected: Boolean, onClick: () -> Unit) {
    ClinicCard(Modifier.fillMaxWidth(), color = if (selected) ClinicTint else Color.White, onClick = onClick) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = RegistrationTeal))
            Column(Modifier.padding(start = 10.dp)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = RegistrationMuted)
            }
        }
    }
}

internal fun monthStart(day: Long): Long = clinicCalendar(day).apply { set(Calendar.DAY_OF_MONTH, 1) }.timeInMillis

@Composable
internal fun BookingCalendar(
    month: Long,
    selected: Long,
    today: Long,
    isAvailable: (Long) -> Boolean,
    onMonth: (Long) -> Unit,
    onDate: (Long) -> Unit,
) {
    val first = clinicCalendar(month)
    val leading = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH)
    val days = List(((leading + daysInMonth + 6) / 7) * 7) { index ->
        clinicCalendar(month).apply { add(Calendar.DATE, index - leading) }
    }
    ClinicCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("▣  ${clinicDate(month, "MMMM yyyy")}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = { onMonth(clinicCalendar(month).apply { add(Calendar.MONTH, -1) }.timeInMillis) },
                    enabled = month > monthStart(today),
                    modifier = Modifier.semantics { contentDescription = "Mes anterior" },
                ) { Text("‹", style = MaterialTheme.typography.titleLarge) }
                IconButton(
                    onClick = { onMonth(clinicCalendar(month).apply { add(Calendar.MONTH, 1) }.timeInMillis) },
                    modifier = Modifier.semantics { contentDescription = "Mes siguiente" },
                ) { Text("›", style = MaterialTheme.typography.titleLarge) }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom").forEach {
                    Box(Modifier.weight(1f).height(24.dp), contentAlignment = Alignment.Center) {
                        Text(it, color = RegistrationMuted, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Column(Modifier.selectableGroup()) {
                days.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            val value = day.timeInMillis
                            val available = day.get(Calendar.MONTH) == first.get(Calendar.MONTH) && isAvailable(value)
                            val active = value == selected && available
                            Box(
                                Modifier.weight(1f).heightIn(min = 44.dp)
                                    .selectable(active, enabled = available, role = Role.RadioButton, onClick = { onDate(value) })
                                    .semantics { contentDescription = clinicDate(value, "EEEE d 'de' MMMM") },
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(shape = CircleShape, color = if (active) RegistrationTeal else Color.Transparent) {
                                    Column(
                                        Modifier.size(35.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            day.get(Calendar.DAY_OF_MONTH).toString(),
                                            color = when {
                                                active -> Color.White
                                                available -> RegistrationInk
                                                else -> Color(0xFF778895)
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                        if (available && !active) {
                                            Box(Modifier.size(3.dp).background(RegistrationTeal, CircleShape))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = ClinicBorder)
            Text(
                "● Seleccionado   ·   Disponible   ·   No disponible",
                Modifier.padding(vertical = 8.dp), color = RegistrationMuted, style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun SlotGroup(
    title: String,
    slots: List<AppointmentSlot>,
    current: String?,
    capacity: (AppointmentSlot) -> Int,
    onSelect: (String) -> Unit,
) {
    Text(title, color = RegistrationMuted, style = MaterialTheme.typography.labelMedium)
    slots.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { slot ->
                val free = capacity(slot)
                val selected = slot.time == current && free > 0
                ClinicCard(
                    Modifier.weight(1f), color = if (selected) ClinicTint else Color.White,
                    onClick = if (free > 0) { { onSelect(slot.time) } } else null,
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(slot.time, fontWeight = FontWeight.Bold, color = if (selected) RegistrationTeal else RegistrationInk)
                        Text(
                            when {
                                selected -> "Seleccionado"
                                free == 0 -> "Sin cupos"
                                free == 1 -> "1 cupo"
                                else -> "$free cupos"
                            },
                            color = RegistrationMuted, style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

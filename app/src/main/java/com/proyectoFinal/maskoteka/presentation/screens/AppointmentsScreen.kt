package com.proyectoFinal.maskoteka.presentation.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.proyectoFinal.maskoteka.presentation.common.*

private enum class AppointmentFilter(val label: String) {
    Upcoming("Próximas"), Completed("Completadas"), Cancelled("Canceladas");

    fun matches(appointment: Appointment): Boolean = when (this) {
        Upcoming -> appointment.status.isActive
        Completed -> appointment.status == AppointmentStatus.Completed
        Cancelled -> appointment.status == AppointmentStatus.Cancelled
    }
}

@Composable
internal fun AppointmentsScreen(
    appointments: List<Appointment>,
    onBook: () -> Unit,
    onDetails: (Appointment) -> Unit,
    onReschedule: (Appointment) -> Unit,
    onPayment: (Appointment) -> Unit,
    onUrgentHelp: () -> Unit,
    onProfile: () -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(AppointmentFilter.Upcoming) }

    val visible = appointments.filter(filter::matches)
        .sortedWith(compareBy<Appointment> { it.day }.thenBy { it.time })
        .let {
            if (filter == AppointmentFilter.Upcoming) it else it.asReversed()
        }

    Column(Modifier.fillMaxSize()) {
        Surface(color = ClinicBackground) {
            Row(
                Modifier.fillMaxWidth().padding(
                    start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    "Mis citas",
                    Modifier.weight(1f),
                    color = RegistrationInk,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                ClinicButton("+ Agendar cita", onBook)

                IconButton(
                    onClick = onProfile,
                    modifier = Modifier.semantics {
                        contentDescription = "Mi perfil"
                    },
                ) {
                    RegistrationIcon(FormIcon.Person)
                }
            }
        }

        HorizontalDivider(color = ClinicBorder)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(AppointmentFilter.entries) { option ->
                FilterChip(
                    selected = filter == option,
                    onClick = { filter = option },
                    label = {
                        Text("${option.label}  ${appointments.count(option::matches)}")
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color(0xFFE3EDF3),
                        labelColor = RegistrationInk,
                        selectedContainerColor = RegistrationTeal,
                        selectedLabelColor = Color.White,
                    ),
                    border = null,
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(
                start = 18.dp, end = 18.dp, bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (visible.isEmpty()) {
                item {
                    ClinicCard(Modifier.fillMaxWidth()) {
                        Text(
                            "No hay citas en esta sección.",
                            Modifier.padding(16.dp),
                            color = RegistrationMuted
                        )
                    }
                }
            }

            items(visible, key = { it.id }) { appointment ->
                AppointmentCard(
                    appointment,
                    { onDetails(appointment) },
                    { onReschedule(appointment) },
                    { onPayment(appointment) },
                )
            }

            item {
                ClinicCard(
                    Modifier.fillMaxWidth(),
                    color = Color(0xFFE6F3FA)
                ) {
                    Row(
                        Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ClinicSymbol("✚")

                        Column(Modifier.weight(1f)) {
                            Text(
                                "¿Urgencia? Asistencia 24/7",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                "Línea directa veterinaria",
                                color = RegistrationMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        ClinicOutlineButton("Llamar", onUrgentHelp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppointmentCard(
    appointment: Appointment,
    onDetails: () -> Unit,
    onReschedule: () -> Unit,
    onPayment: () -> Unit,
) {
    ClinicCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppointmentPetPhoto(appointment.pet)

                Column(Modifier.weight(1f)) {
                    Text(appointment.pet.name, fontWeight = FontWeight.Bold)
                    Text(
                        appointment.pet.breed,
                        style = MaterialTheme.typography.bodySmall,
                        color = RegistrationMuted
                    )
                }

                val pending =
                    appointment.status == AppointmentStatus.PendingPayment

                Surface(
                    shape = CircleShape,
                    color = if (pending) Color(0xFFFFF3D9) else ClinicTint,
                    contentColor = if (pending) Color(0xFF82490A) else RegistrationTeal,
                ) {
                    Text(
                        appointment.status.label,
                        Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(appointment.service.title, fontWeight = FontWeight.Bold)
                Text(
                    appointment.service.doctor,
                    color = RegistrationMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                color = ClinicBackground,
                contentColor = RegistrationInk
            ) {
                Text(
                    "▣  ${clinicDate(appointment.day, "EEEE, d MMM")} · ${appointment.time}",
                    Modifier.fillMaxWidth().padding(12.dp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (appointment.status == AppointmentStatus.Confirmed) {
                    ClinicOutlineButton(
                        "Reprogramar",
                        onReschedule,
                        Modifier.weight(1f)
                    )
                }

                ClinicOutlineButton(
                    "Ver detalle",
                    onDetails,
                    Modifier.weight(1f)
                )

                if (appointment.status == AppointmentStatus.PendingPayment) {
                    Button(
                        onClick = onPayment,
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF82490A),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                    ) {
                        Text(
                            "Pagar ahora",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AppointmentPetPhoto(pet: Pet) {
    Surface(
        modifier = Modifier.size(48.dp).clip(CircleShape),
        shape = CircleShape,
        color = ClinicTint,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                "🐾",
                fontSize = 23.sp
            )
        }
    }
}

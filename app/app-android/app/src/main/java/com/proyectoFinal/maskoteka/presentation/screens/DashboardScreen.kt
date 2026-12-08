package com.proyectoFinal.maskoteka.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.presentation.common.*

@Composable
internal fun DashboardScreen(
    nextAppointment: Appointment?,
    profileName: String,
    onAppointmentDetails: (Appointment) -> Unit,
    onReschedule: (Appointment) -> Unit,
    onPets: (Pet) -> Unit,
    onAction: (ClinicAction) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PawBadge()
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text("¡Hola, ${profileName.substringBefore(' ')}!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = RegistrationInk)
                Text("Bienvenido a Maskoteka", style = MaterialTheme.typography.bodySmall, color = RegistrationMuted)
            }
            TextButton(onClick = { onAction(ClinicAction.Notifications) }) {
                Text("Avisos", color = RegistrationTeal)
            }
        }

        if (nextAppointment != null) {
            NextAppointment(
                nextAppointment, { onAppointmentDetails(nextAppointment) }, { onReschedule(nextAppointment) },
            )
        } else {
            ClinicCard(Modifier.fillMaxWidth(), color = ClinicTint) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No tienes citas confirmadas", fontWeight = FontWeight.Bold)
                    ClinicButton("Agendar cita", { onAction(ClinicAction.Book) })
                }
            }
        }

        ClinicSection("Mis mascotas", "Ver todas (${demoPets.size})") { onPets(demoPets.first()) }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(demoPets, key = { it.name }) { pet ->
                ClinicCard(Modifier.width(220.dp), onClick = { onPets(pet) }) {
                    Column(Modifier.padding(10.dp)) {
                        Box {
                            Image(
                                painterResource(pet.photo), pet.name,
                                Modifier.fillMaxWidth().height(108.dp).clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                            )
                            Box(Modifier.align(Alignment.TopEnd).padding(6.dp)) { ClinicTag("Al día") }
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(pet.name, fontWeight = FontWeight.Bold)
                                Text(pet.breed, color = RegistrationMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            ClinicTag(pet.age)
                        }
                    }
                }
            }
        }
        ClinicSection("Accesos rápidos")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DashboardTile("✚", "Agendar cita", "Día y sede", Modifier.weight(1f)) { onAction(ClinicAction.Book) }
            DashboardTile("♣", "Mis mascotas", "Perfiles y salud", Modifier.weight(1f)) { onPets(demoPets.first()) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DashboardTile("▤", "Mis citas", "Historial y citas", Modifier.weight(1f)) { onAction(ClinicAction.Appointments) }
            DashboardTile("◎", "Mi perfil", "Datos y cuenta", Modifier.weight(1f)) { onAction(ClinicAction.Profile) }
        }
        ClinicSection("Servicios destacados", "Ver catálogo") { onAction(ClinicAction.Catalog) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DashboardTile("✚", "Consulta general", "Diagnóstico", Modifier.weight(1f)) { onAction(ClinicAction.Consultation) }
            DashboardTile("✦", "Vacunas", "Esquemas anuales", Modifier.weight(1f)) { onAction(ClinicAction.Vaccines) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DashboardTile("◇", "Odontología", "Profilaxis dental", Modifier.weight(1f)) { onAction(ClinicAction.Dental) }
            DashboardTile("✹", "Urgencias", "Atención prioritaria", Modifier.weight(1f)) { onAction(ClinicAction.Emergency) }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun NextAppointment(appointment: Appointment, onDetails: () -> Unit, onReschedule: () -> Unit) {
    val pet = appointment.pet
    ClinicCard(Modifier.fillMaxWidth(), color = ClinicTint) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "▣  PRÓXIMA CITA", Modifier.weight(1f), color = RegistrationTeal,
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                )
                ClinicTag("● Confirmada")
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painterResource(pet.photo), pet.name, Modifier.size(54.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("${pet.name}  ·  $appointmentClinic", fontWeight = FontWeight.Bold)
                    Text(appointment.service.title, color = RegistrationTeal, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${clinicDate(appointment.day, "d MMM")}, ${appointment.time}\n${appointment.service.doctor}",
                        style = MaterialTheme.typography.bodySmall, color = RegistrationMuted,
                    )
                }
            }
            HorizontalDivider(color = ClinicBorder)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClinicButton("Ver detalles", onDetails, Modifier.weight(1f))
                ClinicOutlineButton("Reprogramar", onReschedule, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DashboardTile(symbol: String, title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    ClinicCard(modifier, onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClinicSymbol(symbol)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, color = RegistrationMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

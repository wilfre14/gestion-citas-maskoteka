package com.proyectoFinal.maskoteka.presentation.screens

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
    pets: List<Pet> = demoPets,
    remote: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        // Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PawBadge()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                Text(
                    text = if (profileName.isBlank()) {
                        "¡Hola!"
                    } else {
                        "¡Hola, ${profileName.substringBefore(' ')}!"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = RegistrationInk
                )

                Text(
                    text = "Bienvenido a Maskoteka",
                    style = MaterialTheme.typography.bodySmall,
                    color = RegistrationMuted
                )
            }

            TextButton(
                onClick = {
                    onAction(ClinicAction.Notifications)
                }
            ) {
                Text(
                    text = "Avisos",
                    color = RegistrationTeal
                )
            }
        }

        // Próxima cita
        if (nextAppointment != null) {
            NextAppointment(
                appointment = nextAppointment,
                onDetails = {
                    onAppointmentDetails(nextAppointment)
                },
                onReschedule = {
                    onReschedule(nextAppointment)
                }
            )
        } else {
            ClinicCard(
                modifier = Modifier.fillMaxWidth(),
                color = ClinicTint
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No tienes citas confirmadas",
                        fontWeight = FontWeight.Bold
                    )

                    ClinicButton(
                        label = "Agendar cita",
                        onClick = {
                            onAction(ClinicAction.Book)
                        }
                    )
                }
            }
        }

        // Mis mascotas
        ClinicSection(
            title = "Mis mascotas",
            action = "Ver todas (${pets.size})",
            onAction = {
                val firstPet = pets.firstOrNull()

                if (firstPet != null) {
                    onPets(firstPet)
                } else {
                    onAction(ClinicAction.AddPet)
                }
            }
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(pets) { pet ->

                ClinicCard(
                    modifier = Modifier.width(220.dp),
                    onClick = {
                        onPets(pet)
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp)
                    ) {

                        // Imagen de respaldo para evitar errores
                        // al cargar recursos que no sean Drawable.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(108.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            ClinicPaw(RegistrationTeal)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = pet.name,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = pet.breed,
                                    color = RegistrationMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            ClinicTag(pet.age)
                        }
                    }
                }
            }
        }

        // Accesos rápidos
        ClinicSection(title = "Accesos rápidos")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DashboardTile(
                symbol = "✚",
                title = "Agendar cita",
                subtitle = "Día y sede",
                modifier = Modifier.weight(1f)
            ) {
                onAction(ClinicAction.Book)
            }

            DashboardTile(
                symbol = "♣",
                title = "Mis mascotas",
                subtitle = "Perfiles y salud",
                modifier = Modifier.weight(1f)
            ) {
                val firstPet = pets.firstOrNull()

                if (firstPet != null) {
                    onPets(firstPet)
                } else {
                    onAction(ClinicAction.AddPet)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DashboardTile(
                symbol = "▤",
                title = "Mis citas",
                subtitle = "Historial y citas",
                modifier = Modifier.weight(1f)
            ) {
                onAction(ClinicAction.Appointments)
            }

            DashboardTile(
                symbol = "◎",
                title = "Mi perfil",
                subtitle = "Datos y cuenta",
                modifier = Modifier.weight(1f)
            ) {
                onAction(ClinicAction.Profile)
            }
        }

        // Servicios destacados
        ClinicSection(
            title = "Servicios destacados",
            action = "Ver catálogo",
            onAction = {
                onAction(ClinicAction.Catalog)
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DashboardTile(
                symbol = "✚",
                title = "Consulta general",
                subtitle = "Diagnóstico",
                modifier = Modifier.weight(1f)
            ) {
                onAction(ClinicAction.Consultation)
            }

            DashboardTile(
                symbol = "✦",
                title = "Vacunas",
                subtitle = "Esquemas anuales",
                modifier = Modifier.weight(1f)
            ) {
                onAction(ClinicAction.Vaccines)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DashboardTile(
                symbol = "◇",
                title = "Odontología",
                subtitle = "Profilaxis dental",
                modifier = Modifier.weight(1f)
            ) {
                onAction(ClinicAction.Dental)
            }

            DashboardTile(
                symbol = "✹",
                title = "Urgencias",
                subtitle = "Atención prioritaria",
                modifier = Modifier.weight(1f)
            ) {
                onAction(ClinicAction.Emergency)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun NextAppointment(
    appointment: Appointment,
    onDetails: () -> Unit,
    onReschedule: () -> Unit
) {
    val pet = appointment.pet

    ClinicCard(
        modifier = Modifier.fillMaxWidth(),
        color = ClinicTint
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "▣  PRÓXIMA CITA",
                    modifier = Modifier.weight(1f),
                    color = RegistrationTeal,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                ClinicTag("● Confirmada")
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // Imagen de respaldo
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    ClinicPaw(RegistrationTeal)
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "${pet.name}  ·  ${appointment.site}",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = appointment.service.title,
                        color = RegistrationTeal,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "${clinicDate(appointment.day, "d MMM")}, ${appointment.time}\n${appointment.service.doctor}",
                        style = MaterialTheme.typography.bodySmall,
                        color = RegistrationMuted
                    )
                }
            }

            HorizontalDivider(color = ClinicBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClinicButton(
                    label = "Ver detalles",
                    onClick = onDetails,
                    modifier = Modifier.weight(1f)
                )

                ClinicOutlineButton(
                    label = "Reprogramar",
                    onClick = onReschedule,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DashboardTile(
    symbol: String,
    title: String,
    subtitle: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    ClinicCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClinicSymbol(symbol)

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = subtitle,
                    color = RegistrationMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}


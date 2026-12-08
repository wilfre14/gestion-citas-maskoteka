package com.proyectoFinal.maskoteka.presentation.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.presentation.common.*
import com.proyectoFinal.maskoteka.ui.theme.MaskotekaTheme

@Composable
internal fun PaymentConfirmationScreen(
    appointment: Appointment,
    onAppointments: () -> Unit,
    onHome: () -> Unit,
) {
    val context = LocalContext.current
    val pet = appointment.pet
    val code = appointment.reservationCode
    var copied by remember(appointment.id) { mutableStateOf(false) }
    var calendarUnavailable by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Surface(color = ClinicBackground, contentColor = RegistrationInk) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onAppointments,
                    modifier = Modifier.semantics { contentDescription = "Cerrar confirmación" },
                ) {
                    Text("×", style = MaterialTheme.typography.headlineSmall)
                }
                Text(
                    "Confirmación", Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(48.dp))
            }
        }
        HorizontalDivider(color = ClinicBorder)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier.size(86.dp).background(Color(0xFFD5F1E8), CircleShape).padding(5.dp)
                    .background(Color.White, CircleShape).padding(3.dp)
                    .background(Brush.linearGradient(listOf(Color(0xFF24C589), Color(0xFF058869))), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("✓", color = Color.White, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "¡Cita confirmada con éxito!", color = RegistrationInk, textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                )
                Text(
                    "Tu comprobante de demostración está disponible en Mis citas.",
                    color = RegistrationMuted, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium,
                )
            }
            ClinicCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(10.dp), color = ClinicBackground, contentColor = RegistrationInk) {
                        Row(
                            Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                "CÓD. RESERVA", color = RegistrationMuted,
                                style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold,
                            )
                            Text(code, Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            IconButton(
                                onClick = {
                                    context.getSystemService(ClipboardManager::class.java)
                                        ?.setPrimaryClip(ClipData.newPlainText("Reserva Maskoteka", code))
                                    copied = true
                                },
                                modifier = Modifier.semantics {
                                    contentDescription = if (copied) "Código copiado" else "Copiar código de reserva"
                                },
                            ) { Text(if (copied) "✓" else "▣", color = RegistrationTeal) }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppointmentPetPhoto(pet)
                        Column(Modifier.weight(1f)) {
                            Text(pet.name, fontWeight = FontWeight.Bold)
                            Text(pet.breed, color = RegistrationMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        ClinicTag(pet.species)
                    }
                    HorizontalDivider(color = ClinicBorder)
                    ConfirmationInfo("✚", "SERVICIO", appointment.service.title)
                    ConfirmationInfo("▣", "FECHA Y HORA", "${clinicDate(appointment.day, "EEEE d 'de' MMMM")} · ${appointment.time}")
                    ConfirmationInfo("◎", "ESPECIALISTA Y SEDE", "${appointment.service.doctor} · $appointmentClinic")
                    HorizontalDivider(color = ClinicBorder)
                    Row(
                        Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("PAGO SIMULADO", color = RegistrationMuted, style = MaterialTheme.typography.labelSmall)
                            Text(appointment.service.price, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        }
                        ClinicTag("Tarjeta de prueba •${demoCardNumber.takeLast(4)}")
                    }
                }
            }
            ClinicOutlineButton(
                "Añadir al calendario",
                {
                    calendarUnavailable = !openAppointmentCalendar(context, appointment)
                },
                Modifier.fillMaxWidth(),
            )
            if (calendarUnavailable) {
                Text("No hay una app de calendario disponible.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            ClinicButton("Ver mis citas", onAppointments, Modifier.fillMaxWidth())
            TextButton(onClick = onHome) {
                Text("Volver al inicio", color = RegistrationTeal, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ConfirmationInfo(symbol: String, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ClinicSymbol(symbol)
        Column(Modifier.weight(1f)) {
            Text(label, color = RegistrationMuted, style = MaterialTheme.typography.labelSmall)
            Text(value, color = RegistrationInk, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun openAppointmentCalendar(context: Context, appointment: Appointment): Boolean {
    val start = appointment.startsAtMillis
    val intent = Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI).apply {
        putExtra(CalendarContract.Events.TITLE, "Maskoteka · ${appointment.pet.name}")
        putExtra(CalendarContract.Events.EVENT_LOCATION, appointmentClinic)
        putExtra(
            CalendarContract.Events.DESCRIPTION,
            "${appointment.service.title}\n${appointment.service.doctor}\nReserva ${appointment.reservationCode}\nCita de demostración",
        )
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, start + appointment.service.minutes * 60_000L)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

@Preview(widthDp = 393, heightDp = 850, showBackground = true)
@Composable
private fun PaymentConfirmationPreview() {
    MaskotekaTheme {
        Surface(color = ClinicBackground) {
            PaymentConfirmationScreen(
                appointment = demoAppointments().first().copy(
                    service = AppointmentService.Checkup,
                    demoPaymentRecorded = true,
                ),
                onAppointments = {},
                onHome = {},
            )
        }
    }
}

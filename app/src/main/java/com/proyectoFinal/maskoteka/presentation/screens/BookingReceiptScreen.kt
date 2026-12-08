package com.proyectoFinal.maskoteka.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.presentation.common.*
import com.proyectoFinal.maskoteka.ui.theme.MaskotekaTheme

internal const val appointmentClinic = "Sede Norte"

@Composable
internal fun BookingReceiptScreen(
    pet: Pet,
    service: AppointmentService,
    day: Long,
    time: String,
    rescheduling: Boolean,
    showUnavailable: Boolean,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    site: String = appointmentClinic,
    busy: Boolean = false,
) {
    Column(Modifier.fillMaxSize()) {
        CheckoutHeader("Resumen de cita", onBack)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ClinicCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    listOf("Servicio", "Horario", "Confirmación").forEach { label ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(shape = CircleShape, color = RegistrationTeal, contentColor = Color.White) {
                                Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) { Text("✓") }
                            }
                            Text(label, style = MaterialTheme.typography.labelMedium, color = RegistrationTeal)
                        }
                    }
                }
            }
            ClinicCard(Modifier.fillMaxWidth()) {
                Column {
                    Surface(color = ClinicBackground, contentColor = RegistrationInk) {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AppointmentPetPhoto(pet)
                            Column(Modifier.weight(1f)) {
                                Text(pet.name, fontWeight = FontWeight.Bold)
                                Text("${pet.breed} · ${pet.age}", color = RegistrationMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            ClinicTag("Paciente")
                        }
                    }
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ReceiptDetail("✚", "SERVICIO", service.title, "${service.minutes} min de duración estimada")
                        HorizontalDivider(color = ClinicBorder)
                        ReceiptDetail("◎", "PROFESIONAL A CARGO", service.doctor, "Atención veterinaria")
                        HorizontalDivider(color = ClinicBorder)
                        ReceiptDetail("▣", "FECHA Y HORA", "${clinicDate(day, "EEEE d 'de' MMMM")}, $time", "Hora de Lima")
                        HorizontalDivider(color = ClinicBorder)
                        ReceiptDetail("◇", "SEDE DE ATENCIÓN", site, "Clínica veterinaria Maskoteka")
                    }
                }
            }
            if (!rescheduling) {
                ClinicCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Desglose de costos", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            Text("Tarifa del servicio", color = RegistrationMuted, style = MaterialTheme.typography.labelSmall)
                        }
                        HorizontalDivider(color = ClinicBorder)
                        if (service == AppointmentService.Checkup) {
                            ReceiptPrice("Consulta clínica general", "S/ 50.00")
                            ReceiptPrice("Vacuna séxtuple canina", "S/ 45.00")
                            ReceiptPrice("Descuento de fidelidad", "−S/ 10.00", RegistrationTeal)
                        } else {
                            ReceiptPrice(service.title, service.price)
                        }
                        Surface(
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                            color = ClinicBackground, contentColor = RegistrationInk,
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("TOTAL A PAGAR", Modifier.weight(1f), color = RegistrationMuted, style = MaterialTheme.typography.labelMedium)
                                Text(service.price, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            ClinicCard(Modifier.fillMaxWidth(), color = ClinicTint) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClinicSymbol("✓")
                    Text(
                        if (rescheduling) "La reprogramación conserva el estado de la cita y no genera otro cobro."
                        else "Revisa los datos y el importe antes de continuar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RegistrationMuted,
                    )
                }
            }
            if (showUnavailable) {
                Text("El horario dejó de estar disponible. Modifica los datos de la cita.", color = MaterialTheme.colorScheme.error)
            }
        }
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                ClinicButton(
                    if (busy) "Procesando…" else if (rescheduling) "Confirmar cambio" else "Confirmar y pagar (${service.price})",
                    onContinue, Modifier.fillMaxWidth(), enabled = !busy,
                )
                TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Modificar datos de la cita", color = RegistrationTeal)
                }
            }
        }
    }
}

@Composable
internal fun CheckoutHeader(title: String, onBack: () -> Unit, subtitle: String? = null) {
    Surface(color = Color.White, contentColor = RegistrationInk) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.semantics { contentDescription = "Volver" }) {
                Text("←", style = MaterialTheme.typography.titleLarge)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) Text(subtitle, color = RegistrationTeal, style = MaterialTheme.typography.labelSmall)
            }
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { RegistrationIcon(FormIcon.Lock) }
        }
    }
    HorizontalDivider(color = ClinicBorder)
}

@Composable
private fun ReceiptDetail(symbol: String, label: String, value: String, description: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ClinicSymbol(symbol)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = RegistrationMuted)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = RegistrationMuted)
        }
    }
}

@Composable
private fun ReceiptPrice(label: String, amount: String, color: Color = RegistrationInk) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.weight(1f), color = color, style = MaterialTheme.typography.bodySmall)
        Text(amount, color = color, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(widthDp = 393, heightDp = 900, showBackground = true)
@Composable
private fun BookingReceiptPreview() {
    MaskotekaTheme {
        Surface(color = ClinicBackground) {
            BookingReceiptScreen(demoPets.first(), AppointmentService.Checkup, clinicCalendar().timeInMillis, "10:30", false, false, {}, {})
        }
    }
}

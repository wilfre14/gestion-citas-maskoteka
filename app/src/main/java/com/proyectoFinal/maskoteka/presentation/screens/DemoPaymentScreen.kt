package com.proyectoFinal.maskoteka.presentation.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.data.apiMessage
import com.proyectoFinal.maskoteka.presentation.common.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.proyectoFinal.maskoteka.ui.theme.MaskotekaTheme

internal const val demoCardNumber = "4242424242424242"
internal const val rememberDemoCardKey = "remember_demo_card"

internal fun demoPaymentPreferences(context: Context) =
    context.getSharedPreferences("demo_payment", Context.MODE_PRIVATE)
private const val demoCardExpiry = "12/35"
private const val demoCardCode = "123"

internal fun isDemoCardValid(number: String, holder: String, expiry: String, code: String): Boolean =
    number.filterNot { it == ' ' } == demoCardNumber &&
        holder.isNotBlank() && expiry == demoCardExpiry && code == demoCardCode

private enum class PaymentMethod(val title: String, val symbol: String) {
    Card("Tarjeta déb./créd.", "▤"),
    Wallet("Yape / Plin", "▦"),
    Clinic("En clínica", "✚"),
}

@Composable
internal fun DemoPaymentScreen(
    pet: Pet,
    service: AppointmentService,
    canPayAtClinic: Boolean,
    onBack: () -> Unit,
    onComplete: suspend (AppointmentStatus) -> Boolean,
) {
    val context = LocalContext.current
    val preview = LocalInspectionMode.current
    val preferences = remember(context, preview) {
        if (preview) null else demoPaymentPreferences(context)
    }
    var method by rememberSaveable { mutableStateOf(PaymentMethod.Card) }
    var rememberDemoCard by remember { mutableStateOf(preferences?.getBoolean(rememberDemoCardKey, false) == true) }
    var number by remember { mutableStateOf(if (rememberDemoCard || preview) demoCardNumber else "") }
    var holder by remember { mutableStateOf(if (rememberDemoCard || preview) "CARLOS MENDOZA" else "") }
    var expiry by remember { mutableStateOf(if (rememberDemoCard || preview) demoCardExpiry else "") }
    var code by remember { mutableStateOf(if (preview) demoCardCode else "") }
    var invalid by remember { mutableStateOf(false) }
    var reservationUnavailable by remember { mutableStateOf(false) }
    var paymentError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    androidx.activity.compose.BackHandler(enabled = busy) {}

    fun complete(status: AppointmentStatus) {
        if (busy) return
        busy = true
        paymentError = null
        scope.launch {
            try {
                reservationUnavailable = !onComplete(status)
                if (!reservationUnavailable && status == AppointmentStatus.Confirmed) {
                    preferences?.edit()?.putBoolean(rememberDemoCardKey, rememberDemoCard)?.apply()
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (failure: Exception) {
                paymentError = apiMessage(failure)
            } finally {
                busy = false
            }
        }
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        CheckoutHeader("Pago de la cita", { if (!busy) onBack() }, subtitle = "Modo demostración")
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ClinicCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClinicSymbol("✚")
                    Column(Modifier.weight(1f)) {
                        Text("SERVICIO AGENDADO", style = MaterialTheme.typography.labelSmall, color = RegistrationMuted)
                        Text("Cita veterinaria · ${pet.name}", fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Total a pagar", style = MaterialTheme.typography.labelSmall, color = RegistrationMuted)
                        Text(service.price, color = RegistrationTeal, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text("Método de pago", color = RegistrationInk, fontWeight = FontWeight.Bold)
            Row(
                Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PaymentMethod.entries.forEach { option ->
                    val selected = option == method
                    Surface(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                            .selectable(selected, role = Role.RadioButton, onClick = {
                                method = option
                                reservationUnavailable = false
                            }),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) ClinicTint else Color.White,
                        contentColor = if (selected) RegistrationTeal else RegistrationInk,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) RegistrationTeal else ClinicBorder),
                    ) {
                        Column(
                            Modifier.heightIn(min = 64.dp).padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(option.symbol, fontWeight = FontWeight.Bold)
                            Text(option.title, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            when (method) {
                PaymentMethod.Card -> {
                    DemoCardPreview(expiry, number)
                    ClinicCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("Usa solo datos de prueba.", Modifier.weight(1f), color = RegistrationMuted, style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = {
                                    number = demoCardNumber
                                    holder = "CARLOS MENDOZA"
                                    expiry = demoCardExpiry
                                    code = demoCardCode
                                    invalid = false
                                }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                                    Text("Rellenar tarjeta demo", color = RegistrationTeal, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            DemoPaymentField(
                                "Número de tarjeta", number.chunked(4).joinToString(" "),
                                { number = it.filter(Char::isDigit).take(16); invalid = false },
                                "4242 4242 4242 4242", KeyboardType.Number,
                                showError = invalid && number != demoCardNumber,
                            )
                            DemoPaymentField(
                                "Nombre del titular", holder,
                                { holder = it.take(60); invalid = false },
                                "CARLOS MENDOZA", KeyboardType.Text,
                                showError = invalid && holder.isBlank(),
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DemoPaymentField(
                                    "Vencimiento", expiry,
                                    {
                                        val digits = it.filter(Char::isDigit).take(4)
                                        expiry = if (digits.length > 2) digits.take(2) + "/" + digits.drop(2) else digits
                                        invalid = false
                                    },
                                    "MM/AA", KeyboardType.Number, Modifier.weight(1f),
                                    showError = invalid && expiry != demoCardExpiry,
                                )
                                DemoPaymentField(
                                    "Código (CVV)", code,
                                    { code = it.filter(Char::isDigit).take(3); invalid = false },
                                    "123", KeyboardType.NumberPassword, Modifier.weight(1f),
                                    showError = invalid && code != demoCardCode, secret = true,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    rememberDemoCard, { rememberDemoCard = it },
                                    colors = CheckboxDefaults.colors(checkedColor = RegistrationTeal),
                                )
                                Text("Recordar tarjeta de prueba", color = RegistrationMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            if (invalid) {
                                Text("Usa los datos de la tarjeta de prueba para simular el pago.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    ClinicButton(if (busy) "Procesando…" else "Pagar ${service.price}", {
                        if (isDemoCardValid(number, holder, expiry, code)) complete(AppointmentStatus.Confirmed)
                        else invalid = true
                    }, Modifier.fillMaxWidth(), enabled = !busy)
                    Text(
                        "Simulación local. No se realiza ningún cargo.",
                        Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = RegistrationMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                PaymentMethod.Wallet -> PaymentMethodNotice("Yape y Plin requieren una pasarela de pago. Para continuar, selecciona la tarjeta de prueba.")
                PaymentMethod.Clinic -> {
                    PaymentMethodNotice("El pago quedará pendiente para la atención en clínica.")
                    if (canPayAtClinic) {
                        ClinicButton("Reservar y pagar en clínica", {
                            complete(AppointmentStatus.PendingPayment)
                        }, Modifier.fillMaxWidth(), enabled = !busy)
                    }
                }
            }
            paymentError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (reservationUnavailable) {
                Text("El horario dejó de estar disponible. Vuelve al resumen para elegir otro.", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun DemoCardPreview(expiry: String, number: String) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF03534F), Color(0xFF23A397)))).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(33.dp, 23.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFFF4CF73)))
        Text(
            "••••  ••••  ••••  ${if (number.length == 16) number.takeLast(4) else "••••"}",
            color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("TARJETA DE PRUEBA", color = Color.White, style = MaterialTheme.typography.labelSmall)
            Text(expiry.ifEmpty { "MM/AA" }, color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun DemoPaymentField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    type: KeyboardType,
    modifier: Modifier = Modifier,
    showError: Boolean = false,
    secret: Boolean = false,
) {
    OutlinedTextField(
        value = value, onValueChange = onChange, modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder, color = RegistrationMuted) },
        keyboardOptions = KeyboardOptions(keyboardType = type),
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = true, isError = showError, shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ClinicBackground, unfocusedContainerColor = ClinicBackground,
            errorContainerColor = ClinicBackground,
            focusedBorderColor = RegistrationTeal, unfocusedBorderColor = ClinicBorder,
            focusedLabelColor = RegistrationTeal, unfocusedLabelColor = RegistrationMuted,
            focusedTextColor = RegistrationInk, unfocusedTextColor = RegistrationInk,
        ),
    )
}

@Composable
private fun PaymentMethodNotice(message: String) {
    ClinicCard(Modifier.fillMaxWidth()) {
        Text(message, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = RegistrationMuted)
    }
}

@Preview(widthDp = 393, heightDp = 900, showBackground = true)
@Composable
private fun DemoPaymentPreview() {
    MaskotekaTheme {
        Surface(color = ClinicBackground) {
            DemoPaymentScreen(demoPets.first(), AppointmentService.Checkup, true, {}, { false })
        }
    }
}

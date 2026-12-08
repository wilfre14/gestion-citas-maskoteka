package com.proyectoFinal.maskoteka.presentation.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.data.*
import com.proyectoFinal.maskoteka.presentation.common.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.UUID

@Composable
internal fun RemoteClinicScreen(session: ApiSession, onLogout: () -> Unit) {
    val context = LocalContext.current
    val api = remember(session) { MaskotekaApi(token = session.token) }
    val preferences = remember(context, session.id) {
        val accountKey = UUID.nameUUIDFromBytes(session.id.toByteArray())
        context.getSharedPreferences("maskoteka_account_$accountKey", Context.MODE_PRIVATE)
    }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableStateOf(ClinicTab.Home) }
    var petId by rememberSaveable { mutableStateOf<String?>(null) }
    var profile by remember(session) {
        mutableStateOf(DemoProfile(
            name = session.name,
            mobile = "",
            location = "",
            reminders = preferences.getBoolean("reminders", true),
            surname = session.surname,
        ))
    }
    var pets by remember { mutableStateOf<List<RemotePet>>(emptyList()) }
    var services by remember { mutableStateOf<List<AppointmentService>>(emptyList()) }
    var appointments by remember { mutableStateOf<List<Appointment>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var errors by remember { mutableStateOf<List<String>>(emptyList()) }
    var booking by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Appointment?>(null) }
    var payment by remember { mutableStateOf<Appointment?>(null) }
    var receipt by remember { mutableStateOf<Appointment?>(null) }
    var details by remember { mutableStateOf<Appointment?>(null) }
    var cancel by remember { mutableStateOf<Appointment?>(null) }
    var addPet by rememberSaveable { mutableStateOf(false) }
    var editPet by remember { mutableStateOf<RemotePet?>(null) }
    var mutationError by remember { mutableStateOf<String?>(null) }
    var action by remember { mutableStateOf<ClinicAction?>(null) }

    fun paidIds(): Set<String> = preferences.getStringSet("paid_citas", emptySet()).orEmpty()

    suspend fun refresh() = coroutineScope {
        loading = true
        try {
            val userResponse = async { apiResult { api.user(session.id) } }
            val petResponse = async {
                apiResult {
                    val records = api.pets(session.id)
                    withContext(Dispatchers.IO) {
                        records.mapNotNull { record ->
                            record.toRemotePet()?.let { remotePet ->
                                val file = petPhotoFile(context, session.id, remotePet.id)
                                remotePet.copy(pet = remotePet.pet.copy(photoFile = file.takeIf { it.isFile }))
                            }
                        }
                    }
                }
            }
            val serviceResponse = async { apiResult { api.services() } }
            val appointmentResponse = async { apiResult { api.appointments(session.id) } }
            val failed = mutableListOf<String>()
            userResponse.await().onSuccess {
                profile = it.toProfile(session, profile.reminders)
            }.onFailure { failed += "Perfil: ${apiMessage(it)}" }
            petResponse.await().onSuccess { pets = it }.onFailure { failed += "Mascotas: ${apiMessage(it)}" }
            var serviceCatalog = services
            serviceResponse.await().onSuccess { records ->
                serviceCatalog = records.mapNotNull { it.toRemoteService() }
                services = records.filter { it.text("estado").isBlank() || it.text("estado").equals("activo", true) }
                    .mapNotNull { it.toRemoteService() }
            }.onFailure { failed += "Servicios: ${apiMessage(it)}" }
            appointmentResponse.await().onSuccess { records ->
                val paid = paidIds()
                appointments = records.mapNotNull { it.toRemoteAppointment(pets, serviceCatalog, paid) }
            }.onFailure { failed += "Citas: ${apiMessage(it)}" }
            errors = failed
        } finally {
            loading = false
        }
    }

    fun mutate(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        mutationError = null
        scope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                val message = apiMessage(failure)
                mutationError = message
                snackbar.currentSnackbarData?.dismiss()
                launch { snackbar.showSnackbar(message) }
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(api) { refresh() }

    fun openBooking(appointment: Appointment? = null) {
        if (appointment == null && pets.isEmpty()) {
            tab = ClinicTab.Pets
        } else if (appointment == null && services.isEmpty()) {
            action = ClinicAction.Catalog
        } else if (appointment != null && pets.none { it.id == appointment.remotePetId }) {
            scope.launch { snackbar.showSnackbar("La mascota de esta cita no está disponible en tu cuenta.") }
        } else {
            editing = appointment
            booking = true
        }
    }

    fun handleAction(selected: ClinicAction) {
        when (selected) {
            ClinicAction.Appointments -> tab = ClinicTab.Appointments
            ClinicAction.Book -> openBooking()
            ClinicAction.Profile -> tab = ClinicTab.Profile
            ClinicAction.AddPet -> { mutationError = null; addPet = true }
            else -> action = selected
        }
    }

    fun closeReceipt(destination: ClinicTab) {
        receipt = null
        tab = destination
    }

    BackHandler(enabled = busy || receipt != null || payment != null || booking || tab != ClinicTab.Home) {
        if (!busy) when {
            receipt != null -> closeReceipt(ClinicTab.Appointments)
            payment != null -> payment = null
            booking -> booking = false
            else -> tab = ClinicTab.Home
        }
    }

    val selectedPet = pets.firstOrNull { it.id == petId } ?: pets.firstOrNull()
    val showingFlow = booking || payment != null || receipt != null
    Scaffold(
        containerColor = ClinicBackground,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { if (!showingFlow) ClinicNavigationBar(tab) { tab = it } },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            val confirmed = receipt
            val payable = payment
            when {
                confirmed != null -> PaymentConfirmationScreen(
                    confirmed,
                    onAppointments = { closeReceipt(ClinicTab.Appointments) },
                    onHome = { closeReceipt(ClinicTab.Home) },
                )
                payable != null -> key(payable.id) {
                    DemoPaymentScreen(
                        payable.pet, payable.service,
                        canPayAtClinic = true,
                        onBack = { payment = null; tab = ClinicTab.Appointments },
                        onComplete = { status ->
                            if (status == AppointmentStatus.Confirmed) {
                                val key = "payment_pending_${payable.id}"
                                if (preferences.getBoolean(key, false)) {
                                    throw ApiException(0, "Un intento anterior quedó sin confirmar. Verifica el pago con la clínica antes de repetirlo.")
                                }
                                preferences.edit().putBoolean(key, true).apply()
                                try {
                                    api.pay(payable.id, session.id, payable.service.amount)
                                } catch (failure: ApiException) {
                                    if (failure.status in listOf(400, 401, 403, 404, 422, 429)) {
                                        preferences.edit().remove(key).apply()
                                        throw failure
                                    }
                                    throw ApiException(failure.status, "No se pudo verificar el resultado del pago. Consulta con la clínica antes de reintentar.")
                                } catch (_: IOException) {
                                    throw ApiException(0, "Se perdió la respuesta del pago. Consulta con la clínica antes de reintentar.")
                                }
                                preferences.edit().remove(key)
                                    .putStringSet("paid_citas", paidIds() + payable.id).apply()
                                val updated = payable.copy(status = status, demoPaymentRecorded = true)
                                appointments = appointments.map { if (it.id == updated.id) updated else it }
                                receipt = updated
                            }
                            payment = null
                            tab = ClinicTab.Appointments
                            true
                        },
                    )
                }
                booking -> RemoteBookingScreen(
                    api, pets, services, selectedPet?.id, editing, busy,
                    onClose = { booking = false },
                    onSubmit = { pet, service, slot ->
                        mutate {
                            val fresh = api.availability(slot.date).mapNotNull { it.toRemoteSlot() }
                            if (fresh.none { it.copy(capacity = slot.capacity) == slot && it.startsAtMillis > System.currentTimeMillis() }) {
                                throw ApiException(409, "El horario cambió. Vuelve a consultar la disponibilidad.")
                            }
                            val current = editing
                            if (appointments.any {
                                    it.id != current?.id && it.remotePetId == pet.id && it.day == slot.day &&
                                        it.time == slot.time && it.status.isActive
                                }) {
                                throw ApiException(409, "Esta mascota ya tiene una cita a esa hora.")
                            }
                            if (current != null) {
                                api.reschedule(current.id, slot.date, slot.time, slot.site)
                                appointments = appointments.map {
                                    if (it.id == current.id) it.copy(day = slot.day, time = slot.time, site = slot.site) else it
                                }
                            } else {
                                val id = try {
                                    api.createAppointment(session.id, pet.id, service.name, slot.veterinarian, slot.date, slot.time, slot.site, service.amount)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (failure: IOException) {
                                    if (failure is ApiException && failure.status in 400..499) throw failure
                                    booking = false
                                    tab = ClinicTab.Appointments
                                    refresh()
                                    throw ApiException(0, "La API no confirmó la reserva. Revisa Mis citas antes de intentar reservar nuevamente.")
                                }
                                val created = Appointment(
                                    id, 0, service, slot.day, slot.time, AppointmentStatus.PendingPayment,
                                    remotePet = pet.pet, site = slot.site, veterinarianId = slot.veterinarian, remotePetId = pet.id,
                                )
                                appointments = appointments + created
                                payment = created
                            }
                            booking = false
                            tab = ClinicTab.Appointments
                        }
                    },
                )
                else -> {
                    if (loading || busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (errors.isNotEmpty()) {
                        ClinicCard(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                            Row(Modifier.padding(8.dp)) {
                                Text(
                                    errors.joinToString("\n"), Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall,
                                )
                                TextButton(onClick = { scope.launch { refresh() } }, enabled = !loading && !busy) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (tab) {
                            ClinicTab.Home -> DashboardScreen(
                                nextAppointment = appointments.filter {
                                    it.status == AppointmentStatus.Confirmed && it.startsAtMillis > System.currentTimeMillis()
                                }.minByOrNull { it.startsAtMillis },
                                profileName = profile.name,
                                onAppointmentDetails = { details = it },
                                onReschedule = { openBooking(it) },
                                onPets = { entry -> petId = pets.firstOrNull { it.pet == entry }?.id; tab = ClinicTab.Pets },
                                onAction = ::handleAction,
                                pets = pets.map { it.pet }, remote = true,
                            )
                            ClinicTab.Pets -> if (selectedPet == null) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ClinicSection("Mis mascotas")
                                    Text(if (loading) "Consultando mascotas…" else "No hay mascotas para mostrar.")
                                    ClinicButton("Añadir mascota", { mutationError = null; addPet = true }, enabled = !busy)
                                }
                            } else PetsScreen(
                                selectedPet.pet, { entry -> petId = pets.firstOrNull { it.pet == entry }?.id },
                                ::handleAction, { openBooking() },
                                { scope.launch { snackbar.showSnackbar("La API no ofrece historial clínico.") } },
                                pets = pets.map { it.pet }, remote = true,
                                onEdit = { mutationError = null; editPet = selectedPet },
                            )
                            ClinicTab.Appointments -> AppointmentsScreen(
                                appointments, { openBooking() }, { details = it }, { openBooking(it) },
                                {
                                    if (it.paymentAmountKnown) payment = it
                                    else scope.launch { snackbar.showSnackbar("La API no devolvió un importe válido para esta cita.") }
                                },
                                { action = ClinicAction.UrgentHelp }, { tab = ClinicTab.Profile },
                            )
                            ClinicTab.Profile -> ProfileScreen(
                                profile = profile,
                                onSave = { next ->
                                    if (next.name == profile.name && next.mobile == profile.mobile) {
                                        preferences.edit().putBoolean("reminders", next.reminders).apply()
                                        profile = next
                                    } else mutate {
                                        api.updateUser(session.id, next.name, next.mobile)
                                        profile = next
                                    }
                                },
                                onPets = { tab = ClinicTab.Pets },
                                onLogout = onLogout,
                                email = session.email, pets = pets.map { it.pet }, remote = true,
                            )
                        }
                    }
                }
            }
        }
    }

    if (addPet || editPet != null) {
        val editingPet = editPet
        RemotePetDialog(editingPet, busy, mutationError, { if (!busy) { addPet = false; editPet = null } }) { name, species, breed, age, sex, weight, photo ->
            mutate {
                val photoSaved = if (editingPet == null) {
                    withContext(Dispatchers.IO) {
                        val pending = photo?.let { stagePetPhoto(context, session.id, it) }
                        try {
                            val id = api.addPet(session.id, name, species, breed, age, sex, weight)
                            pending == null || (id.isNotBlank() && pending.renameTo(petPhotoFile(context, session.id, id)))
                        } finally {
                            pending?.delete()
                        }
                    }
                } else {
                    api.updatePet(editingPet.id, name, age, weight)
                    true
                }
                addPet = false
                editPet = null
                tab = ClinicTab.Pets
                refresh()
                if (!photoSaved) {
                    scope.launch { snackbar.showSnackbar("La mascota se registró, pero no se pudo guardar su foto.") }
                }
            }
        }
    }
    details?.let { appointment ->
        AlertDialog(
            onDismissRequest = { details = null },
            title = { Text("Detalle de cita") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${appointment.pet.name} · ${appointment.service.title}")
                    Text("${clinicDate(appointment.day, "EEEE d 'de' MMMM")} · ${appointment.time} · ${appointment.site}")
                    Text(appointment.status.label)
                    if (appointment.demoPaymentRecorded) TextButton(onClick = { details = null; receipt = appointment }) {
                        Text("Ver comprobante")
                    }
                    if (appointment.status.isActive) {
                        TextButton(onClick = { details = null; openBooking(appointment) }) { Text("Reprogramar") }
                        TextButton(onClick = { details = null; cancel = appointment }) { Text("Cancelar cita") }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { details = null }) { Text("Cerrar") } },
        )
    }
    cancel?.let { appointment ->
        AlertDialog(
            onDismissRequest = { if (!busy) cancel = null },
            title = { Text("¿Cancelar la cita de ${appointment.pet.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    mutate {
                        api.cancelAppointment(appointment.id)
                        appointments = appointments.map {
                            if (it.id == appointment.id) it.copy(status = AppointmentStatus.Cancelled) else it
                        }
                        cancel = null
                    }
                }, enabled = !busy) { Text("Confirmar cancelación") }
            },
            dismissButton = { TextButton(onClick = { cancel = null }, enabled = !busy) { Text("Volver") } },
        )
    }
    action?.let { selected ->
        val catalog = selected in listOf(ClinicAction.Catalog, ClinicAction.Consultation, ClinicAction.Vaccines, ClinicAction.Dental, ClinicAction.Emergency)
        AlertDialog(
            onDismissRequest = { action = null },
            title = { Text(if (catalog) "Servicios de Maskoteka" else selected.label) },
            text = {
                if (catalog) {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (services.isEmpty()) Text("No hay servicios para mostrar. Actualiza el catálogo.")
                        services.forEach { Text("${it.title} · ${it.price} · ${it.minutes} min") }
                    }
                } else Text(selected.message)
            },
            confirmButton = { TextButton(onClick = { action = null }) { Text("Cerrar") } },
        )
    }
}

private suspend fun <T> apiResult(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (failure: Exception) {
    Result.failure(failure)
}

@Composable
private fun RemotePetDialog(
    existing: RemotePet?,
    busy: Boolean,
    error: String?,
    onClose: () -> Unit,
    onSave: (String, String, String, Int, String, Double, Uri?) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(existing?.pet?.name.orEmpty()) }
    var species by rememberSaveable { mutableStateOf(existing?.pet?.species ?: "Canino") }
    var breed by rememberSaveable { mutableStateOf(existing?.pet?.breed.orEmpty()) }
    var age by rememberSaveable { mutableStateOf(existing?.pet?.age.orEmpty().substringBefore(' ').takeIf { it.toIntOrNull() != null }.orEmpty()) }
    var sex by rememberSaveable { mutableStateOf(existing?.pet?.sex ?: "Macho") }
    var weight by rememberSaveable { mutableStateOf(existing?.pet?.weight.orEmpty().substringBefore(' ').takeIf { it.toDoubleOrNull() != null }.orEmpty()) }
    var photo by rememberSaveable { mutableStateOf<Uri?>(null) }
    var photoMenu by remember { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) photo = uri
    }
    val years = age.toIntOrNull()
    val kilograms = weight.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(if (existing == null) "Añadir mascota" else "Editar mascota") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, singleLine = true)
                if (existing == null) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Canino", "Felino").forEach { FilterChip(it == species, { species = it }, { Text(it) }) }
                }
                if (existing == null) OutlinedTextField(breed, { breed = it }, label = { Text("Raza") }, singleLine = true)
                OutlinedTextField(
                    age, { age = it }, label = { Text("Edad (años)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                if (existing == null) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Macho", "Hembra").forEach { FilterChip(it == sex, { sex = it }, { Text(it) }) }
                }
                OutlinedTextField(
                    weight, { weight = it }, label = { Text("Peso (kg)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (existing == null) {
                    Box {
                        OutlinedButton(onClick = { photoMenu = true }, enabled = !busy) {
                            Text(if (photo == null) "Foto de la mascota (opcional) ▾" else "Foto seleccionada ▾")
                        }
                        DropdownMenu(expanded = photoMenu, onDismissRequest = { photoMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(if (photo == null) "Buscar imagen en archivos" else "Cambiar imagen desde archivos") },
                                onClick = {
                                    photoMenu = false
                                    photoPicker.launch(arrayOf("image/*"))
                                },
                            )
                            if (photo != null) DropdownMenuItem(
                                text = { Text("Quitar imagen") },
                                onClick = { photo = null; photoMenu = false },
                            )
                        }
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (years != null && kilograms != null) onSave(name.trim(), species, breed.trim(), years, sex, kilograms, photo) },
                enabled = !busy && name.isNotBlank() && (existing != null || breed.isNotBlank()) && years != null && years >= 0 && kilograms != null,
            ) { Text(if (busy) "Guardando…" else "Guardar") }
        },
        dismissButton = { TextButton(onClick = onClose, enabled = !busy) { Text("Cerrar") } },
    )
}

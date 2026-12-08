package com.proyectoFinal.maskoteka.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.presentation.common.*
import com.proyectoFinal.maskoteka.ui.theme.MaskotekaTheme
import java.util.UUID

internal enum class ClinicAction(val label: String, val message: String = "") {
    Notifications("Avisos", "Estás al día con tus avisos."),
    Appointments("Mis citas"),
    Book("Agendar cita"),
    AddPet("Añadir mascota", "El alta de mascotas estará disponible cuando se conecte el servicio de registro."),
    Profile("Mi perfil"),
    Catalog("Servicios de Maskoteka", "Consulta general, vacunas, odontología y urgencias."),
    Consultation("Consulta general", "Evaluación veterinaria, diagnóstico y recomendaciones de cuidado."),
    Vaccines("Vacunas", "Revisión y seguimiento del esquema de vacunación."),
    Dental("Odontología", "Evaluación bucal y profilaxis dental."),
    Emergency("Urgencias", "Atención prioritaria para emergencias veterinarias."),
    UrgentHelp("Asistencia veterinaria", "La línea de asistencia de la clínica aún no tiene un número configurado."),
    History("Historial médico"),
}

internal enum class ClinicTab { Home, Pets, Appointments, Profile }

@Composable
internal fun ClinicScreen(
    onLogout: () -> Unit,
    initialTab: ClinicTab = ClinicTab.Home,
    initialBooking: Boolean = false,
) {
    val context = LocalContext.current
    val preview = LocalInspectionMode.current
    val store = remember(context, preview) { if (preview) null else AppointmentStore(context) }
    var appointments by remember(store) { mutableStateOf(store?.load() ?: demoAppointments()) }
    val profileStore = remember(context, preview) { if (preview) null else DemoProfileStore(context) }
    var profile by remember(profileStore) { mutableStateOf(profileStore?.load() ?: DemoProfile()) }
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    var selectedPet by rememberSaveable { mutableStateOf(0) }
    var action by rememberSaveable { mutableStateOf<ClinicAction?>(null) }
    var booking by rememberSaveable { mutableStateOf(initialBooking) }
    var bookingPet by rememberSaveable { mutableStateOf(0) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var paymentId by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmationId by rememberSaveable { mutableStateOf<String?>(null) }
    var profileFromBooking by rememberSaveable { mutableStateOf(false) }
    val screenState = rememberSaveableStateHolder()
    val pet = demoPets[selectedPet]
    val snackbar = remember { SnackbarHostState() }
    var savedNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(savedNotice) {
        val message = savedNotice ?: return@LaunchedEffect
        snackbar.showSnackbar(message)
        savedNotice = null
    }

    fun saveProfile(updated: DemoProfile) {
        profileStore?.save(updated)
        profile = updated
    }

    fun openProfilePets() {
        selectedPet = 0
        tab = ClinicTab.Pets
    }

    fun openBooking(petIndex: Int = 0, appointment: Appointment? = null) {
        screenState.removeState("booking-flow")
        bookingPet = petIndex
        editingId = appointment?.id
        booking = true
    }

    fun handleAction(selected: ClinicAction) {
        when (selected) {
            ClinicAction.Appointments -> tab = ClinicTab.Appointments
            ClinicAction.Book -> openBooking()
            ClinicAction.Profile -> tab = ClinicTab.Profile
            else -> action = selected
        }
    }

    val pendingPayment = appointments.firstOrNull {
        it.id == paymentId && it.status == AppointmentStatus.PendingPayment
    }

    val confirmation = appointments.firstOrNull { it.id == confirmationId && it.demoPaymentRecorded }

    fun closeConfirmation(destination: ClinicTab) {
        confirmationId = null
        tab = destination
    }

    BackHandler(enabled = booking || pendingPayment != null || confirmation != null || tab != ClinicTab.Home) {
        when {
            profileFromBooking -> profileFromBooking = false
            confirmation != null -> closeConfirmation(ClinicTab.Appointments)
            pendingPayment != null -> paymentId = null
            booking -> booking = false
            else -> tab = ClinicTab.Home
        }
    }

    Scaffold(
        containerColor = ClinicBackground,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (!booking && pendingPayment == null && confirmation == null) {
                ClinicNavigationBar(tab) { tab = it }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            if (profileFromBooking) {
                ProfileScreen(
                    profile = profile,
                    onSave = ::saveProfile,
                    onPets = {
                        profileFromBooking = false
                        booking = false
                        openProfilePets()
                    },
                    onLogout = onLogout,
                    onBack = { profileFromBooking = false },
                )
            } else if (confirmation != null) {
                PaymentConfirmationScreen(
                    appointment = confirmation,
                    onAppointments = { closeConfirmation(ClinicTab.Appointments) },
                    onHome = { closeConfirmation(ClinicTab.Home) },
                )
            } else if (pendingPayment != null) {
                DemoPaymentScreen(
                    pet = pendingPayment.pet,
                    service = pendingPayment.service,
                    canPayAtClinic = false,
                    onBack = { paymentId = null },
                    onComplete = { status ->
                        val updated = appointments.map {
                            if (it.id == pendingPayment.id) it.copy(
                                status = status,
                                demoPaymentRecorded = status == AppointmentStatus.Confirmed,
                            ) else it
                        }
                        store?.save(updated)
                        appointments = updated
                        paymentId = null
                        confirmationId = pendingPayment.id
                        true
                    },
                )
            } else if (booking) {
                val existing = appointments.firstOrNull { it.id == editingId }
                screenState.SaveableStateProvider("booking-flow") {
                    BookingScreen(
                        appointments = appointments,
                        existing = existing,
                        initialPet = bookingPet,
                        onBack = { booking = false },
                        onConfirm = { petIndex, service, day, time, status ->
                            val slot = appointmentSlots.firstOrNull { it.time == time }
                            if (slot == null || remainingCapacity(appointments, day, slot, petIndex, existing?.id) <= 0) {
                                false
                            } else {
                                val updated = existing?.copy(day = day, time = time) ?: Appointment(
                                    UUID.randomUUID().toString(), petIndex, service, day, time, status,
                                    demoPaymentRecorded = status == AppointmentStatus.Confirmed,
                                )
                                val next = if (existing == null) appointments + updated else appointments.map {
                                    if (it.id == updated.id) updated else it
                                }
                                store?.save(next)
                                appointments = next
                                tab = ClinicTab.Appointments
                                booking = false
                                if (existing == null && updated.demoPaymentRecorded) {
                                    confirmationId = updated.id
                                } else {
                                    savedNotice = if (existing != null) "Cita reprogramada" else "Cita agendada · pago en clínica"
                                }
                                true
                            }
                        },
                        onNotifications = { action = ClinicAction.Notifications },
                        onProfile = { profileFromBooking = true },
                    )
                }
            } else {
                screenState.SaveableStateProvider(tab.name) {
                    when (tab) {
                        ClinicTab.Pets -> PetsScreen(
                            pet = pet,
                            onSelectPet = { selectedPet = demoPets.indexOf(it) },
                            onAction = ::handleAction,
                            onBooking = { openBooking(selectedPet) },
                            onHistory = { action = ClinicAction.History },
                        )
                        ClinicTab.Appointments -> AppointmentsScreen(
                            appointments = appointments,
                            onBook = { openBooking() },
                            onDetails = { detailId = it.id },
                            onReschedule = { openBooking(it.petIndex, it) },
                            onPayment = { paymentId = it.id },
                            onUrgentHelp = { action = ClinicAction.UrgentHelp },
                            onProfile = { tab = ClinicTab.Profile },
                        )
                        ClinicTab.Profile -> ProfileScreen(
                            profile = profile,
                            onSave = ::saveProfile,
                            onPets = ::openProfilePets,
                            onLogout = onLogout,
                        )
                        ClinicTab.Home -> DashboardScreen(
                            profileName = profile.name,
                            nextAppointment = appointments
                                .filter {
                                    it.status == AppointmentStatus.Confirmed &&
                                        it.day >= clinicCalendar().timeInMillis
                                }
                                .minWithOrNull(compareBy<Appointment> { it.day }.thenBy { it.time }),
                            onAppointmentDetails = { detailId = it.id },
                            onReschedule = { openBooking(it.petIndex, it) },
                            onPets = {
                                selectedPet = demoPets.indexOf(it)
                                tab = ClinicTab.Pets
                            },
                            onAction = ::handleAction,
                        )
                    }
                }
            }
        }
    }

    action?.let { current ->
        val message = if (current == ClinicAction.History) {
            pet.history.joinToString("\n\n") { "${it.title} · ${it.date}\n${it.doctor}" }
        } else current.message
        AlertDialog(
            onDismissRequest = { action = null },
            title = { Text(current.label) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { action = null }) { Text("Cerrar") } },
        )
    }
    appointments.firstOrNull { it.id == detailId }?.let { appointment ->
        AlertDialog(
            onDismissRequest = { detailId = null },
            title = { Text("Detalle de cita") },
            text = {
                Text(
                    "${appointment.pet.name} · ${appointment.service.title}\n" +
                        "${clinicDate(appointment.day, "EEEE d 'de' MMMM")} · ${appointment.time}\n" +
                        "${appointment.service.doctor} · $appointmentClinic\n${appointment.status.label}",
                )
            },
            confirmButton = { TextButton(onClick = { detailId = null }) { Text("Cerrar") } },
            dismissButton = if (appointment.demoPaymentRecorded) {
                {
                    TextButton(onClick = {
                        detailId = null
                        confirmationId = appointment.id
                    }) { Text("Ver comprobante") }
                }
            } else null,
        )
    }
}

@Composable
internal fun ClinicNavigationBar(tab: ClinicTab, select: (ClinicTab) -> Unit) {
    NavigationBar(containerColor = ClinicBackground, tonalElevation = 0.dp) {
        val colors = NavigationBarItemDefaults.colors(
            selectedIconColor = RegistrationTeal,
            selectedTextColor = RegistrationTeal,
            indicatorColor = ClinicTint,
            unselectedIconColor = RegistrationMuted,
            unselectedTextColor = RegistrationMuted,
        )
        NavigationBarItem(tab == ClinicTab.Home, { select(ClinicTab.Home) }, { Text("⌂") }, label = { Text("Inicio") }, colors = colors)
        NavigationBarItem(
            tab == ClinicTab.Pets, { select(ClinicTab.Pets) },
            { ClinicPaw(if (tab == ClinicTab.Pets) RegistrationTeal else RegistrationMuted) },
            label = { Text("Mascotas") }, colors = colors,
        )
        NavigationBarItem(tab == ClinicTab.Appointments, { select(ClinicTab.Appointments) }, { Text("▣") }, label = { Text("Citas") }, colors = colors)
        NavigationBarItem(
            tab == ClinicTab.Profile, { select(ClinicTab.Profile) }, { RegistrationIcon(FormIcon.Person) },
            label = { Text("Perfil") }, colors = colors,
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 900)
@Composable
private fun DashboardPreview() {
    MaskotekaTheme { ClinicScreen(onLogout = {}) }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 900)
@Composable
private fun PetsPreview() {
    MaskotekaTheme { ClinicScreen(onLogout = {}, initialTab = ClinicTab.Pets) }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 900)
@Composable
private fun AppointmentsPreview() {
    MaskotekaTheme { ClinicScreen(onLogout = {}, initialTab = ClinicTab.Appointments) }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 960)
@Composable
private fun ProfilePreview() {
    MaskotekaTheme { ClinicScreen(onLogout = {}, initialTab = ClinicTab.Profile) }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 940)
@Composable
private fun BookingPreview() {
    MaskotekaTheme { ClinicScreen(onLogout = {}, initialBooking = true) }
}

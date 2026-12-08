package com.proyectoFinal.maskoteka.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.data.MaskotekaApi
import com.proyectoFinal.maskoteka.data.apiMessage
import com.proyectoFinal.maskoteka.presentation.common.*
import kotlinx.coroutines.CancellationException

@Composable
internal fun RemoteBookingScreen(
    api: MaskotekaApi,
    pets: List<RemotePet>,
    services: List<AppointmentService>,
    initialPetId: String?,
    editing: Appointment?,
    busy: Boolean,
    onClose: () -> Unit,
    onSubmit: (RemotePet, AppointmentService, RemoteSlot) -> Unit,
) {
    val today = clinicCalendar().timeInMillis

    var petId by rememberSaveable {
        mutableStateOf(editing?.remotePetId ?: initialPetId ?: pets.firstOrNull()?.id)
    }

    var serviceId by rememberSaveable {
        mutableStateOf(editing?.service?.name ?: services.firstOrNull()?.name)
    }

    var date by rememberSaveable {
        mutableStateOf(maxOf(today, editing?.day ?: today))
    }

    var month by rememberSaveable { mutableStateOf(monthStart(date)) }
    var selectedSlotId by rememberSaveable { mutableStateOf<String?>(null) }
    var showReceipt by rememberSaveable { mutableStateOf(false) }
    var choosing by rememberSaveable { mutableStateOf(editing == null) }

    var slots by remember { mutableStateOf<List<RemoteSlot>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }

    val pet = pets.firstOrNull { it.id == petId }
    val service = editing?.service ?: services.firstOrNull { it.name == serviceId }

    val selectedSlot = slots.firstOrNull {
        it.id == selectedSlotId && it.day == date
    }

    LaunchedEffect(api, refresh) {
        loading = true
        error = null

        try {
            val now = System.currentTimeMillis()

            slots = api.availability()
                .mapNotNull { it.toRemoteSlot() }
                .filter { slot ->
                    slot.startsAtMillis > now &&
                            (editing == null || slot.veterinarian == editing.veterinarianId)
                }
                .sortedWith(
                    compareBy<RemoteSlot> { it.day }.thenBy { it.time }
                )

            if (slots.none { it.day == date }) {
                slots.firstOrNull()?.let {
                    date = it.day
                    month = monthStart(date)
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            error = apiMessage(failure)
        } finally {
            loading = false
        }
    }

    fun goBack() {
        if (busy) return

        if (showReceipt) {
            showReceipt = false
        } else {
            onClose()
        }
    }

    BackHandler {
        goBack()
    }

    if (showReceipt && pet != null && service != null && selectedSlot != null) {
        val quote = service.copy(
            doctor = service.doctor.ifBlank {
                selectedSlot.veterinarianName.ifBlank {
                    "Veterinario ${selectedSlot.veterinarian}"
                }
            }
        )

        BookingReceiptScreen(
            pet.pet,
            quote,
            selectedSlot.day,
            selectedSlot.time,
            rescheduling = editing != null,
            showUnavailable = false,
            onBack = {
                if (!busy) showReceipt = false
            },
            onContinue = {
                onSubmit(pet, quote, selectedSlot)
            },
            site = selectedSlot.site,
            busy = busy,
        )
        return
    }

    Column(Modifier.fillMaxSize()) {
        CheckoutHeader(
            if (editing == null) "Agendar cita" else "Reprogramar cita",
            ::goBack
        )

        BookingSteps(if (choosing) 1 else 2)

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            if (choosing) {
                ClinicSection("Mascota")

                pets.forEach { candidate ->
                    FilterChip(
                        candidate.id == petId,
                        { petId = candidate.id },
                        { Text(candidate.pet.name) }
                    )
                }

                ClinicSection("Servicio")

                services.forEach { option ->
                    FilterChip(
                        serviceId == option.name,
                        { serviceId = option.name },
                        { Text("${option.title} · ${option.price}") },
                    )
                }
            } else {
                ClinicSection(
                    pet?.pet?.name.orEmpty(),
                    if (editing == null) "Cambiar" else null
                ) {
                    choosing = true
                }

                Text(service?.title.orEmpty(), color = RegistrationInk)

                if (loading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                } else if (error != null) {
                    Text(
                        error.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )

                    ClinicOutlineButton(
                        "Volver a consultar",
                        { refresh++ }
                    )
                } else if (slots.isEmpty()) {
                    Text(
                        "La API no devolvió horarios disponibles.",
                        color = RegistrationMuted
                    )

                    ClinicOutlineButton(
                        "Actualizar",
                        { refresh++ }
                    )
                } else {
                    BookingCalendar(
                        month,
                        date,
                        today,
                        { day -> slots.any { it.day == day } },
                        { month = it },
                        { day ->
                            date = day
                            selectedSlotId = null
                        },
                    )

                    ClinicSection("Horarios disponibles")

                    slots.filter { it.day == date }.forEach { slot ->
                        FilterChip(
                            selectedSlotId == slot.id,
                            { selectedSlotId = slot.id },
                            {
                                Text(
                                    "${slot.time} · ${slot.site} · ${slot.capacity} cupo(s)"
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        Surface {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClinicOutlineButton("Cancelar", ::goBack)

                ClinicButton(
                    "Continuar",
                    {
                        if (choosing) {
                            choosing = false
                        } else {
                            showReceipt = true
                        }
                    },
                    Modifier.weight(1f),
                    enabled = pet != null &&
                            service != null &&
                            (choosing || selectedSlot != null),
                )
            }
        }
    }
}


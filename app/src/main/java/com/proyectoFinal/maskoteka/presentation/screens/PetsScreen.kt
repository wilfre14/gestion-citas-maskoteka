package com.proyectoFinal.maskoteka.presentation.screens


import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.presentation.common.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

@Composable
internal fun PetsScreen(
    pet: Pet,
    onSelectPet: (Pet) -> Unit,
    onAction: (ClinicAction) -> Unit,
    onBooking: () -> Unit,
    onHistory: () -> Unit,
    pets: List<Pet> = demoPets,
    remote: Boolean = false,
    onEdit: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val document = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    try {
                        saveHealthCard(context, uri, pet)
                        true
                    } catch (_: IOException) {
                        false
                    } catch (_: SecurityException) {
                        false
                    }
                }

                Toast.makeText(
                    context,
                    if (saved) "Carnet guardado"
                    else "No se pudo guardar el carnet",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        // Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PawBadge()

            Text(
                text = "MASKOTEKA",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold,
                color = RegistrationInk
            )

            TextButton(
                onClick = {
                    onAction(ClinicAction.Notifications)
                }
            ) {
                Text("Avisos", color = RegistrationTeal)
            }

            IconButton(
                onClick = {
                    onAction(ClinicAction.Profile)
                },
                modifier = Modifier.semantics {
                    contentDescription = "Mi perfil"
                }
            ) {
                RegistrationIcon(FormIcon.Person)
            }
        }

        // Título
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Mis mascotas",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = RegistrationInk
                )

                Text(
                    text = "Ficha de salud y seguimiento clínico",
                    style = MaterialTheme.typography.bodySmall,
                    color = RegistrationMuted
                )
            }

            ClinicTag("${pets.size} registradas")
        }

        // Selector de mascotas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            pets.forEach { option ->

                FilterChip(
                    selected = pet == option,
                    onClick = {
                        onSelectPet(option)
                    },
                    label = {
                        Text(option.name)
                    },
                    leadingIcon = {
                        if (remote && option.photoFile == null) {
                            ClinicPaw(RegistrationTeal)
                        } else {
                            PetImage(
                                pet = option,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(50)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White,
                        labelColor = RegistrationInk,
                        selectedContainerColor = RegistrationTeal,
                        selectedLabelColor = Color.White
                    )
                )
            }

            Spacer(Modifier.weight(1f))

            TextButton(
                onClick = {
                    onAction(ClinicAction.AddPet)
                },
                contentPadding = PaddingValues(horizontal = 5.dp)
            ) {
                Text("+ Añadir", color = RegistrationTeal)
            }
        }

        // Fotografía o imagen de respaldo
        PetPhoto(
            pet = pet,
            remote = remote
        )

        if (onEdit != null) {
            ClinicOutlineButton(
                "Editar datos",
                onEdit,
                Modifier.fillMaxWidth()
            )
        }

        // Datos de la mascota
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PetFact(
                "♣",
                "ESPECIE / RAZA",
                pet.breed,
                Modifier.weight(1f)
            )

            PetFact(
                "▣",
                "EDAD",
                pet.age,
                Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PetFact(
                "◈",
                "SEXO",
                pet.sex,
                Modifier.weight(1f)
            )

            PetFact(
                "⚖",
                "PESO",
                pet.weight,
                Modifier.weight(1f)
            )
        }

        // Historial médico
        ClinicCard(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 4.dp
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ClinicSection(
                    "Historial médico reciente",
                    if (remote) null else "Ver todo",
                    onHistory
                )

                if (pet.history.isEmpty()) {
                    Text(
                        "No hay historial clínico disponible.",
                        color = RegistrationMuted
                    )
                }

                pet.history.forEach { record ->
                    ClinicCard(
                        Modifier.fillMaxWidth(),
                        color = ClinicBackground
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClinicSymbol("+")

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    record.title,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.labelMedium
                                )

                                Text(
                                    record.doctor,
                                    color = RegistrationMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Text(
                                record.date,
                                color = RegistrationMuted,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
            }
        }

        ClinicButton(
            "Agendar cita para ${pet.name}",
            onBooking,
            Modifier.fillMaxWidth()
        )

        if (!remote) {
            ClinicOutlineButton(
                "↓  Descargar carnet de salud (PDF)",
                {
                    document.launch("Carnet-${pet.name}.pdf")
                },
                Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PetPhoto(
    pet: Pet,
    remote: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.5f)
            .clip(RoundedCornerShape(14.dp))
    ) {

        if (!remote || pet.photoFile != null) {
            PetImage(
                pet = pet,
                contentDescription = pet.name,
                modifier = Modifier.matchParentSize(),
                alignment = Alignment.TopCenter,
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                RegistrationTeal,
                                RegistrationInk
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                ClinicPaw(Color.White)
            }
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xB8000000)
                        ),
                        startY = 130f
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (pet.chip.isNotBlank()) {
                ClinicTag("Chip #${pet.chip}")
            }

            if (!remote) {
                ClinicTag("✓ Vacunación al día")
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    pet.name,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${pet.species} • ${pet.breed}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (!remote) {
                ClinicTag("♡ Sano")
            }
        }
    }
}

@Composable
private fun PetFact(
    symbol: String,
    label: String,
    value: String,
    modifier: Modifier
) {
    ClinicCard(modifier) {
        Row(
            modifier = Modifier
                .heightIn(min = 62.dp)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClinicSymbol(symbol)

            Column {
                Text(
                    label,
                    color = RegistrationMuted,
                    style = MaterialTheme.typography.labelSmall
                )

                Text(
                    value,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

private fun saveHealthCard(
    context: Context,
    uri: Uri,
    pet: Pet
) {
    val pdf = PdfDocument()

    try {
        val page = pdf.startPage(
            PdfDocument.PageInfo.Builder(595, 842, 1).create()
        )

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(8, 125, 115)
            typeface = Typeface.DEFAULT_BOLD
            textSize = 25f
        }

        page.canvas.drawText(
            "Maskoteka · Carnet de salud",
            42f,
            60f,
            paint
        )

        paint.color = android.graphics.Color.rgb(16, 29, 51)
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 14f

        val lines = listOf(
            "Ficha de demostración",
            "Mascota: ${pet.name}",
            "Especie y raza: ${pet.species} · ${pet.breed}",
            "Edad: ${pet.age}   Sexo: ${pet.sex}   Peso: ${pet.weight}",
            "Chip: ${pet.chip}",
            "",
            "Historial médico"
        ) + pet.history.map {
            "${it.date} · ${it.title} · ${it.doctor}"
        }

        lines.forEachIndexed { index, line ->
            page.canvas.drawText(
                line,
                42f,
                100f + index * 24f,
                paint
            )
        }

        pdf.finishPage(page)

        val output = context.contentResolver.openOutputStream(uri)
            ?: throw IOException("Missing output stream")

        output.use(pdf::writeTo)

    } finally {
        pdf.close()
    }
}


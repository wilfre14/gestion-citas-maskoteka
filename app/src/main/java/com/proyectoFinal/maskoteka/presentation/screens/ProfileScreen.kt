package com.proyectoFinal.maskoteka.presentation.screens

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.R
import com.proyectoFinal.maskoteka.presentation.common.*

internal const val demoAccountEmail = "carlos.mendoza@email.com"

internal data class DemoProfile(
    val name: String = "Carlos Mendoza",
    val mobile: String = "987654321",
    val location: String = "San Isidro, Lima",
    val reminders: Boolean = true,
    val surname: String = "",
) {
    val displayName: String get() = listOf(name, surname).filter(String::isNotBlank).joinToString(" ")
    val contact: String get() = listOf(mobile.takeIf(String::isNotBlank)?.let { "+51 ${it.chunked(3).joinToString(" ")}" }, location.takeIf(String::isNotBlank)).filterNotNull().joinToString(" · ").ifBlank { "Sin datos de contacto" }
}

internal class DemoProfileStore(context: Context) {
    private val preferences = context.getSharedPreferences("demo_profile", Context.MODE_PRIVATE)

    fun load(): DemoProfile {
        val default = DemoProfile()
        return DemoProfile(
            name = preferences.getString("name", default.name) ?: default.name,
            mobile = preferences.getString("mobile", default.mobile) ?: default.mobile,
            location = preferences.getString("location", default.location) ?: default.location,
            reminders = preferences.getBoolean("reminders", default.reminders),
        )
    }

    fun save(profile: DemoProfile) {
        preferences.edit()
            .putString("name", profile.name)
            .putString("mobile", profile.mobile)
            .putString("location", profile.location)
            .putBoolean("reminders", profile.reminders)
            .apply()
    }
}

private enum class ProfileDialog(val title: String) {
    Contact("Datos personales y contacto"),
    PaymentMethods("Métodos de pago guardados"),
    Settings("Preferencias de recordatorios"),
    Security("Seguridad y contraseña"),
    Support("Soporte veterinario"),
    Privacy("Términos y privacidad"),
    Logout("Cerrar sesión"),
}

@Composable
internal fun ProfileScreen(
    profile: DemoProfile,
    onSave: (DemoProfile) -> Unit,
    onPets: () -> Unit,
    onLogout: () -> Unit,
    onBack: (() -> Unit)? = null,
    email: String = demoAccountEmail,
    pets: List<Pet> = demoPets,
    remote: Boolean = false,
) {
    val context = LocalContext.current
    val preview = LocalInspectionMode.current
    val paymentPreferences = remember(context, preview) {
        if (preview) null else demoPaymentPreferences(context)
    }
    var rememberedCard by remember(paymentPreferences) {
        mutableStateOf(paymentPreferences?.getBoolean(rememberDemoCardKey, false) ?: preview)
    }
    var dialog by rememberSaveable { mutableStateOf<ProfileDialog?>(null) }
    val version = remember(context, preview) {
        if (preview) "1.0" else try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }

    Column(Modifier.fillMaxSize()) {
        Surface(color = ClinicBackground, contentColor = RegistrationInk) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp).heightIn(min = 54.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.semantics { contentDescription = "Volver" }) { Text("←") }
                }
                Text("Mi Perfil", Modifier.weight(1f).padding(start = 8.dp), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                IconButton(
                    onClick = { dialog = ProfileDialog.Contact },
                    modifier = Modifier.semantics { contentDescription = "Editar perfil" },
                ) { RegistrationIcon(FormIcon.Person) }
                IconButton(
                    onClick = { dialog = ProfileDialog.Settings },
                    modifier = Modifier.semantics { contentDescription = "Configuración del perfil" },
                ) { Text("⚙", color = RegistrationInk, style = MaterialTheme.typography.titleLarge) }
            }
        }
        HorizontalDivider(color = ClinicBorder)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileSummary(profile, onPets, email, pets, remote)

            ProfileSection("GESTIÓN DE CUENTA") {
                ProfileRow("▣", "Datos personales y contacto", profile.contact) { dialog = ProfileDialog.Contact }
                HorizontalDivider(color = ClinicBorder)
                ProfileRow(
                    "▤", "Métodos de pago guardados",
                    if (rememberedCard) "Tarjeta de prueba •••• ${demoCardNumber.takeLast(4)}" else "Sin métodos guardados",
                ) { dialog = ProfileDialog.PaymentMethods }
            }
            ProfileSection("PREFERENCIAS Y MASCOTAS") {
                ProfileRow("✚", "Fichas y carnets de vacunación", "Historial clínico y vacunas", onPets)
                HorizontalDivider(color = ClinicBorder)
                ProfileReminderRow(profile.reminders) { onSave(profile.copy(reminders = it)) }
            }
            ProfileSection("SOPORTE Y SEGURIDAD") {
                ProfileRow("↻", "Seguridad y contraseña", "Acceso a la cuenta") { dialog = ProfileDialog.Security }
                HorizontalDivider(color = ClinicBorder)
                ProfileRow("◉", "Soporte veterinario", "Consultas y atención clínica") { dialog = ProfileDialog.Support }
                HorizontalDivider(color = ClinicBorder)
                ProfileRow("◈", "Términos y privacidad", "Datos de la cuenta de demostración") { dialog = ProfileDialog.Privacy }
            }
            OutlinedButton(
                onClick = { dialog = ProfileDialog.Logout },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xFFFFF6F7), contentColor = Color(0xFFAD1940),
                ),
                border = BorderStroke(1.dp, Color(0xFFF5CED8)),
            ) {
                Text("↪  Cerrar sesión", fontWeight = FontWeight.SemiBold)
            }
            if (!version.isNullOrBlank()) {
                Text(
                    "MASKOTEKA v$version", Modifier.align(Alignment.CenterHorizontally),
                    color = RegistrationMuted, style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }

    when (dialog) {
        ProfileDialog.Contact -> EditProfileDialog(
            profile = profile,
            email = email,
            remote = remote,
            onClose = { dialog = null },
            onSave = {
                onSave(it)
                dialog = null
            },
        )
        ProfileDialog.PaymentMethods -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(ProfileDialog.PaymentMethods.title) },
            text = {
                Text(
                    if (rememberedCard) "Tarjeta de prueba •••• ${demoCardNumber.takeLast(4)}. Se recuerda la preferencia de autocompletar en este dispositivo."
                    else "Puedes recordar la tarjeta de prueba después de un pago simulado.",
                )
            },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("Cerrar") } },
            dismissButton = if (rememberedCard) {
                {
                    TextButton(onClick = {
                        paymentPreferences?.edit()?.putBoolean(rememberDemoCardKey, false)?.apply()
                        rememberedCard = false
                    }) { Text("Quitar tarjeta de prueba") }
                }
            } else null,
        )
        ProfileDialog.Settings -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(ProfileDialog.Settings.title) },
            text = {
                Column {
                    Text("La preferencia se guarda en este dispositivo. El envío de notificaciones queda pendiente de integración.")
                    ProfileReminderRow(profile.reminders) { onSave(profile.copy(reminders = it)) }
                }
            },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("Cerrar") } },
        )
        ProfileDialog.Security -> ProfileMessage(
            ProfileDialog.Security.title,
            "El cambio de contraseña y la verificación en dos pasos están pendientes de integración.",
        ) { dialog = null }
        ProfileDialog.Support -> ProfileMessage(
            ProfileDialog.Support.title,
            "El canal de soporte de la clínica está pendiente de configuración.",
        ) { dialog = null }
        ProfileDialog.Privacy -> ProfileMessage(
            ProfileDialog.Privacy.title,
            if (remote) "El perfil y las citas se gestionan en la API de Maskoteka. El dispositivo guarda la preferencia de recordatorios y las referencias de pagos simulados registrados aquí." else "La versión de demostración guarda los datos de contacto, las citas y las preferencias en el dispositivo.",
        ) { dialog = null }
        ProfileDialog.Logout -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Puedes volver a entrar con tu correo y contraseña.") },
            confirmButton = { TextButton(onClick = onLogout) { Text("Cerrar sesión", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancelar") } },
        )
        null -> Unit
    }
}

@Composable
private fun ProfileSummary(profile: DemoProfile, onPets: () -> Unit, email: String, pets: List<Pet>, remote: Boolean) {
    ClinicCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.background(Brush.linearGradient(listOf(Color.White, Color(0xFFE5FAF7)))).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (remote) {
                    Surface(shape = CircleShape, color = ClinicTint, contentColor = RegistrationTeal) {
                        Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                            Text(profile.displayName.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Image(
                        painterResource(R.drawable.demo_carlos), null, Modifier.size(58.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(profile.displayName.ifBlank { email }, fontWeight = FontWeight.Bold)
                    Text(email, style = MaterialTheme.typography.bodySmall, color = RegistrationMuted)
                    ClinicTag(if (remote) "${pets.size} mascotas registradas" else "Plan Familiar · ${pets.size} mascotas activas")
                }
            }
            HorizontalDivider(color = ClinicBorder)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy((-7).dp)) {
                    pets.forEach { pet ->
                        if (remote && pet.photoFile == null) {
                            Surface(
                                modifier = Modifier.size(23.dp),
                                shape = CircleShape,
                                color = ClinicTint,
                                contentColor = RegistrationTeal,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        pet.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        } else {
                            PetImage(
                                pet = pet,
                                contentDescription = "Foto de ${pet.name}",
                                modifier = Modifier.size(23.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                }
                Text(
                    pets.joinToString(" y ") { "${it.name} (${it.breed})" }.ifBlank { "Sin mascotas registradas" },
                    modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                )
                TextButton(onClick = onPets, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text("Ver fichas ›", color = RegistrationTeal, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, Modifier.padding(start = 4.dp), color = RegistrationMuted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        ClinicCard(Modifier.fillMaxWidth()) { Column(content = content) }
    }
}

@Composable
private fun ProfileRow(symbol: String, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.White, contentColor = RegistrationInk) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 57.dp).padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            ClinicSymbol(symbol)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = RegistrationMuted)
            }
            Text("›", color = RegistrationMuted)
        }
    }
}

@Composable
private fun ProfileReminderRow(enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 57.dp).toggleable(enabled, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        ClinicSymbol("♧")
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Notificaciones de salud y recordatorios", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = RegistrationInk)
            Text("Alertas de dosis, vacunas y citas", style = MaterialTheme.typography.bodySmall, color = RegistrationMuted)
        }
        Switch(enabled, onCheckedChange = null, colors = SwitchDefaults.colors(checkedTrackColor = RegistrationTeal))
    }
}

@Composable
private fun EditProfileDialog(profile: DemoProfile, email: String, remote: Boolean, onClose: () -> Unit, onSave: (DemoProfile) -> Unit) {
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var mobile by rememberSaveable { mutableStateOf(profile.mobile) }
    var location by rememberSaveable { mutableStateOf(profile.location) }
    val validMobile = isValidMobile(mobile)

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Datos personales y contacto") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    name, { name = it.take(60) }, modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (remote) "Nombre" else "Nombre completo") }, singleLine = true,
                )
                OutlinedTextField(
                    mobile, { mobile = it.filter { digit -> digit in '0'..'9' }.take(9) },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Móvil (+51)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = mobile.isNotEmpty() && !validMobile,
                    supportingText = { Text("9 dígitos y empieza por 9") },
                )
                if (!remote) OutlinedTextField(
                    location, { location = it.take(60) }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("Distrito y ciudad") }, singleLine = true,
                )
                if (remote && profile.surname.isNotBlank()) Text("Apellido: ${profile.surname}", style = MaterialTheme.typography.bodySmall)
                Text("Correo de acceso: $email", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(profile.copy(name = name.trim(), mobile = mobile, location = location.trim())) },
                enabled = name.isNotBlank() && validMobile && (remote || location.isNotBlank()),
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancelar") } },
    )
}

@Composable
private fun ProfileMessage(title: String, message: String, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onClose) { Text("Cerrar") } },
    )
}


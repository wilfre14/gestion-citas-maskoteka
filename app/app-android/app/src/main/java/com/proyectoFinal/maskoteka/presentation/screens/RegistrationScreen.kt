package com.proyectoFinal.maskoteka.presentation.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proyectoFinal.maskoteka.presentation.common.*
import com.proyectoFinal.maskoteka.ui.theme.MaskotekaTheme

@Composable
internal fun RegistrationScreen(
    onValidRegistration: () -> Unit,
    onSignIn: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var acceptedTerms by rememberSaveable { mutableStateOf(false) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val validEmail = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val strength = passwordStrength(password)

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(RegistrationBackground).safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val viewportHeight = maxHeight
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PawBadge()
                Text("MASKOTEKA", color = RegistrationInk, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Crea tu cuenta",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = RegistrationInk,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Cuida la salud de tus mascotas desde el primer día",
                modifier = Modifier.widthIn(max = 290.dp),
                color = RegistrationMuted,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                contentColor = RegistrationInk,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEDF1F4)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RegistrationField(
                        title = "NOMBRE COMPLETO",
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "Carlos Mendoza",
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        error = "Ingresa tu nombre completo".takeIf { submitted && name.isBlank() },
                        leading = { RegistrationIcon(FormIcon.Person) },
                    )
                    RegistrationField(
                        title = "CORREO ELECTRÓNICO",
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "carlos.mendoza@email.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        error = "Ingresa un correo válido".takeIf { submitted && !validEmail },
                        leading = { RegistrationIcon(FormIcon.Email) },
                    )
                    RegistrationField(
                        title = "TELÉFONO MÓVIL",
                        value = mobile,
                        onValueChange = { mobile = it },
                        placeholder = "987 654 321",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                        error = "Ingresa un móvil peruano de 9 dígitos".takeIf { submitted && !isValidMobile(mobile) },
                        leading = { Text("+51", color = RegistrationMuted, modifier = Modifier.padding(horizontal = 10.dp)) },
                    )
                    RegistrationField(
                        title = "CONTRASEÑA",
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Mínimo 8 caracteres",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        error = "Usa al menos 8 caracteres".takeIf { submitted && password.length < 8 },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        leading = { RegistrationIcon(FormIcon.Lock) },
                        trailing = {
                            val description = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña"
                            IconButton(
                                onClick = { showPassword = !showPassword },
                                modifier = Modifier.semantics { contentDescription = description },
                            ) {
                                RegistrationIcon(if (showPassword) FormIcon.EyeOff else FormIcon.Eye)
                            }
                        },
                    )
                    PasswordStrength(strength, password.length)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .toggleable(
                                value = acceptedTerms,
                                role = Role.Checkbox,
                                onValueChange = { acceptedTerms = it },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Checkbox(
                            checked = acceptedTerms,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(checkedColor = RegistrationTeal),
                        )
                        Text(
                            text = buildAnnotatedString {
                                append("Acepto los ")
                                withStyle(SpanStyle(color = RegistrationTeal, fontWeight = FontWeight.SemiBold)) {
                                    append("Términos y Condiciones")
                                }
                                append(" y la ")
                                withStyle(SpanStyle(color = RegistrationTeal, fontWeight = FontWeight.SemiBold)) {
                                    append("Política de Privacidad")
                                }
                            },
                            color = RegistrationMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    if (submitted && !acceptedTerms) {
                        Text(
                            "Debes aceptar los términos y la política de privacidad.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Button(
                        onClick = {
                            submitted = true
                            if (name.isNotBlank() && validEmail && isValidMobile(mobile) &&
                                password.length >= 8 && acceptedTerms
                            ) {
                                focus.clearFocus()
                                showPassword = false
                                onValidRegistration()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RegistrationTeal, contentColor = Color.White),
                    ) {
                        Text("Crear cuenta", fontWeight = FontWeight.SemiBold)
                        Text("→", modifier = Modifier.padding(start = 10.dp))
                    }
                }
            }
            Spacer(Modifier.weight(1f).heightIn(min = 20.dp))
            TextButton(onClick = onSignIn) {
                Text(
                    text = buildAnnotatedString {
                        append("¿Ya tienes una cuenta?  ")
                        withStyle(SpanStyle(color = RegistrationTeal, fontWeight = FontWeight.Bold)) {
                            append("Inicia sesión")
                        }
                    },
                    color = RegistrationMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PasswordStrength(strength: Int, length: Int) {
    val label = when {
        length == 0 -> "Sin contraseña"
        length < 8 || strength < 2 -> "Débil"
        strength < 4 -> "Media"
        else -> "Segura"
    }
    val activeSegments = if (length < 8) minOf(strength, 1) else strength
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(4) { index ->
            Box(
                Modifier.weight(1f).height(4.dp).background(
                    color = if (index < activeSegments) RegistrationAccent else Color(0xFFE0EAED),
                    shape = RoundedCornerShape(2.dp),
                ),
            )
        }
        Text(label, color = RegistrationTeal, style = MaterialTheme.typography.labelSmall)
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun RegistrationPreview() {
    MaskotekaTheme {
        RegistrationScreen(onValidRegistration = {}, onSignIn = {})
    }
}

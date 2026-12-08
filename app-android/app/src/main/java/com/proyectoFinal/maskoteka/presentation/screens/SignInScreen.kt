package com.proyectoFinal.maskoteka.presentation.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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

private val SignInBackground = Color(0xFFF1F8FC)
private val SignInBorder = Color(0xFFDCE8EC)

@Composable
internal fun SignInScreen(
    onRegister: () -> Unit,
    onSignIn: (String, String) -> Boolean,
    onForgotPassword: () -> Unit,
    onBiometrics: () -> Unit,
    onGoogleSignIn: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var rejectedCredentials by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val validEmail = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(SignInBackground).safeDrawingPadding(),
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
        ) {
            SignInHeader()
            Spacer(Modifier.height(36.dp))
            Text(
                "¡Bienvenido de nuevo!",
                color = RegistrationInk,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Ingresa para gestionar citas y la salud de tus mascotas",
                color = RegistrationMuted,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(28.dp))
            SignInLabel("Correo electrónico")
            Spacer(Modifier.height(6.dp))
            SignInField(
                label = "Correo electrónico",
                value = email,
                onValueChange = {
                    email = it
                    rejectedCredentials = false
                },
                placeholder = "nombre@correo.com",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                error = "Ingresa un correo válido".takeIf { submitted && !validEmail },
                leading = { Text("@", color = RegistrationMuted) },
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SignInLabel("Contraseña", Modifier.weight(1f))
                TextButton(onClick = onForgotPassword, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text(
                        "¿Olvidaste tu contraseña?",
                        color = RegistrationTeal,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            SignInField(
                label = "Contraseña",
                value = password,
                onValueChange = {
                    password = it
                    rejectedCredentials = false
                },
                placeholder = "Ingresa tu contraseña",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                error = "Ingresa tu contraseña".takeIf { submitted && password.isEmpty() },
                transformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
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
            if (rejectedCredentials) {
                Text(
                    "Correo o contraseña incorrectos para la cuenta de demostración.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    submitted = true
                    if (validEmail && password.isNotEmpty()) {
                        showPassword = false
                        focus.clearFocus()
                        rejectedCredentials = !onSignIn(email.trim(), password)
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RegistrationTeal, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("→", modifier = Modifier.padding(end = 10.dp))
                Text("Iniciar sesión", fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HorizontalDivider(Modifier.weight(1f), color = SignInBorder)
                Text("O INGRESA CON", color = RegistrationMuted, style = MaterialTheme.typography.labelSmall)
                HorizontalDivider(Modifier.weight(1f), color = SignInBorder)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SignInOption("Biometría", onBiometrics, Modifier.weight(1f)) {
                    RegistrationIcon(FormIcon.Lock)
                }
                SignInOption("Google", onGoogleSignIn, Modifier.weight(1f)) {
                    Text("G", color = Color(0xFF1A73E8), fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(Modifier.weight(1f).heightIn(min = 20.dp))
            TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(
                    text = buildAnnotatedString {
                        append("¿No tienes cuenta?  ")
                        withStyle(SpanStyle(color = RegistrationTeal, fontWeight = FontWeight.Bold)) {
                            append("Regístrate")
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
private fun SignInHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PawBadge()
        Column(Modifier.weight(1f)) {
            Text("MASKOTEKA", color = RegistrationInk, fontWeight = FontWeight.Bold)
            Text("SALUD & BIENESTAR", color = RegistrationTeal, style = MaterialTheme.typography.labelSmall)
        }
        Surface(
            color = Color(0xFFE5EFF5),
            shape = RoundedCornerShape(50),
        ) {
            Text(
                "✓  Acceso seguro",
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                color = RegistrationTeal,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun SignInLabel(label: String, modifier: Modifier = Modifier) {
    Text(
        label,
        modifier = modifier,
        color = RegistrationInk,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun SignInField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions,
    error: String?,
    transformation: VisualTransformation = VisualTransformation.None,
    leading: @Composable () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
        placeholder = { Text(placeholder, color = RegistrationMuted) },
        leadingIcon = leading,
        trailingIcon = trailing,
        keyboardOptions = keyboardOptions,
        visualTransformation = transformation,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedTextColor = RegistrationInk,
            unfocusedTextColor = RegistrationInk,
            errorTextColor = RegistrationInk,
            focusedBorderColor = RegistrationTeal,
            unfocusedBorderColor = SignInBorder,
            cursorColor = RegistrationTeal,
        ),
    )
}

@Composable
private fun SignInOption(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SignInBorder),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = RegistrationInk),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
    ) {
        icon()
        Spacer(Modifier.width(6.dp))
        Text(label)
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SignInPreview() {
    MaskotekaTheme {
        SignInScreen({}, { _, _ -> false }, {}, {}, {})
    }
}

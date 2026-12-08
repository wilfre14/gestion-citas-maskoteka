package com.proyectoFinal.maskoteka.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import com.proyectoFinal.maskoteka.presentation.screens.ClinicScreen
import com.proyectoFinal.maskoteka.presentation.screens.RegistrationScreen
import com.proyectoFinal.maskoteka.presentation.screens.SignInScreen
import com.proyectoFinal.maskoteka.presentation.screens.demoAccountEmail

@Composable
internal fun MaskotekaNavigation() {
    var showSignIn by rememberSaveable { mutableStateOf(false) }
    var demoSignedIn by rememberSaveable { mutableStateOf(false) }
    var notice by rememberSaveable { mutableStateOf<AuthNotice?>(null) }
    val screenState = rememberSaveableStateHolder()

    if (demoSignedIn) {
        ClinicScreen(onLogout = { demoSignedIn = false })
        return
    }

    BackHandler(enabled = showSignIn) { showSignIn = false }

    if (showSignIn) {
        screenState.SaveableStateProvider("sign-in") {
            SignInScreen(
                onRegister = { showSignIn = false },
                onSignIn = { email, password ->
                    val accepted = email.equals(demoAccountEmail, ignoreCase = true) &&
                        password == "Maskoteka123!"
                    demoSignedIn = accepted
                    accepted
                },
                onForgotPassword = { notice = AuthNotice.PasswordRecovery },
                onBiometrics = { notice = AuthNotice.Biometrics },
                onGoogleSignIn = { notice = AuthNotice.Google },
            )
        }
    } else {
        screenState.SaveableStateProvider("registration") {
            RegistrationScreen(
                onValidRegistration = { notice = AuthNotice.Registration },
                onSignIn = { showSignIn = true },
            )
        }
    }

    notice?.let { currentNotice ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text(currentNotice.title) },
            text = { Text(currentNotice.message) },
            confirmButton = {
                TextButton(onClick = { notice = null }) { Text("Entendido") }
            },
        )
    }
}

private enum class AuthNotice(val title: String, val message: String) {
    Registration(
        "Formulario validado",
        "Los datos son válidos. La creación de cuentas aún no está disponible.",
    ),
    PasswordRecovery(
        "Recuperar contraseña",
        "La recuperación de contraseña aún no está disponible.",
    ),
    Biometrics(
        "Biometría",
        "El inicio de sesión mediante biometría aún no está disponible.",
    ),
    Google(
        "Iniciar sesión con Google",
        "El inicio de sesión con Google aún no está disponible.",
    ),
}

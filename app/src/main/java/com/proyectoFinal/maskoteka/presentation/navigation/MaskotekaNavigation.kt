package com.proyectoFinal.maskoteka.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import com.proyectoFinal.maskoteka.data.ApiSession
import com.proyectoFinal.maskoteka.data.MaskotekaApi
import com.proyectoFinal.maskoteka.data.apiMessage
import com.proyectoFinal.maskoteka.presentation.screens.RemoteClinicScreen
import com.proyectoFinal.maskoteka.presentation.screens.RegistrationScreen
import com.proyectoFinal.maskoteka.presentation.screens.SignInScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun MaskotekaNavigation() {

    var showSignIn by rememberSaveable {
        mutableStateOf(false)
    }

    var session by remember {
        mutableStateOf<ApiSession?>(null)
    }

    var notice by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var busy by remember {
        mutableStateOf(false)
    }

    val api = remember { MaskotekaApi() }
    val scope = rememberCoroutineScope()
    val screenState = rememberSaveableStateHolder()

    fun submit(block: suspend () -> Unit) {
        if (busy) return

        busy = true
        error = null

        scope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                error = apiMessage(failure)
            } finally {
                busy = false
            }
        }
    }

    val currentSession = session

    if (currentSession != null) {
        RemoteClinicScreen(
            currentSession,
            onLogout = {
                session = null
                error = null
            }
        )
        return
    }

    BackHandler(enabled = showSignIn || busy) {
        if (!busy) {
            showSignIn = false
            error = null
        }
    }

    if (showSignIn) {

        screenState.SaveableStateProvider("sign-in") {

            SignInScreen(
                onRegister = {
                    if (!busy) {
                        showSignIn = false
                        error = null
                    }
                },
                onSignIn = { email, password ->
                    submit {
                        session = api.login(email, password)
                    }
                },
                busy = busy,
                apiError = error,
                onForgotPassword = {
                    notice =
                        "La API todavía no ofrece recuperación de contraseña."
                },
                onBiometrics = {
                    notice =
                        "La biometría todavía no está integrada con la cuenta de Maskoteka."
                },
                onGoogleSignIn = {
                    notice =
                        "La API todavía no ofrece inicio de sesión con Google."
                }
            )
        }

    } else {

        screenState.SaveableStateProvider("registration") {

            RegistrationScreen(
                onValidRegistration = {
                        name, surname, email, password, phone ->

                    submit {
                        api.register(
                            name = name,
                            surname = surname,
                            email = email,
                            password = password,
                            phone = phone
                        )

                        showSignIn = true

                        notice =
                            "Tu cuenta se creó correctamente. Ahora puedes iniciar sesión."
                    }
                },
                busy = busy,
                apiError = error,
                onSignIn = {
                    if (!busy) {
                        showSignIn = true
                        error = null
                    }
                }
            )
        }
    }

    notice?.let { message ->

        AlertDialog(
            onDismissRequest = {
                notice = null
            },
            title = {
                Text("Maskoteka")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        notice = null
                    }
                ) {
                    Text("Entendido")
                }
            }
        )
    }
}


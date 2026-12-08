package com.proyectoFinal.maskoteka.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.math.BigDecimal

internal const val maskotekaBaseUrl =
    "https://s8xrp59018.execute-api.us-east-1.amazonaws.com"

internal data class ApiSession(
    val id: String,
    val email: String,
    val name: String,
    val token: String?,
    val surname: String = ""
)

internal class ApiException(
    val status: Int,
    message: String
) : IOException(message)

internal class MaskotekaApi(
    private val baseUrl: String = maskotekaBaseUrl,
    private val token: String? = null,
) {

    // REGISTRO DE USUARIO
    suspend fun register(
        name: String,
        surname: String,
        email: String,
        password: String,
        phone: String
    ) {
        request(
            "POST",
            "/usuarios",
            json(
                "nombre" to name,
                "apellido" to surname,
                "correo" to email,
                "clave" to password,
                "telefono" to phone
            )
        )
    }

    // INICIO DE SESIÓN
    suspend fun login(email: String, password: String): ApiSession {
        val response = request(
            "POST",
            "/usuarios/login",
            json(
                "correo" to email,
                "clave" to password
            )
        )

        val user = response.record("usuario", "user")

        val id = user.text("id", "id_usuario", "userId")
            .ifBlank {
                response.text("id", "id_usuario", "userId")
            }

        if (id.isBlank()) {
            throw ApiException(
                0,
                "El servidor no devolvió el identificador del usuario."
            )
        }

        return ApiSession(
            id = id,
            email = user.text("correo", "email").ifBlank { email },
            name = user.text("nombre"),
            token = response.text(
                "token",
                "access_token",
                "accessToken"
            ).ifBlank {
                (response.optJSONObject("data") ?: user)
                    .text("token", "access_token", "accessToken")
            }.takeIf(String::isNotBlank),
            surname = user.text("apellido")
        )
    }

    // OBTENER USUARIO
    suspend fun user(id: String): JSONObject =
        request("GET", "/usuarios/${encode(id)}")
            .record("usuario", "user")

    // ACTUALIZAR USUARIO
    suspend fun updateUser(
        id: String,
        name: String,
        mobile: String
    ) {
        request(
            "PUT",
            "/usuarios/${encode(id)}",
            json(
                "nombre" to name,
                "telefono" to mobile
            )
        )
    }

    // LISTAR MASCOTAS
    suspend fun pets(userId: String): List<JSONObject> =
        request(
            "GET",
            "/mascotas?id_usuario=${encode(userId)}"
        )
            .records("mascotas")
            .filter { it.text("id_usuario") == userId }

    // REGISTRAR MASCOTA
    suspend fun addPet(
        userId: String,
        name: String,
        species: String,
        breed: String,
        age: Int,
        sex: String,
        weight: Double
    ): String {
        val response = request(
            "POST",
            "/mascotas",
            json(
                "id_usuario" to userId,
                "nombre" to name,
                "especie" to species,
                "raza" to breed,
                "edad" to age,
                "sexo" to sex,
                "peso" to weight
            )
        )
        return response.record("mascota", "pet")
            .text("id_mascota", "id")
            .ifBlank { response.text("id_mascota", "id") }
    }

    // ACTUALIZAR MASCOTA
    suspend fun updatePet(
        id: String,
        name: String,
        age: Int,
        weight: Double
    ) {
        request(
            "PUT",
            "/mascotas/${encode(id)}",
            json(
                "nombre" to name,
                "edad" to age,
                "peso" to weight
            )
        )
    }

    // LISTAR SERVICIOS
    suspend fun services(): List<JSONObject> =
        request("GET", "/servicios")
            .records("servicios")

    // LISTAR DISPONIBILIDAD
    suspend fun availability(date: String? = null): List<JSONObject> =
        request(
            "GET",
            "/disponibilidad" +
                    (date?.let { "?fecha=${encode(it)}" } ?: "")
        ).records("disponibilidad", "horarios")

    // LISTAR CITAS
    suspend fun appointments(userId: String): List<JSONObject> =
        request(
            "GET",
            "/citas?id_usuario=${encode(userId)}"
        )
            .records("citas")
            .filter { it.text("id_usuario") == userId }

    // REGISTRAR CITA
    suspend fun createAppointment(
        userId: String,
        petId: String,
        serviceId: String,
        veterinarianId: String,
        date: String,
        time: String,
        site: String,
        amount: BigDecimal,
    ): String {
        val response = request(
            "POST",
            "/citas",
            json(
                "id_usuario" to userId,
                "id_mascota" to petId,
                "id_servicio" to serviceId,
                "id_veterinario" to veterinarianId,
                "fecha" to date,
                "hora" to time,
                "sede" to site,
                "monto" to amount
            )
        )

        return response.record("cita")
            .text("id_cita", "id")
            .ifBlank {
                response.text("id_cita", "id")
            }
            .ifBlank {
                throw ApiException(
                    0,
                    "La API no devolvió el código de cita. Revisa Mis citas antes de reintentar."
                )
            }
    }

    // REPROGRAMAR CITA
    suspend fun reschedule(
        id: String,
        date: String,
        time: String,
        site: String
    ) {
        request(
            "PUT",
            "/citas/${encode(id)}",
            json(
                "fecha" to date,
                "hora" to time,
                "sede" to site
            )
        )
    }

    // CANCELAR CITA
    suspend fun cancelAppointment(id: String) {
        request("DELETE", "/citas/${encode(id)}")
    }

    // REGISTRAR PAGO
    suspend fun pay(
        appointmentId: String,
        userId: String,
        amount: BigDecimal
    ) {
        request(
            "POST",
            "/pagos",
            json(
                "id_cita" to appointmentId,
                "id_usuario" to userId,
                "monto" to amount,
                "metodo" to "tarjeta"
            )
        )
    }

    // PETICIONES HTTP
    private suspend fun request(
        method: String,
        path: String,
        payload: JSONObject? = null
    ): JSONObject = withContext(Dispatchers.IO) {

        val connection =
            URL(baseUrl + path).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.instanceFollowRedirects = false
            connection.useCaches = false

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            token?.let {
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $it"
                )
            }

            if (payload != null) {
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                )

                connection.outputStream.use {
                    it.write(
                        payload.toString()
                            .toByteArray(Charsets.UTF_8)
                    )
                }
            }

            val status = connection.responseCode

            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val body = stream?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            }.orEmpty()

            if (status !in 200..299) {
                val detail = extractErrorMessage(body)

                throw ApiException(
                    status,
                    detail
                        ?: body.takeIf { it.isNotBlank() }
                        ?: errorMessage(status)
                )
            }

            val response = try {
                when (
                    val value = if (body.isBlank()) {
                        JSONObject()
                    } else {
                        JSONTokener(body).nextValue()
                    }
                ) {
                    is JSONObject -> value

                    is JSONArray ->
                        JSONObject().put("data", value)

                    else ->
                        throw JSONException("Unexpected response")
                }
            } catch (_: JSONException) {
                throw ApiException(
                    status,
                    "El servidor devolvió una respuesta no válida."
                )
            }

            if (!response.optBoolean("success", true)) {
                throw ApiException(
                    status,
                    extractErrorMessage(response.toString())
                        ?: "La API rechazó la operación."
                )
            }

            response

        } finally {
            connection.disconnect()
        }
    }
}

// MENSAJES DE ERROR
internal fun apiMessage(error: Throwable): String = when (error) {
    is ApiException ->
        error.message ?: "La API no pudo completar la operación."

    is IOException ->
        "No se pudo comunicar con Maskoteka. Revisa tu conexión e inténtalo de nuevo."

    else ->
        "La respuesta de Maskoteka no se pudo procesar."
}

// LEER TEXTO JSON
internal fun JSONObject.text(vararg keys: String): String =
    keys.firstNotNullOfOrNull { key ->
        if (isNull(key)) null
        else optString(key)
            .trim()
            .takeIf(String::isNotBlank)
    }.orEmpty()

// OBTENER UN OBJETO
private fun JSONObject.record(vararg keys: String): JSONObject {
    val data = optJSONObject("data")
        ?: optJSONObject("item")
        ?: this

    return keys.firstNotNullOfOrNull {
        data.optJSONObject(it) ?: optJSONObject(it)
    } ?: data
}

// OBTENER LISTAS
private fun JSONObject.records(vararg keys: String): List<JSONObject> {
    val container = optJSONObject("data") ?: this

    val array = optJSONArray("data")
        ?: (keys.toList() + listOf("items", "resultados"))
            .firstNotNullOfOrNull {
                container.optJSONArray(it)
                    ?: optJSONArray(it)
            }
        ?: throw ApiException(
            0,
            "La API no devolvió la lista esperada."
        )

    return List(array.length()) {
        array.optJSONObject(it)
    }.filterNotNull()
}

// CONSTRUIR JSON
private fun json(vararg pairs: Pair<String, Any>): JSONObject =
    JSONObject(mapOf(*pairs))

// CODIFICAR PARÁMETROS
private fun encode(value: String): String =
    URLEncoder.encode(value, "UTF-8")
        .replace("+", "%20")

// EXTRAER MENSAJES DEL SERVIDOR
private fun extractErrorMessage(body: String): String? {
    if (body.isBlank()) return null

    return try {
        val json = JSONObject(body)

        listOf(
            "message",
            "mensaje",
            "error",
            "detail",
            "errorMessage"
        ).firstNotNullOfOrNull { key ->
            json.optString(key)
                .trim()
                .takeIf {
                    it.isNotBlank() && it != "null"
                }
        }
    } catch (_: JSONException) {
        null
    }
}

// MENSAJES HTTP
private fun errorMessage(status: Int): String = when (status) {
    400 ->
        "La API rechazó los datos. Revisa los campos e inténtalo de nuevo."

    401, 403 ->
        "La API no autorizó esta operación."

    404 ->
        "No se encontró la ruta o el registro en Maskoteka."

    409 ->
        "El registro ya existe o el horario ya no está disponible."

    429 ->
        "Hay demasiadas solicitudes. Inténtalo más tarde."

    in 500..599 ->
        "El servidor de Maskoteka no está disponible (HTTP $status)."

    else ->
        "Maskoteka devolvió HTTP $status."
}



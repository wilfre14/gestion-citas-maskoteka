package com.proyectoFinal.maskoteka.presentation.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.proyectoFinal.maskoteka.R
import com.proyectoFinal.maskoteka.data.ApiException
import com.proyectoFinal.maskoteka.presentation.common.ClinicPaw
import com.proyectoFinal.maskoteka.presentation.common.RegistrationTeal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

private const val MAX_PHOTO_SIZE = 1200

private fun photoDirectory(context: Context, userId: String): File =
    File(context.filesDir, "pet_photos/${UUID.nameUUIDFromBytes(userId.toByteArray())}")

internal fun petPhotoFile(context: Context, userId: String, petId: String): File =
    File(photoDirectory(context, userId), "${UUID.nameUUIDFromBytes(petId.toByteArray())}.jpg")

// Called on the IO dispatcher before submitting the registration.
internal fun stagePetPhoto(context: Context, userId: String, uri: Uri): File {
    val directory = photoDirectory(context, userId)
    try {
        val bitmap = decodeSelectedPhoto(context, uri) ?: throw IOException()
        try {
            directory.mkdirs()
            val file = File.createTempFile("pending-", ".jpg", directory)
            try {
                file.outputStream().use { output ->
                    if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 88, output)) throw IOException()
                }
                return file
            } catch (failure: Exception) {
                file.delete()
                throw failure
            }
        } finally {
            bitmap.recycle()
        }
    } catch (_: IOException) {
        throw ApiException(0, "No se pudo guardar la foto. Selecciona otra imagen e inténtalo de nuevo.")
    } catch (_: SecurityException) {
        throw ApiException(0, "Se perdió el acceso a la foto. Vuelve a seleccionarla.")
    }
}

private fun decodeSelectedPhoto(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    if (Build.VERSION.SDK_INT >= 28) {
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
            val largestSide = maxOf(info.size.width, info.size.height)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetSampleSize((largestSide / MAX_PHOTO_SIZE).coerceAtLeast(1))
        }
    }

    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    val largestSide = maxOf(options.outWidth, options.outHeight)
    if (largestSide <= 0) return null
    options.inSampleSize = Integer.highestOneBit((largestSide / MAX_PHOTO_SIZE).coerceAtLeast(1))
    options.inJustDecodeBounds = false
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

@Composable
internal fun PetImage(
    pet: Pet,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val bitmap by produceState<Bitmap?>(null, pet.photoFile) {
        value = null
        value = pet.photoFile?.let { file ->
            withContext(Dispatchers.IO) { BitmapFactory.decodeFile(file.absolutePath) }
        }
    }
    val photo = bitmap
    if (photo != null) {
        Image(photo.asImageBitmap(), contentDescription, modifier, alignment, contentScale)
    } else if (pet.photo == R.mipmap.ic_launcher) {
        Box(modifier, contentAlignment = Alignment.Center) {
            ClinicPaw(RegistrationTeal)
        }
    } else {
        Image(painterResource(pet.photo), contentDescription, modifier, alignment, contentScale)
    }
}

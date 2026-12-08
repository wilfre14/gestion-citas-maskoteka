package com.proyectoFinal.maskoteka.presentation.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val RegistrationBackground = Color(0xFFF5F8FA)
internal val RegistrationInk = Color(0xFF101D33)
internal val RegistrationMuted = Color(0xFF506680)
internal val RegistrationTeal = Color(0xFF087D73)
internal val RegistrationAccent = Color(0xFF14A497)

@Composable
internal fun PawBadge() {
    Box(
        modifier = Modifier.size(38.dp).background(RegistrationTeal, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(22.dp)) {
            val unit = size.width / 24
            drawOval(Color.White, Offset(5 * unit, 11 * unit), Size(14 * unit, 10 * unit))
            drawOval(Color.White, Offset(2 * unit, 7 * unit), Size(4 * unit, 5 * unit))
            drawOval(Color.White, Offset(7 * unit, 3 * unit), Size(4 * unit, 6 * unit))
            drawOval(Color.White, Offset(13 * unit, 3 * unit), Size(4 * unit, 6 * unit))
            drawOval(Color.White, Offset(18 * unit, 7 * unit), Size(4 * unit, 5 * unit))
        }
    }
}

internal enum class FormIcon { Person, Email, Lock, Eye, EyeOff }

@Composable
internal fun RegistrationIcon(icon: FormIcon) {
    Canvas(Modifier.size(18.dp)) {
        val unit = size.width / 24
        val color = RegistrationMuted
        val stroke = Stroke(1.6f * unit)
        fun point(x: Int, y: Int) = Offset(x * unit, y * unit)
        fun line(x: Int, y: Int, endX: Int, endY: Int) =
            drawLine(color, point(x, y), point(endX, endY), stroke.width)
        fun outline(x: Int, y: Int, width: Int, height: Int) =
            drawRect(color, point(x, y), Size(width * unit, height * unit), style = stroke)

        when (icon) {
            FormIcon.Person -> {
                drawCircle(color, 3 * unit, point(12, 7), style = stroke)
                drawArc(color, 180f, 180f, false, point(5, 13), Size(14 * unit, 10 * unit), style = stroke)
            }
            FormIcon.Email -> {
                outline(3, 6, 18, 12)
                line(3, 7, 12, 13)
                line(12, 13, 21, 7)
            }
            FormIcon.Lock -> {
                drawArc(color, 180f, 180f, false, point(8, 3), Size(8 * unit, 12 * unit), style = stroke)
                line(8, 9, 8, 11)
                line(16, 9, 16, 11)
                outline(6, 11, 12, 10)
                line(12, 14, 12, 17)
            }
            FormIcon.Eye, FormIcon.EyeOff -> {
                drawOval(color, point(2, 6), Size(20 * unit, 12 * unit), style = stroke)
                drawCircle(color, 3 * unit, point(12, 12), style = stroke)
                if (icon == FormIcon.EyeOff) line(3, 3, 21, 21)
            }
        }
    }
}

@Composable
internal fun RegistrationField(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions,
    error: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(title, letterSpacing = 0.45.sp, fontWeight = FontWeight.Medium) },
        placeholder = { Text(placeholder, color = RegistrationMuted) },
        leadingIcon = leading,
        trailingIcon = trailing,
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = RegistrationInk,
            unfocusedTextColor = RegistrationInk,
            errorTextColor = RegistrationInk,
            focusedBorderColor = RegistrationTeal,
            unfocusedBorderColor = Color(0xFFDEE7EE),
            focusedContainerColor = RegistrationBackground,
            unfocusedContainerColor = RegistrationBackground,
            errorContainerColor = RegistrationBackground,
            focusedLabelColor = RegistrationTeal,
            unfocusedLabelColor = RegistrationMuted,
            cursorColor = RegistrationTeal,
        ),
    )
}

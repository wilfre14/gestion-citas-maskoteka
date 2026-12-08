package com.proyectoFinal.maskoteka.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal val ClinicBackground = Color(0xFFF1F8FC)
internal val ClinicBorder = Color(0xFFDCE8EC)
internal val ClinicTint = Color(0xFFE7F4F2)

@Composable
internal fun ClinicCard(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val border = BorderStroke(1.dp, ClinicBorder)
    if (onClick == null) {
        Surface(modifier, shape, color, RegistrationInk, border = border, content = content)
    } else {
        Surface(onClick, modifier, shape = shape, color = color, contentColor = RegistrationInk, border = border, content = content)
    }
}

@Composable
internal fun ClinicSection(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RegistrationInk)
        if (action != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 4.dp)) {
                Text(action, color = RegistrationTeal, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
internal fun ClinicTag(text: String, color: Color = ClinicTint) {
    Surface(shape = RoundedCornerShape(50), color = color, contentColor = RegistrationTeal) {
        Text(
            text, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
internal fun ClinicSymbol(symbol: String) {
    Surface(shape = RoundedCornerShape(8.dp), color = ClinicTint, contentColor = RegistrationTeal) {
        Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
            if (symbol == "♣") {
                ClinicPaw(RegistrationTeal)
            } else {
                Text(symbol, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun ClinicPaw(color: Color) {
    Canvas(Modifier.size(20.dp)) {
        val unit = size.width / 24
        drawOval(color, Offset(5 * unit, 11 * unit), Size(14 * unit, 10 * unit))
        drawOval(color, Offset(2 * unit, 7 * unit), Size(4 * unit, 5 * unit))
        drawOval(color, Offset(7 * unit, 3 * unit), Size(4 * unit, 6 * unit))
        drawOval(color, Offset(13 * unit, 3 * unit), Size(4 * unit, 6 * unit))
        drawOval(color, Offset(18 * unit, 7 * unit), Size(4 * unit, 5 * unit))
    }
}

@Composable
internal fun ClinicButton(
    label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = RegistrationTeal, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun ClinicOutlineButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = RegistrationInk),
        border = BorderStroke(1.dp, ClinicBorder),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

package com.proyectoFinal.maskoteka.presentation.screens

private val peruvianMobile = Regex("9[0-9]{8}")

internal fun isValidMobile(value: String): Boolean =
    peruvianMobile.matches(value.filterNot(Char::isWhitespace))

internal fun passwordStrength(value: String): Int =
    listOf(
        value.length >= 8,
        value.any(Char::isUpperCase),
        value.any(Char::isDigit),
        value.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    ).count { it }

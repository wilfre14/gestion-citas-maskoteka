package com.proyectoFinal.maskoteka.presentation.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistrationValidationTest {
    @Test
    fun acceptsPeruvianMobileFormat() {
        assertTrue(isValidMobile("987 654 321"))
        assertFalse(isValidMobile("187654321"))
        assertFalse(isValidMobile("98765432"))
    }

    @Test
    fun passwordStrengthRequiresLengthAndCharacterVariety() {
        assertTrue(passwordStrength("Maskoteka1!") == 4)
        assertTrue(passwordStrength("abcdefgh") == 1)
        assertTrue(passwordStrength("") == 0)
    }
}

package com.proyectoFinal.maskoteka.presentation.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoPaymentTest {
    @Test
    fun acceptsTheSampleCardWithSpaces() {
        assertTrue(isDemoCardValid("4242 4242 4242 4242", "Carlos Mendoza", "12/35", "123"))
    }

    @Test
    fun rejectsAnyOtherCardNumberAndInvalidSampleDetails() {
        assertFalse(isDemoCardValid("4111 1111 1111 1111", "Carlos Mendoza", "12/35", "123"))
        assertFalse(isDemoCardValid(demoCardNumber, "Carlos Mendoza", "12/35", "999"))
        assertFalse(isDemoCardValid(demoCardNumber, "Carlos Mendoza", "13/35", "123"))
        assertFalse(isDemoCardValid(demoCardNumber, " ", "12/35", "123"))
    }
}

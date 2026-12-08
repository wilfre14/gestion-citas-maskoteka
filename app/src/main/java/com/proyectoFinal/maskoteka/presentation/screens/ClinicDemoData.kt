package com.proyectoFinal.maskoteka.presentation.screens

import com.proyectoFinal.maskoteka.R

internal data class Pet(
    val name: String,
    val species: String,
    val breed: String,
    val age: String,
    val sex: String,
    val weight: String,
    val chip: String,
    val photo: Int,
    val history: List<MedicalRecord>,
    val photoFile: java.io.File? = null,
)

internal data class MedicalRecord(val title: String, val doctor: String, val date: String)

internal val demoPets = listOf(
    Pet(
        "Toby", "Canino", "Golden Retriever", "3 años", "Macho castrado", "28.4 kg",
        "981058102", R.drawable.demo_toby,
        listOf(
            MedicalRecord("Limpieza dental", "Dra. Valeria Ramos", "15 sep 2024"),
            MedicalRecord("Vacuna séxtuple", "Dr. Fernando Silva", "10 jun 2024"),
            MedicalRecord("Chequeo dermatológico", "Dra. Valeria Ramos", "12 mar 2024"),
        ),
    ),
    Pet(
        "Luna", "Felino", "Siamés", "2 años", "Hembra esterilizada", "4.2 kg",
        "981058103", R.drawable.demo_luna,
        listOf(
            MedicalRecord("Vacuna triple felina", "Dra. Valeria Ramos", "18 sep 2024"),
            MedicalRecord("Control de peso", "Dr. Fernando Silva", "20 jun 2024"),
        ),
    ),
)

package com.proyectoFinal.maskoteka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.proyectoFinal.maskoteka.presentation.navigation.MaskotekaNavigation
import com.proyectoFinal.maskoteka.ui.theme.MaskotekaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lightBars = SystemBarStyle.light(
            android.graphics.Color.TRANSPARENT,
            android.graphics.Color.BLACK,
        )
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        setContent {
            MaskotekaTheme {
                MaskotekaNavigation()
            }
        }
    }
}

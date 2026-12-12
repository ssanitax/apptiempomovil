package com.example.cielo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cielo.ui.WeatherScreen
import com.example.cielo.ui.theme.CieloTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CieloTheme {
                WeatherScreen()
            }
        }
    }
}

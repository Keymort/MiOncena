package com.example.mioncena

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mioncena.ui.navigation.MiOncenaNavHost
import com.example.mioncena.ui.theme.MiOncenaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Barras del sistema con íconos claros sobre el verde oscuro de la app
        val verdeNoche = Color.parseColor("#0B3D1E")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(verdeNoche)
        )
        setContent {
            MiOncenaTheme {
                MiOncenaNavHost()
            }
        }
    }
}

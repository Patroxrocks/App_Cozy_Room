package com.example.evaluacion_iot

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.example.evaluacion_iot.ajustes.AlmacenAjustes
import com.example.evaluacion_iot.ui.theme.Evaluacion_IOTTheme
import com.example.evaluacion_iot.ui.theme.usarTemaOscuro

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val almacen = remember { AlmacenAjustes(this) }
            val oscuro = usarTemaOscuro(almacen.actuales)

            // Los iconos de la barra de estado siguen el tema elegido en la app, no el del teléfono.
            LaunchedEffect(oscuro) {
                val estilo = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { oscuro }
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
            }

            Evaluacion_IOTTheme(almacen.actuales) {
                AppCozyRoom(almacen)
            }
        }
    }
}

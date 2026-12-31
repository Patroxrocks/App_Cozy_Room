package com.example.evaluacion_iot.vistas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun MenuLateral(
    correo: String?,
    rutaActual: String?,
    codigoActual: String?,
    alNavegar: (String) -> Unit,
    alCerrarSesion: () -> Unit
) {
    ModalDrawerSheet {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(correo)
                Column(Modifier.weight(1f)) {
                    Text(
                        "CozyRoom",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        correo ?: "Sin sesión",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider()

            TituloSeccion("Habitaciones", Modifier.padding(horizontal = 16.dp, vertical = 16.dp))
            Elemento(Icons.AutoMirrored.Filled.List, "Ver todas", rutaActual == "seleccion") {
                alNavegar("seleccion")
            }
            habitaciones.forEach { habitacion ->
                Elemento(
                    icono = Icons.Filled.Home,
                    texto = habitacion.nombre,
                    elegido = habitacion.codigo == codigoActual
                ) { alNavegar("home/${habitacion.codigo}") }
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp))

            Elemento(Icons.Filled.Person, "Ver usuario", rutaActual == "usuario") {
                alNavegar("usuario")
            }
            Elemento(Icons.Filled.Settings, "Ajustes", rutaActual == "ajustes") {
                alNavegar("ajustes")
            }
            Elemento(Icons.AutoMirrored.Filled.ExitToApp, "Cerrar sesión", false, alCerrarSesion)
        }
    }
}

@Composable
private fun Elemento(icono: ImageVector, texto: String, elegido: Boolean, alPulsar: () -> Unit) {
    NavigationDrawerItem(
        icon = { Icon(icono, contentDescription = null) },
        label = { Text(texto) },
        selected = elegido,
        onClick = alPulsar
    )
}

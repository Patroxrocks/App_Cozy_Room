package com.example.evaluacion_iot.vistas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

import androidx.compose.runtime.DisposableEffect
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

private const val URL_REALTIME_DB = "https://evaluacioniot-7da5f-default-rtdb.firebaseio.com"

private fun valor01(datos: DataSnapshot?, campo: String): Int? =
    when (val v = datos?.child(campo)?.value) {
        is Number -> v.toInt()
        is Boolean -> if (v) 1 else 0
        else -> null
    }

@Composable
fun Home(navController: NavHostController) {
    var sala by remember { mutableStateOf<DataSnapshot?>(null) }
    var control by remember { mutableStateOf<DataSnapshot?>(null) }
    var mensaje by remember { mutableStateOf("Cargando lecturas…") }
    val db = remember { FirebaseDatabase.getInstance(URL_REALTIME_DB) }

    DisposableEffect(Unit) {
        val refActual = db.getReference("proyecto/actual")
        val refControl = db.getReference("proyecto/control")
        val escuchaActual = object : ValueEventListener {
            override fun onDataChange(datos: DataSnapshot) {
                sala = datos.takeIf { it.exists() }
                mensaje = if (datos.exists()) "" else "Sin datos de esta habitación."
            }
            override fun onCancelled(error: DatabaseError) {
                mensaje = "Error de lectura: ${error.message}"
            }
        }
        val escuchaControl = object : ValueEventListener {
            override fun onDataChange(datos: DataSnapshot) {
                control = datos
            }
            override fun onCancelled(error: DatabaseError) {
                mensaje = "Error de control: ${error.message}"
            }
        }
        refActual.addValueEventListener(escuchaActual)
        refControl.addValueEventListener(escuchaControl)
        onDispose {
            refActual.removeEventListener(escuchaActual)
            refControl.removeEventListener(escuchaControl)
        }
    }

    val automatico = (valor01(control, "auto") ?: 1) == 1
    val luzOn = if (automatico) valor01(sala, "luz") == 1 else valor01(control, "luz") == 1
    val motorOn = if (automatico) valor01(sala, "motor") == 1 else valor01(control, "motor") == 1

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Text("Habitación 1", style = MaterialTheme.typography.headlineMedium)
        if (mensaje.isNotEmpty()) Text(mensaje)
        Dato("Temperatura", (sala?.child("t")?.value as? Number)?.let { "$it °C" } ?: "Sin lectura")
        Dato("Humedad", (sala?.child("h")?.value as? Number)?.let { "$it %" } ?: "Sin lectura")
        Dato("Movimiento", when (valor01(sala, "mov")) {
            1 -> "Presencia detectada"
            0 -> "Sin presencia"
            else -> "Sin lectura"
        })
        Dato("Motor", when (valor01(sala, "motor")) {
            1 -> "Encendido"
            0 -> "Apagado"
            else -> "Sin lectura"
        })
        Spacer(Modifier.height(16.dp))
        Text("Control", fontWeight = FontWeight.Bold)
        Interruptor("Automático", automatico) { activar ->
            val cambios = mutableMapOf<String, Any>("auto" to if (activar) 1 else 0)
            if (!activar) {
                cambios["luz"] = valor01(sala, "luz") ?: 0
                cambios["motor"] = valor01(sala, "motor") ?: 0
            }
            db.getReference("proyecto/control").updateChildren(cambios)
        }
        Interruptor("Luz", luzOn, habilitado = !automatico) {
            db.getReference("proyecto/control/luz").setValue(if (it) 1 else 0)
        }
        Interruptor("Motor", motorOn, habilitado = !automatico) {
            db.getReference("proyecto/control/motor").setValue(if (it) 1 else 0)
        }
        if (automatico) {
            Text("En automático, la luz depende del sensor de movimiento y el motor de la temperatura.")
        }
        TextButton(onClick = { navController.popBackStack() }) { Text("Volver") }
    }
}

@Composable
fun Dato(nombre: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(nombre)
        Text(valor, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Interruptor(
    nombre: String,
    encendido: Boolean,
    habilitado: Boolean = true,
    alCambiar: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(nombre)
        Switch(checked = encendido, onCheckedChange = alCambiar, enabled = habilitado)
    }
}
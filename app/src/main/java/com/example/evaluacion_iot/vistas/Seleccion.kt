package com.example.evaluacion_iot.vistas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth

@Composable
fun Seleccion(navController: NavHostController) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Button(onClick = { navController.navigate("rfid") }, modifier = Modifier.fillMaxWidth()) {
            Text("Seleccionar habitación por RFID")
        }
        TextButton(onClick = { navController.navigate("cambiar_clave") }) {
            Text("Cambiar contraseña")
        }
        TextButton(onClick = {
            FirebaseAuth.getInstance().signOut()
            navController.navigate("login") { popUpTo("seleccion") { inclusive = true } }
        }) { Text("Cerrar sesión") }
    }
}

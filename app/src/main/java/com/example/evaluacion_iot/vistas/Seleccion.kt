package com.example.evaluacion_iot.vistas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun Seleccion(navController: NavHostController) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Text("Elige una habitación por RFID", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        ListaHabitaciones { navController.navigate("home/${it.codigo}") { launchSingleTop = true } }
    }
}

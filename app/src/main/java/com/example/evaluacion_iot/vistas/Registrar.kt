package com.example.evaluacion_iot.vistas

import com.google.firebase.auth.FirebaseAuth
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

@Preview(showBackground = true)
@Composable
fun Registrar(navController: NavHostController = rememberNavController()) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var clave2 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    BackHandler(enabled = cargando) {}

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Registrarse",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it; error = "" },
                enabled = !cargando,
                singleLine = true,
                label = { Text("Correo electrónico") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clave,
                onValueChange = { clave = it; error = "" },
                enabled = !cargando,
                singleLine = true,
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clave2,
                onValueChange = { clave2 = it; error = "" },
                enabled = !cargando,
                singleLine = true,
                label = { Text("Repetir contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            if (error != "") {
                Aviso(error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                enabled = !cargando,
                onClick = {
                    if (correo.isBlank() || clave.isBlank() || clave2.isBlank()) {
                        error = "Completa todos los campos"
                    } else if (clave.length < 6) {
                        error = "Usa al menos 6 caracteres"
                    } else if (clave != clave2) {
                        error = "Las contraseñas no coinciden"
                    } else {
                        cargando = true
                        error = ""
                        FirebaseAuth.getInstance().createUserWithEmailAndPassword(correo.trim(), clave)
                            .addOnSuccessListener {
                                cargando = false
                                if (navController.currentDestination?.route == "registrar")
                                    navController.navigate("seleccion") { popUpTo("login") { inclusive = true } }
                            }
                            .addOnFailureListener {
                                cargando = false
                                error = it.localizedMessage ?: "Error al registrar"
                            }
                    }
                }
            ) {
                Text(if (cargando) "Registrando..." else "Registrar")
            }

            TextButton(
                enabled = !cargando,
                onClick = { navController.popBackStack() }
            ) {
                Text("Volver")
            }
        }
    }
}

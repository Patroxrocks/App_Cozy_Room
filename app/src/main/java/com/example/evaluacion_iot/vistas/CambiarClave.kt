package com.example.evaluacion_iot.vistas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

@Preview(showBackground = true)
@Composable
fun CambiarClave(navController: NavHostController = rememberNavController()) {
    var actual by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var clave2 by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    BackHandler(enabled = cargando) {}

    Box(
        modifier = Modifier.fillMaxSize().imePadding().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Cambiar contraseña",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedTextField(
                value = actual,
                onValueChange = { actual = it; mensaje = "" },
                label = { Text("Contraseña actual") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = clave,
                onValueChange = { clave = it; mensaje = "" },
                label = { Text("Nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = clave2,
                onValueChange = { clave2 = it; mensaje = "" },
                label = { Text("Repetir contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            )
            if (mensaje.isNotEmpty()) {
                Text(mensaje)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                enabled = !cargando,
                onClick = {
                    val usuario = FirebaseAuth.getInstance().currentUser
                    val correo = usuario?.email
                    if (usuario == null || correo == null) {
                        mensaje = "Debes iniciar sesión"
                    } else if (actual.isBlank() || clave.isBlank() || clave2.isBlank()) {
                        mensaje = "Completa todos los campos"
                    } else if (clave.length < 6) {
                        mensaje = "Usa al menos 6 caracteres"
                    } else if (clave != clave2) {
                        mensaje = "Las contraseñas no coinciden"
                    } else {
                        cargando = true
                        mensaje = ""
                        val credencial = EmailAuthProvider.getCredential(correo, actual)
                        usuario.reauthenticate(credencial)
                            .addOnSuccessListener {
                                usuario.updatePassword(clave)
                                    .addOnSuccessListener {
                                        cargando = false
                                        actual = ""
                                        clave = ""
                                        clave2 = ""
                                        mensaje = "Contraseña actualizada"
                                    }
                                    .addOnFailureListener {
                                        cargando = false
                                        mensaje = "No se pudo actualizar la contraseña"
                                    }
                            }
                            .addOnFailureListener {
                                cargando = false
                                mensaje = "No se pudo verificar la contraseña actual"
                            }
                    }
                }
            ) {
                Text(if (cargando) "Guardando..." else "Cambiar contraseña")
            }
            TextButton(enabled = !cargando, onClick = { navController.popBackStack() }) {
                Text("Volver")
            }
        }
    }
}

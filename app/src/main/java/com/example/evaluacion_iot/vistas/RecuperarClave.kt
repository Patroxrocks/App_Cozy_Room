package com.example.evaluacion_iot.vistas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth

@Preview(showBackground = true)
@Composable
fun RecuperarClave(navController: NavHostController = rememberNavController()) {
    var correo by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var enviado by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize().imePadding().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Recuperar contraseña",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it; mensaje = ""; enviado = false },
                label = { Text("Correo electrónico") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            )
            if (mensaje.isNotEmpty()) {
                Aviso(mensaje, esError = !enviado)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                enabled = correo.isNotBlank() && !cargando && !enviado,
                onClick = {
                    cargando = true
                    mensaje = ""
                    FirebaseAuth.getInstance().sendPasswordResetEmail(correo.trim())
                        .addOnSuccessListener {
                            cargando = false
                            enviado = true
                            mensaje = "Si existe una cuenta, revisa tu correo para restablecer la contraseña."
                        }
                        .addOnFailureListener {
                            cargando = false
                            mensaje = "No se pudo enviar el correo. Revisa los datos e inténtalo nuevamente."
                        }
                }
            ) {
                Text(if (cargando) "Enviando..." else "Enviar correo")
            }
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Volver")
            }
        }
    }
}

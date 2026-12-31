package com.example.evaluacion_iot.vistas

import com.google.firebase.auth.FirebaseAuth
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import com.example.evaluacion_iot.R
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
import androidx.compose.ui.graphics.Color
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
fun Login(navController: NavHostController = rememberNavController()) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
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
            Image(
                painter = painterResource(R.drawable.circulo_de_usuarios),
                contentDescription = "Usuario",
                modifier = Modifier.size(100.dp).background(Color.White, CircleShape)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "CozyRoom",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text("Iniciar sesión")
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it; error = false },
                enabled = !cargando,
                singleLine = true,
                label = { Text("Correo electrónico") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clave,
                onValueChange = { clave = it; error = false },
                enabled = !cargando,
                singleLine = true,
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            if (error) {
                Aviso("Datos incorrectos")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                enabled = !cargando && correo.isNotBlank() && clave.isNotBlank(),
                onClick = {
                    cargando = true
                    error = false
                    FirebaseAuth.getInstance().signInWithEmailAndPassword(correo.trim(), clave)
                        .addOnSuccessListener {
                            cargando = false
                            if (navController.currentDestination?.route == "login")
                                navController.navigate("seleccion") { popUpTo("login") { inclusive = true } }
                        }
                        .addOnFailureListener {
                            cargando = false
                            error = true
                        }
                }
            ) {
                Text(if (cargando) "Ingresando..." else "Ingresar")
            }

            TextButton(
                enabled = !cargando,
                onClick = { navController.navigate("recuperar") }
            ) {
                Text("¿Olvidaste tu contraseña?")
            }

            TextButton(
                enabled = !cargando,
                onClick = { navController.navigate("registrar") }
            ) {
                Text("¿No tienes cuenta? Regístrate")
            }
        }
    }
}

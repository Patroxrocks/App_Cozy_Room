package com.example.evaluacion_iot.vistas

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

@Preview(showBackground = true)
@Composable
fun CambiarCorreo() {
    var nuevo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }

    fun fallar(texto: String) {
        cargando = false
        esError = true
        mensaje = texto
    }

    BackHandler(enabled = cargando) {}

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Te enviaremos un enlace al correo nuevo. El cambio se aplica cuando lo abras.")
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = nuevo,
            onValueChange = { nuevo = it; mensaje = "" },
            label = { Text("Correo nuevo") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        )
        CampoClave("Contraseña actual", clave, !cargando) { clave = it; mensaje = "" }
        if (mensaje.isNotEmpty()) Aviso(mensaje, esError)
        Spacer(Modifier.height(16.dp))
        BotonPrincipal(if (cargando) "Enviando..." else "Enviar enlace", habilitado = !cargando) {
            val usuario = FirebaseAuth.getInstance().currentUser
            val correoActual = usuario?.email
            val correoNuevo = nuevo.trim()
            if (usuario == null || correoActual == null) {
                fallar("Debes iniciar sesión")
            } else if (correoNuevo.isEmpty() || clave.isBlank()) {
                fallar("Completa todos los campos")
            } else if (!Patterns.EMAIL_ADDRESS.matcher(correoNuevo).matches()) {
                fallar("Escribe un correo válido")
            } else if (correoNuevo.equals(correoActual, ignoreCase = true)) {
                fallar("Ese ya es tu correo actual")
            } else {
                cargando = true
                mensaje = ""
                usuario.reauthenticate(EmailAuthProvider.getCredential(correoActual, clave))
                    .addOnSuccessListener {
                        usuario.verifyBeforeUpdateEmail(correoNuevo)
                            .addOnSuccessListener {
                                cargando = false
                                esError = false
                                nuevo = ""
                                clave = ""
                                mensaje = "Enlace enviado a $correoNuevo. Ábrelo y luego " +
                                    "inicia sesión con el correo nuevo."
                            }
                            .addOnFailureListener { fallar("No se pudo enviar el enlace a ese correo") }
                    }
                    .addOnFailureListener { fallar("No se pudo verificar la contraseña actual") }
            }
        }
    }
}

package com.example.evaluacion_iot.vistas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

@Preview(showBackground = true)
@Composable
fun CambiarClave() {
    var actual by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var clave2 by remember { mutableStateOf("") }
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
        CampoClave("Contraseña actual", actual, !cargando) { actual = it; mensaje = "" }
        CampoClave("Nueva contraseña", clave, !cargando) { clave = it; mensaje = "" }
        CampoClave("Repetir contraseña", clave2, !cargando) { clave2 = it; mensaje = "" }
        if (mensaje.isNotEmpty()) Aviso(mensaje, esError)
        Spacer(modifier = Modifier.height(16.dp))
        BotonPrincipal(if (cargando) "Guardando..." else "Cambiar contraseña", habilitado = !cargando) {
            val usuario = FirebaseAuth.getInstance().currentUser
            val correo = usuario?.email
            if (usuario == null || correo == null) {
                fallar("Debes iniciar sesión")
            } else if (actual.isBlank() || clave.isBlank() || clave2.isBlank()) {
                fallar("Completa todos los campos")
            } else if (clave.length < 6) {
                fallar("Usa al menos 6 caracteres")
            } else if (clave != clave2) {
                fallar("Las contraseñas no coinciden")
            } else {
                cargando = true
                mensaje = ""
                usuario.reauthenticate(EmailAuthProvider.getCredential(correo, actual))
                    .addOnSuccessListener {
                        usuario.updatePassword(clave)
                            .addOnSuccessListener {
                                cargando = false
                                esError = false
                                actual = ""
                                clave = ""
                                clave2 = ""
                                mensaje = "Contraseña actualizada"
                            }
                            .addOnFailureListener { fallar("No se pudo actualizar la contraseña") }
                    }
                    .addOnFailureListener { fallar("No se pudo verificar la contraseña actual") }
            }
        }
    }
}

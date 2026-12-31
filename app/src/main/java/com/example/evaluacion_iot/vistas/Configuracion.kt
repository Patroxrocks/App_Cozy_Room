package com.example.evaluacion_iot.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.evaluacion_iot.ajustes.Ajustes
import com.example.evaluacion_iot.ajustes.AlmacenAjustes
import com.example.evaluacion_iot.ajustes.ColorFondo
import com.example.evaluacion_iot.ajustes.ModoTema
import com.example.evaluacion_iot.ajustes.TamanoLetra
import com.example.evaluacion_iot.ui.theme.usarTemaOscuro

@Composable
fun Configuracion(almacen: AlmacenAjustes) {
    val ajustes = almacen.actuales

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Tarjeta {
            TituloSeccion("Tamaño de letra")
            Opciones(TamanoLetra.entries, ajustes.letra, { it.etiqueta }) {
                almacen.guardar(ajustes.copy(letra = it))
            }
        }
        Tarjeta {
            TituloSeccion("Tema")
            Opciones(ModoTema.entries, ajustes.tema, { it.etiqueta }) {
                almacen.guardar(ajustes.copy(tema = it))
            }
        }
        Tarjeta {
            TituloSeccion("Color de fondo")
            Spacer(Modifier.height(8.dp))
            if (ajustes.altoContraste) {
                Text("Desactiva el alto contraste para elegir un color.")
            } else {
                SelectorFondo(ajustes.fondo, usarTemaOscuro(ajustes)) {
                    almacen.guardar(ajustes.copy(fondo = it))
                }
            }
        }
        Tarjeta {
            TituloSeccion("Accesibilidad")
            Interruptor(
                nombre = "Alto contraste",
                encendido = ajustes.altoContraste,
                descripcion = "Blanco y negro puros, con bordes marcados"
            ) { almacen.guardar(ajustes.copy(altoContraste = it)) }
            HorizontalDivider()
            Interruptor(
                nombre = "Texto en negrita",
                encendido = ajustes.negrita
            ) { almacen.guardar(ajustes.copy(negrita = it)) }
            HorizontalDivider()
            Interruptor(
                nombre = "Reducir animaciones",
                encendido = ajustes.reducirAnimaciones,
                descripcion = "Quita las transiciones entre pantallas y del menú"
            ) { almacen.guardar(ajustes.copy(reducirAnimaciones = it)) }
        }
        OutlinedButton(
            onClick = { almacen.guardar(Ajustes()) },
            enabled = ajustes != Ajustes(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
        ) {
            Text("Restablecer ajustes")
        }
    }
}

@Composable
private fun <T> Opciones(
    opciones: List<T>,
    elegida: T,
    etiqueta: (T) -> String,
    alElegir: (T) -> Unit
) {
    Column(Modifier.selectableGroup()) {
        opciones.forEach { opcion ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = opcion == elegida,
                        role = Role.RadioButton,
                        onClick = { alElegir(opcion) }
                    )
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = opcion == elegida, onClick = null)
                Text(etiqueta(opcion))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorFondo(elegido: ColorFondo, oscuro: Boolean, alElegir: (ColorFondo) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        maxItemsInEachRow = 3
    ) {
        ColorFondo.entries.forEach { fondo ->
            val activo = fondo == elegido
            Column(
                modifier = Modifier
                    .widthIn(min = 84.dp)
                    .selectable(
                        selected = activo,
                        role = Role.RadioButton,
                        onClick = { alElegir(fondo) }
                    )
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(if (oscuro) fondo.oscuro else fondo.claro, CircleShape)
                        .border(
                            width = if (activo) 3.dp else 1.dp,
                            color = if (activo) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (activo) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(fondo.etiqueta, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

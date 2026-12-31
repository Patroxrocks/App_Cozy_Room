package com.example.evaluacion_iot.ajustes

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** La escala se multiplica por el tamaño de letra que la persona ya tenga en Android. */
enum class TamanoLetra(val etiqueta: String, val escala: Float) {
    PEQUENA("Pequeña", 0.85f),
    NORMAL("Normal", 1f),
    GRANDE("Grande", 1.2f),
    MUY_GRANDE("Muy grande", 1.4f)
}

enum class ModoTema(val etiqueta: String) {
    SISTEMA("Sistema"),
    CLARO("Claro"),
    OSCURO("Oscuro")
}

/**
 * Cada fondo tiene versión clara y oscura para que el texto siempre se lea bien.
 * El tono se mezcla con el fondo para colorear las tarjetas y el menú.
 */
enum class ColorFondo(
    val etiqueta: String,
    val claro: Color,
    val oscuro: Color,
    val tono: Color
) {
    CREMA("Crema", Color(0xFFFFF8F1), Color(0xFF1B1511), Color(0xFFD9A27A)),
    BLANCO("Neutro", Color(0xFFFFFFFF), Color(0xFF121212), Color(0xFF8C8C8C)),
    MENTA("Menta", Color(0xFFEDF7F0), Color(0xFF0F1A14), Color(0xFF5FA57C)),
    CIELO("Cielo", Color(0xFFECF4FC), Color(0xFF0E1620), Color(0xFF5C92C8)),
    LAVANDA("Lavanda", Color(0xFFF4F0FB), Color(0xFF17131F), Color(0xFF8E72C9)),
    ROSA("Rosa", Color(0xFFFDF0F3), Color(0xFF1F1216), Color(0xFFD77A93))
}

data class Ajustes(
    val letra: TamanoLetra = TamanoLetra.NORMAL,
    val tema: ModoTema = ModoTema.SISTEMA,
    val fondo: ColorFondo = ColorFondo.CREMA,
    val altoContraste: Boolean = false,
    val negrita: Boolean = false,
    val reducirAnimaciones: Boolean = false
)

/** Guarda los ajustes en el teléfono. Al cambiarlos, toda la app se redibuja al instante. */
class AlmacenAjustes(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    var actuales by mutableStateOf(leer())
        private set

    fun guardar(nuevos: Ajustes) {
        actuales = nuevos
        prefs.edit()
            .putString("letra", nuevos.letra.name)
            .putString("tema", nuevos.tema.name)
            .putString("fondo", nuevos.fondo.name)
            .putBoolean("altoContraste", nuevos.altoContraste)
            .putBoolean("negrita", nuevos.negrita)
            .putBoolean("reducirAnimaciones", nuevos.reducirAnimaciones)
            .apply()
    }

    private fun leer(): Ajustes {
        val base = Ajustes()
        return Ajustes(
            letra = opcion("letra", TamanoLetra.entries, base.letra),
            tema = opcion("tema", ModoTema.entries, base.tema),
            fondo = opcion("fondo", ColorFondo.entries, base.fondo),
            altoContraste = prefs.getBoolean("altoContraste", base.altoContraste),
            negrita = prefs.getBoolean("negrita", base.negrita),
            reducirAnimaciones = prefs.getBoolean("reducirAnimaciones", base.reducirAnimaciones)
        )
    }

    private fun <T : Enum<T>> opcion(clave: String, opciones: List<T>, porDefecto: T): T {
        val guardada = prefs.getString(clave, null)
        return opciones.firstOrNull { it.name == guardada } ?: porDefecto
    }
}

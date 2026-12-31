package com.example.evaluacion_iot.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.evaluacion_iot.ajustes.Ajustes
import com.example.evaluacion_iot.ajustes.ColorFondo
import com.example.evaluacion_iot.ajustes.ModoTema

@Composable
fun usarTemaOscuro(ajustes: Ajustes): Boolean = when (ajustes.tema) {
    ModoTema.SISTEMA -> isSystemInDarkTheme()
    ModoTema.CLARO -> false
    ModoTema.OSCURO -> true
}

@Composable
fun Evaluacion_IOTTheme(
    ajustes: Ajustes = Ajustes(),
    content: @Composable () -> Unit
) {
    val oscuro = usarTemaOscuro(ajustes)
    val colores = when {
        ajustes.altoContraste && oscuro -> ContrasteOscuro
        ajustes.altoContraste -> ContrasteClaro
        oscuro -> coloresOscuros(ajustes.fondo)
        else -> coloresClaros(ajustes.fondo)
    }
    val densidad = LocalDensity.current

    CompositionLocalProvider(
        LocalDensity provides Density(
            density = densidad.density,
            fontScale = densidad.fontScale * ajustes.letra.escala
        )
    ) {
        MaterialTheme(
            colorScheme = colores,
            typography = if (ajustes.negrita) TypographyNegrita else Typography,
            content = content
        )
    }
}

private fun coloresClaros(fondo: ColorFondo) = lightColorScheme(
    primary = Terracota,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBC9),
    onPrimaryContainer = Color(0xFF341100),
    secondary = Salvia,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDBC9),
    onSecondaryContainer = Color(0xFF341100),
    onBackground = TextoOscuro,
    onSurface = TextoOscuro,
    onSurfaceVariant = Color(0xFF51443C),
    outline = Color(0xFF7A6A60),
    outlineVariant = Color(0xFFD7C7BC)
).conFondo(fondo.claro, fondo.tono)

private fun coloresOscuros(fondo: ColorFondo) = darkColorScheme(
    primary = TerracotaClaro,
    onPrimary = Color(0xFF4F2508),
    primaryContainer = Color(0xFF6B3818),
    onPrimaryContainer = Color(0xFFFFDBC9),
    secondary = SalviaClaro,
    onSecondary = Color(0xFF23351C),
    secondaryContainer = Color(0xFF6B3818),
    onSecondaryContainer = Color(0xFFFFDBC9),
    onBackground = TextoClaro,
    onSurface = TextoClaro,
    onSurfaceVariant = Color(0xFFD7C3B8),
    outline = Color(0xFFA08D82),
    outlineVariant = Color(0xFF52443B)
).conFondo(fondo.oscuro, fondo.tono)

/** Tarjetas y menú usan el color de fondo mezclado con un poco de su tono. */
private fun ColorScheme.conFondo(fondo: Color, tinte: Color) = copy(
    background = fondo,
    surface = fondo,
    surfaceVariant = lerp(fondo, tinte, 0.25f),
    surfaceContainerLowest = fondo,
    surfaceContainerLow = lerp(fondo, tinte, 0.08f),
    surfaceContainer = lerp(fondo, tinte, 0.13f),
    surfaceContainerHigh = lerp(fondo, tinte, 0.19f),
    surfaceContainerHighest = lerp(fondo, tinte, 0.25f)
)

private val ContrasteClaro = lightColorScheme(
    primary = Color(0xFF00227A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF00227A),
    onPrimaryContainer = Color.White,
    secondary = Color.Black,
    onSecondary = Color.White,
    secondaryContainer = Color.Black,
    onSecondaryContainer = Color.White,
    error = Color(0xFF8C0009),
    onBackground = Color.Black,
    onSurface = Color.Black,
    onSurfaceVariant = Color.Black,
    outline = Color.Black,
    outlineVariant = Color.Black
).conFondo(Color.White, Color.White)

private val ContrasteOscuro = darkColorScheme(
    primary = Color(0xFFFFEB3B),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFFFFEB3B),
    onPrimaryContainer = Color.Black,
    secondary = Color.White,
    onSecondary = Color.Black,
    secondaryContainer = Color.White,
    onSecondaryContainer = Color.Black,
    error = Color(0xFFFFB4AB),
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color.White,
    outline = Color.White,
    outlineVariant = Color.White
).conFondo(Color.Black, Color.Black)

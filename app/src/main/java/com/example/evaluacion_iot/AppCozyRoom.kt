package com.example.evaluacion_iot

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.evaluacion_iot.ajustes.AlmacenAjustes
import com.example.evaluacion_iot.vistas.CambiarClave
import com.example.evaluacion_iot.vistas.CambiarCorreo
import com.example.evaluacion_iot.vistas.Configuracion
import com.example.evaluacion_iot.vistas.Home
import com.example.evaluacion_iot.vistas.Login
import com.example.evaluacion_iot.vistas.MenuLateral
import com.example.evaluacion_iot.vistas.RecuperarClave
import com.example.evaluacion_iot.vistas.Registrar
import com.example.evaluacion_iot.vistas.Seleccion
import com.example.evaluacion_iot.vistas.Usuario
import com.example.evaluacion_iot.vistas.habitaciones
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private const val RUTA_HOME = "home/{codigo}"

/** Pantallas que se abren desde el menú lateral. */
private val rutasConMenu = setOf("seleccion", RUTA_HOME, "usuario", "ajustes")

/** Pantallas secundarias: muestran la flecha de volver en lugar del menú. */
private val rutasConVolver = setOf("cambiar_clave", "cambiar_correo")

private fun titulo(ruta: String?, codigo: String?): String = when (ruta) {
    "seleccion" -> "Habitaciones"
    RUTA_HOME -> habitaciones.firstOrNull { it.codigo == codigo }?.nombre ?: "Habitación"
    "usuario" -> "Usuario"
    "ajustes" -> "Ajustes"
    "cambiar_clave" -> "Cambiar contraseña"
    "cambiar_correo" -> "Cambiar correo"
    else -> ""
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppCozyRoom(almacen: AlmacenAjustes) {
    val navController = rememberNavController()
    val menu = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val volver = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    val entrada by navController.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    val codigo = entrada?.arguments?.getString("codigo")
    val conMenu = ruta in rutasConMenu
    val correo = remember(ruta) { FirebaseAuth.getInstance().currentUser?.email }

    fun moverMenu(destino: DrawerValue) {
        scope.launch {
            when {
                almacen.actuales.reducirAnimaciones -> menu.snapTo(destino)
                destino == DrawerValue.Open -> menu.open()
                else -> menu.close()
            }
        }
    }

    fun cerrarSesion() {
        FirebaseAuth.getInstance().signOut()
        moverMenu(DrawerValue.Closed)
        navController.navigate("login") {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    ModalNavigationDrawer(
        drawerState = menu,
        gesturesEnabled = conMenu,
        drawerContent = {
            MenuLateral(
                correo = correo,
                rutaActual = ruta,
                codigoActual = codigo,
                alNavegar = { destino ->
                    moverMenu(DrawerValue.Closed)
                    navController.navigate(destino) {
                        popUpTo("seleccion")
                        launchSingleTop = true
                    }
                },
                alCerrarSesion = ::cerrarSesion
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                if (conMenu || ruta in rutasConVolver) {
                    TopAppBar(
                        title = { Text(titulo(ruta, codigo)) },
                        navigationIcon = {
                            if (conMenu) {
                                IconButton(onClick = { moverMenu(DrawerValue.Open) }) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                                }
                            } else {
                                IconButton(onClick = { volver?.onBackPressed() }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver"
                                    )
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)) {
                NavHost(
                    navController = navController,
                    startDestination = "login",
                    enterTransition = {
                        if (almacen.actuales.reducirAnimaciones) EnterTransition.None
                        else fadeIn(tween(250))
                    },
                    exitTransition = {
                        if (almacen.actuales.reducirAnimaciones) ExitTransition.None
                        else fadeOut(tween(250))
                    }
                ) {
                    composable("login") { Login(navController) }
                    composable("registrar") { Registrar(navController) }
                    composable("recuperar") { RecuperarClave(navController) }
                    composable("seleccion") { Seleccion(navController) }
                    composable(RUTA_HOME) { Home(it.arguments?.getString("codigo")) }
                    composable("usuario") { Usuario(navController, ::cerrarSesion) }
                    composable("cambiar_correo") { CambiarCorreo() }
                    composable("cambiar_clave") { CambiarClave() }
                    composable("ajustes") { Configuracion(almacen) }
                }
                // Va después de NavHost para que Atrás cierre primero el menú.
                BackHandler(enabled = menu.isOpen) { moverMenu(DrawerValue.Closed) }
            }
        }
    }
}

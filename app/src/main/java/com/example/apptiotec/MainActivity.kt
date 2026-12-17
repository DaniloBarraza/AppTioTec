package com.example.apptiotec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.apptiotec.curso.CursoContenido
import com.example.apptiotec.ui.CursoViewModel
import com.example.apptiotec.ui.admin.AdminPreguntasScreen
import com.example.apptiotec.ui.admin.AdminScreen
import com.example.apptiotec.ui.home.HomeScreen
import com.example.apptiotec.ui.login.LoginScreen
import com.example.apptiotec.ui.modulo.ModuloScreen
import com.example.apptiotec.ui.perfil.PerfilScreen
import com.example.apptiotec.ui.recuperar.RecuperarScreen
import com.example.apptiotec.ui.registro.RegistroScreen
import com.example.apptiotec.ui.resultados.ResultadosScreen
import com.example.apptiotec.ui.theme.AppTioTecTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTioTecTheme {
                // El NavController maneja a qué pantalla se va y el botón "atrás".
                val navController = rememberNavController()
                // ViewModel compartido: sesión + progreso, visible para todas las pantallas.
                val cursoVm: CursoViewModel = viewModel()

                // NavHost = el "mapa" de pantallas. Cada composable("ruta") es una pantalla.
                NavHost(navController = navController, startDestination = "login") {

                    composable("login") {
                        LoginScreen(
                            onLoginExitoso = { usuario ->
                                cursoVm.iniciarSesion(usuario)
                                // popUpTo: borra el login del historial para que "atrás" no vuelva a él.
                                navController.navigate("home") { popUpTo("login") { inclusive = true } }
                            },
                            onCrearCuenta = { navController.navigate("registro") },
                            onRecuperarClave = { navController.navigate("recuperar") }
                        )
                    }

                    composable("recuperar") {
                        RecuperarScreen(
                            onClaveCambiada = { navController.popBackStack() }, // vuelve al login
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    composable("registro") {
                        RegistroScreen(
                            onCuentaCreada = { navController.popBackStack() }, // vuelve al login
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    composable("home") {
                        HomeScreen(
                            cursoVm = cursoVm,
                            onAbrirModulo = { id -> navController.navigate("modulo/$id") },
                            onResultados = { navController.navigate("resultados") },
                            onPerfil = { navController.navigate("perfil") },
                            onAdmin = { navController.navigate("admin") },
                            onCerrarSesion = {
                                cursoVm.cerrarSesion()
                                navController.navigate("login") { popUpTo("home") { inclusive = true } }
                            }
                        )
                    }

                    // {id} es un argumento: "modulo/respaldos", "modulo/actualizaciones"...
                    composable("modulo/{id}") { entrada ->
                        val modulo = entrada.arguments?.getString("id")?.let { CursoContenido.buscar(it) }
                        if (modulo != null) {
                            ModuloScreen(
                                modulo = modulo,
                                cursoVm = cursoVm,
                                onVolver = { navController.popBackStack() }
                            )
                        }
                    }

                    composable("resultados") {
                        ResultadosScreen(cursoVm = cursoVm, onVolver = { navController.popBackStack() })
                    }

                    composable("perfil") {
                        // Solo con sesión iniciada: si no hay usuario, se devuelve atrás.
                        val usuario by cursoVm.usuario.collectAsState()
                        val actual = usuario
                        if (actual != null) {
                            PerfilScreen(
                                usuario = actual,
                                onPerfilActualizado = { cursoVm.actualizarSesion(it) },
                                onVolver = { navController.popBackStack() }
                            )
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }

                    composable("preguntas") {
                        // Protección por rol: solo quien puede gestionar preguntas.
                        if (cursoVm.rol.puedeGestionarPreguntas) {
                            AdminPreguntasScreen(onVolver = { navController.popBackStack() })
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }

                    composable("admin") {
                        // Protección por rol: si no puede ver el panel, se devuelve atrás.
                        if (cursoVm.rol.puedeVerPanel) {
                            AdminScreen(
                                cursoVm = cursoVm,
                                onPreguntas = { navController.navigate("preguntas") },
                                onVolver = { navController.popBackStack() }
                            )
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }
                }
            }
        }
    }
}

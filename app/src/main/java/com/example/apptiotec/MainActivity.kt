package com.example.apptiotec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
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
                        LoginScreen(onLoginExitoso = { usuario ->
                            cursoVm.iniciarSesion(usuario)
                            // popUpTo: borra el login del historial para que "atrás" no vuelva a él.
                            navController.navigate("home") { popUpTo("login") { inclusive = true } }
                        })
                    }

                    composable("home") {
                        HomeScreen(
                            cursoVm = cursoVm,
                            onAbrirModulo = { id -> navController.navigate("modulo/$id") },
                            onResultados = { navController.navigate("resultados") },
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

                    composable("preguntas") {
                        if (cursoVm.esAdmin) {
                            AdminPreguntasScreen(onVolver = { navController.popBackStack() })
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }

                    composable("admin") {
                        // Protección por perfil: si no es admin, se devuelve atrás.
                        if (cursoVm.esAdmin) {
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

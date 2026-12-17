package com.example.apptiotec.ui.recuperar

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.apptiotec.nativo.Vibrador
import com.example.apptiotec.ui.componentes.BarraFortaleza
import com.example.apptiotec.ui.componentes.CampoValidado
import com.example.apptiotec.ui.rememberUsuarioRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarScreen(
    onClaveCambiada: () -> Unit,
    onVolver: () -> Unit
) {
    val contexto = LocalContext.current
    val repositorio = rememberUsuarioRepository()
    val vm: RecuperarViewModel = viewModel(
        factory = viewModelFactory { initializer { RecuperarViewModel(repositorio) } }
    )
    val pregunta = vm.pregunta

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("← Volver") } }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            if (pregunta == null) {
                // Etapa 1: ¿quién eres?
                Text(
                    "Escribe tu usuario y te mostraremos tu pregunta de seguridad.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(16.dp))
                CampoValidado(
                    valor = vm.username,
                    onCambio = vm::onUsername,
                    etiqueta = "Usuario",
                    icono = Icons.Default.Person,
                    error = vm.errorUsername,
                    teclado = KeyboardType.Text
                )
            } else {
                // Etapa 2: responder y elegir la contraseña nueva.
                Text("Usuario: ${vm.username.trim()}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(pregunta, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(12.dp))
                CampoValidado(
                    valor = vm.respuesta,
                    onCambio = vm::onRespuesta,
                    etiqueta = "Tu respuesta",
                    icono = Icons.Default.Warning,
                    error = vm.errorRespuesta,
                    teclado = KeyboardType.Text
                )
                Spacer(Modifier.height(8.dp))
                CampoValidado(
                    valor = vm.clave,
                    onCambio = vm::onClave,
                    etiqueta = "Contraseña nueva",
                    icono = Icons.Default.Lock,
                    error = vm.errorClave,
                    teclado = KeyboardType.Password,
                    oculto = true
                )
                BarraFortaleza(vm.fortaleza, visible = vm.clave.isNotEmpty())
                Spacer(Modifier.height(8.dp))
                CampoValidado(
                    valor = vm.confirmacion,
                    onCambio = vm::onConfirmacion,
                    etiqueta = "Repite la contraseña nueva",
                    icono = Icons.Default.Lock,
                    error = vm.errorConfirmacion,
                    teclado = KeyboardType.Password,
                    oculto = true
                )
            }

            // Error general, con animación de aparición.
            AnimatedVisibility(visible = vm.error != null) {
                Text(
                    vm.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    if (pregunta == null) {
                        vm.buscarUsuario(onFallo = { Vibrador.vibrar(contexto) })
                    } else {
                        vm.cambiarClave(
                            onExito = {
                                Toast.makeText(contexto, "Contraseña actualizada. Ya puedes iniciar sesión.", Toast.LENGTH_LONG).show()
                                onClaveCambiada()
                            },
                            onFallo = { Vibrador.vibrar(contexto) } // vibra ante cualquier error
                        )
                    }
                },
                enabled = !vm.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (vm.cargando) CircularProgressIndicator(Modifier.height(20.dp))
                else Text(if (pregunta == null) "Continuar" else "Cambiar contraseña")
            }

            if (pregunta != null) {
                TextButton(onClick = vm::cambiarUsuario, modifier = Modifier.fillMaxWidth()) {
                    Text("Usar otro usuario")
                }
            }
        }
    }
}
